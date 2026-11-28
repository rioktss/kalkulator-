pub mod arithmetic;
pub mod constants;
pub mod errors;
pub mod evaluator;
pub mod formatter;
pub mod jni_bridge;
pub mod memory;
pub mod parser;
pub mod scientific;
pub mod unit_converter;

#[cfg(test)]
mod tests {
    use crate::constants::{DEFAULT_PRECISION, E, PI};
    use crate::errors::CalcError;
    use crate::evaluator::evaluate_expression;
    use crate::memory::MemoryManager;
    use crate::scientific::AngleMode;
    use crate::unit_converter::convert_unit;

    fn eval_deg(expr: &str) -> String {
        evaluate_expression(expr, AngleMode::Deg, 0.0, DEFAULT_PRECISION)
            .expect(expr)
            .formatted
    }

    fn eval_rad(expr: &str) -> String {
        evaluate_expression(expr, AngleMode::Rad, 0.0, DEFAULT_PRECISION)
            .expect(expr)
            .formatted
    }

    #[test]
    fn test_basic_arithmetic_and_precedence() {
        assert_eq!(eval_deg("2 + 3 × 4"), "14");
        assert_eq!(eval_deg("2 + 3 * 4 - 5"), "9");
        assert_eq!(eval_deg("(2 + 3) × 4"), "20");
        assert_eq!(eval_deg("10 ÷ 4"), "2.5");
        assert_eq!(eval_deg("0.1 + 0.2"), "0.3");
        assert_eq!(eval_deg("10 mod 3"), "1");
        assert_eq!(eval_deg("50%"), "0.5");
        assert_eq!(eval_deg("200 × 25%"), "50");
    }

    #[test]
    fn test_parentheses_and_implicit_multiplication() {
        assert_eq!(eval_deg("2(3 + 4)"), "14");
        assert_eq!(eval_deg("(2 + 3)(4 + 1)"), "25");
        assert_eq!(eval_deg("((1 + 2) * (3 + 4)) / 7"), "3");
        let two_pi = evaluate_expression("2π", AngleMode::Rad, 0.0, 10).unwrap().value;
        assert!((two_pi - 2.0 * PI).abs() < 1e-12);
    }

    #[test]
    fn test_negative_numbers_and_exponentiation() {
        assert_eq!(eval_deg("-5 + 12"), "7");
        assert_eq!(eval_deg("-2^2"), "-4");
        assert_eq!(eval_deg("(-2)^2"), "4");
        assert_eq!(eval_deg("2^3^2"), "512");
        assert_eq!(eval_deg("5²"), "25");
        assert_eq!(eval_deg("3³"), "27");
        assert_eq!(eval_deg("1.5e3 + 500"), "2000");
        assert_eq!(eval_deg("2e-2"), "0.02");
    }

    #[test]
    fn test_trigonometry_deg_and_rad() {
        assert_eq!(eval_deg("sin(30)"), "0.5");
        assert_eq!(eval_deg("cos(60)"), "0.5");
        assert_eq!(eval_deg("sin(180)"), "0");
        assert_eq!(eval_deg("cos(90)"), "0");
        assert_eq!(eval_deg("tan(45)"), "1");
        assert_eq!(eval_deg("asin(0.5)"), "30");
        assert_eq!(eval_deg("acos(0.5)"), "60");
        assert_eq!(eval_deg("atan(1)"), "45");

        assert_eq!(eval_rad("sin(pi / 6)"), "0.5");
        assert_eq!(eval_rad("cos(pi)"), "-1");
        assert_eq!(eval_rad("tan(pi / 4)"), "1");

        let tan90 = evaluate_expression("tan(90)", AngleMode::Deg, 0.0, 10);
        assert!(matches!(tan90, Err(CalcError::DomainError(_))));
    }

