use crate::arithmetic;
use crate::constants::lookup_constant;
use crate::errors::CalcError;
use crate::formatter::{format_number, format_scientific_optional};
use crate::parser::{parse, BinaryOp, Expr, PostfixOp, UnaryOp};
use crate::scientific::{self, AngleMode};
use serde::Serialize;

#[derive(Debug, Clone, Copy)]
pub struct EvalContext {
    pub angle_mode: AngleMode,
    pub ans: f64,
}

#[derive(Debug, Clone, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct EvalResult {
    pub value: f64,
    pub formatted: String,
    pub scientific_notation: Option<String>,
}

pub fn evaluate_ast(expr: &Expr, ctx: &EvalContext) -> Result<f64, CalcError> {
    match expr {
        Expr::Number(n) => arithmetic::validate_finite(*n),
        Expr::Constant(name) => lookup_constant(name, ctx.ans)
            .ok_or_else(|| CalcError::UnknownIdentifier(name.clone())),
        Expr::Unary { op, expr } => {
            let v = evaluate_ast(expr, ctx)?;
            match op {
                UnaryOp::Pos => arithmetic::validate_finite(v),
                UnaryOp::Neg => arithmetic::negate(v),
                UnaryOp::Sqrt => scientific::sqrt(v),
            }
        }
        Expr::Postfix { op, expr } => {
            let v = evaluate_ast(expr, ctx)?;
            match op {
                PostfixOp::Factorial => scientific::factorial(v),
                PostfixOp::Percent => arithmetic::percent(v),
                PostfixOp::Square => scientific::square(v),
                PostfixOp::Cube => scientific::cube(v),
            }
        }
        Expr::Binary { op, left, right } => {
            let l = evaluate_ast(left, ctx)?;
            let r = evaluate_ast(right, ctx)?;
            match op {
                BinaryOp::Add => arithmetic::add(l, r),
                BinaryOp::Sub => arithmetic::sub(l, r),
                BinaryOp::Mul => arithmetic::mul(l, r),
                BinaryOp::Div => arithmetic::div(l, r),
                BinaryOp::Mod => arithmetic::modulo(l, r),
                BinaryOp::Pow => arithmetic::pow(l, r),
            }
        }
        Expr::Call { name, args } => {
            let lower = name.to_ascii_lowercase();
            if args.len() != 1 {
                return Err(CalcError::SyntaxError(format!(
                    "Function '{name}' expects 1 argument"
                )));
            }
            let arg = evaluate_ast(&args[0], ctx)?;
            match lower.as_str() {
                "sin" => scientific::sin(arg, ctx.angle_mode),
                "cos" => scientific::cos(arg, ctx.angle_mode),
                "tan" => scientific::tan(arg, ctx.angle_mode),
                "asin" => scientific::asin(arg, ctx.angle_mode),
                "acos" => scientific::acos(arg, ctx.angle_mode),
                "atan" => scientific::atan(arg, ctx.angle_mode),
                "sinh" => scientific::sinh(arg),
                "cosh" => scientific::cosh(arg),
                "tanh" => scientific::tanh(arg),
                "log10" | "log" => scientific::log10(arg),
                "ln" => scientific::ln(arg),
                "sqrt" => scientific::sqrt(arg),
                "cbrt" => scientific::cbrt(arg),
                "abs" => scientific::abs(arg),
                "exp" => scientific::exp(arg),
                "pow10" => scientific::pow10(arg),
                "inv" => scientific::reciprocal(arg),
                _ => Err(CalcError::UnknownFunction(name.clone())),
            }
        }
    }
}

pub fn evaluate_expression(
    expression: &str,
    angle_mode: AngleMode,
    ans: f64,
    precision: u8,
) -> Result<EvalResult, CalcError> {
    let ast = parse(expression)?;
    let ctx = EvalContext { angle_mode, ans };
    let raw_value = evaluate_ast(&ast, &ctx)?;
    let formatted = format_number(raw_value, precision)?;
    let scientific_notation = format_scientific_optional(raw_value, precision);
    Ok(EvalResult {
        value: raw_value,
        formatted,
        scientific_notation,
    })
}