    #[test]
    fn test_scientific_functions_and_constants() {
        assert_eq!(eval_deg("sqrt(144)"), "12");
        assert_eq!(eval_deg("√81"), "9");
        assert_eq!(eval_deg("cbrt(27)"), "3");
        assert_eq!(eval_deg("cbrt(-8)"), "-2");
        assert_eq!(eval_deg("log10(1000)"), "3");
        assert_eq!(eval_deg("ln(e)"), "1");
        assert_eq!(eval_deg("abs(-42.5)"), "42.5");
        assert_eq!(eval_deg("|-42.5|"), "42.5");
        assert_eq!(eval_deg("sinh(0)"), "0");
        assert_eq!(eval_deg("cosh(0)"), "1");
        assert_eq!(eval_deg("tanh(0)"), "0");
        assert_eq!(eval_deg("inv(4)"), "0.25");
        let e_val = evaluate_expression("e", AngleMode::Deg, 0.0, 10).unwrap().value;
        assert!((e_val - E).abs() < 1e-12);
    }

    #[test]
    fn test_factorial_and_limits() {
        assert_eq!(eval_deg("0!"), "1");
        assert_eq!(eval_deg("1!"), "1");
        assert_eq!(eval_deg("5!"), "120");
        assert_eq!(eval_deg("10!"), "3628800");
        assert!(matches!(
            evaluate_expression("(-3)!", AngleMode::Deg, 0.0, 10),
            Err(CalcError::DomainError(_))
        ));
        assert!(matches!(
            evaluate_expression("2.5!", AngleMode::Deg, 0.0, 10),
            Err(CalcError::DomainError(_))
        ));
        assert!(matches!(
            evaluate_expression("171!", AngleMode::Deg, 0.0, 10),
            Err(CalcError::Overflow)
        ));
    }

    #[test]
    fn test_errors_division_by_zero_and_invalid_expressions() {
        assert_eq!(
            evaluate_expression("10 ÷ 0", AngleMode::Deg, 0.0, 10).unwrap_err(),
            CalcError::DivisionByZero
        );
        assert_eq!(
            evaluate_expression("10 mod 0", AngleMode::Deg, 0.0, 10).unwrap_err(),
            CalcError::DivisionByZero
        );
        assert!(matches!(
            evaluate_expression("sqrt(-9)", AngleMode::Deg, 0.0, 10),
            Err(CalcError::DomainError(_))
        ));
        assert!(matches!(
            evaluate_expression("ln(0)", AngleMode::Deg, 0.0, 10),
            Err(CalcError::DomainError(_))
        ));
        assert!(matches!(
            evaluate_expression("(2 + 3", AngleMode::Deg, 0.0, 10),
            Err(CalcError::SyntaxError(_))
        ));
        assert!(matches!(
            evaluate_expression("2 + * 3", AngleMode::Deg, 0.0, 10),
            Err(CalcError::SyntaxError(_))
        ));
        assert!(matches!(
            evaluate_expression("", AngleMode::Deg, 0.0, 10),
            Err(CalcError::SyntaxError(_))
        ));
    }

    #[test]
    fn test_memory_operations() {
        let mem = MemoryManager::new();
        assert!(!mem.execute("MR", 0.0, 10).unwrap().has_value);
        assert_eq!(mem.execute("MS", 25.0, 10).unwrap().value, 25.0);
        assert_eq!(mem.execute("M+", 15.0, 10).unwrap().value, 40.0);
        assert_eq!(mem.execute("M-", 5.5, 10).unwrap().value, 34.5);
        let cleared = mem.execute("MC", 0.0, 10).unwrap();
        assert!(!cleared.has_value);
        assert_eq!(cleared.value, 0.0);
    }

    #[test]
    fn test_unit_conversions() {
        assert_eq!(
            convert_unit("length", "km", "m", 2.5, 10).unwrap().formatted,
            "2500"
        );
        assert_eq!(
            convert_unit("temperature", "c", "f", 100.0, 10).unwrap().formatted,
            "212"
        );
        assert_eq!(
            convert_unit("temperature", "f", "c", 32.0, 10).unwrap().formatted,
            "0"
        );
        assert_eq!(
            convert_unit("data", "kib", "byte", 1.0, 10).unwrap().formatted,
            "1024"
        );
        assert_eq!(
            convert_unit("weight", "kg", "g", 1.5, 10).unwrap().formatted,
            "1500"
        );
    }
}
