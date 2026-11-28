use crate::constants::MAX_PARSER_DEPTH;
use crate::errors::CalcError;

#[derive(Debug, Clone, PartialEq)]
pub enum Token {
    Number(f64),
    Ident(String),
    Plus,
    Minus,
    Star,
    Slash,
    Caret,
    Percent,
    Bang,
    SquareSup,
    CubeSup,
    SqrtSym,
    LParen,
    RParen,
    Pipe,
    Comma,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum UnaryOp {
    Neg,
    Pos,
    Sqrt,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum PostfixOp {
    Factorial,
    Percent,
    Square,
    Cube,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum BinaryOp {
    Add,
    Sub,
    Mul,
    Div,
    Mod,
    Pow,
}

#[derive(Debug, Clone, PartialEq)]
pub enum Expr {
    Number(f64),
    Constant(String),
    Unary {
        op: UnaryOp,
        expr: Box<Expr>,
    },
    Postfix {
        op: PostfixOp,
        expr: Box<Expr>,
    },
    Binary {
        op: BinaryOp,
        left: Box<Expr>,
        right: Box<Expr>,
    },
    Call {
        name: String,
        args: Vec<Expr>,
    },
}

pub fn tokenize(input: &str) -> Result<Vec<Token>, CalcError> {
    let chars: Vec<char> = input.chars().collect();
    let len = chars.len();
    let mut i = 0;
    let mut tokens = Vec::new();

    while i < len {
        let c = chars[i];
        if c.is_whitespace() {
            i += 1;
            continue;
        }

        match c {
            '+' => {
                tokens.push(Token::Plus);
                i += 1;
            }
            '-' | '−' => {
                tokens.push(Token::Minus);
                i += 1;
            }
            '*' | '×' | '·' => {
                tokens.push(Token::Star);
                i += 1;
            }
            '/' | '÷' => {
                tokens.push(Token::Slash);
                i += 1;
            }
            '^' => {
                tokens.push(Token::Caret);
                i += 1;
            }
            '%' => {
                tokens.push(Token::Percent);
                i += 1;
            }
            '!' => {
                tokens.push(Token::Bang);
                i += 1;
            }
            '²' => {
                tokens.push(Token::SquareSup);
                i += 1;
            }
            '³' => {
                tokens.push(Token::CubeSup);
                i += 1;
            }
            '√' => {
                tokens.push(Token::SqrtSym);
                i += 1;
            }
            '(' => {
                tokens.push(Token::LParen);
                i += 1;
            }
            ')' => {
                tokens.push(Token::RParen);
                i += 1;
            }
            '|' => {
                tokens.push(Token::Pipe);
                i += 1;
            }
            ',' => {
                tokens.push(Token::Comma);
                i += 1;
            }
            'π' => {
                tokens.push(Token::Ident("pi".to_string()));
                i += 1;
            }
            'τ' => {
                tokens.push(Token::Ident("tau".to_string()));
                i += 1;
            }
            'φ' => {
                tokens.push(Token::Ident("phi".to_string()));
                i += 1;
            }
            '0'..='9' | '.' => {
                let start = i;
                let mut seen_dot = c == '.';
                i += 1;
                while i < len {
                    let ch = chars[i];
                    if ch.is_ascii_digit() {
                        i += 1;
                    } else if ch == '.' {
                        if seen_dot {
                            return Err(CalcError::SyntaxError(
                                "Multiple decimal points in number".to_string(),
                            ));
                        }
                        seen_dot = true;
                        i += 1;
                    } else {
                        break;
                    }
                }

                // Check for scientific notation exponent e/E only if followed by optional +/- and digit
                if i < len && (chars[i] == 'e' || chars[i] == 'E') {
                    let mut exp_idx = i + 1;
                    if exp_idx < len && (chars[exp_idx] == '+' || chars[exp_idx] == '-') {
                        exp_idx += 1;
                    }
                    if exp_idx < len && chars[exp_idx].is_ascii_digit() {
                        i = exp_idx;
                        while i < len && chars[i].is_ascii_digit() {
                            i += 1;
                        }
                    }
                }

                let num_str: String = chars[start..i].iter().collect();
                if num_str == "." {
                    return Err(CalcError::SyntaxError("Invalid decimal point".to_string()));
                }
                let val = num_str.parse::<f64>().map_err(|_| {
                    CalcError::SyntaxError(format!("Invalid number: {num_str}"))
                })?;
                if !val.is_finite() {
                    return Err(CalcError::Overflow);
                }
                tokens.push(Token::Number(val));
            }
            _ if c.is_ascii_alphabetic() || c == '_' => {
                let start = i;
                i += 1;
                while i < len && (chars[i].is_ascii_alphanumeric() || chars[i] == '_') {
                    i += 1;
                }
                let ident: String = chars[start..i].iter().collect();
                tokens.push(Token::Ident(ident));
            }
            _ => {
                return Err(CalcError::SyntaxError(format!(
                    "Unexpected character: '{c}'"
                )));
            }
        }
    }

    Ok(tokens)
}

pub fn parse(input: &str) -> Result<Expr, CalcError> {
    let trimmed = input.trim();
    if trimmed.is_empty() {
        return Err(CalcError::SyntaxError("Empty expression".to_string()));
    }
    let tokens = tokenize(trimmed)?;
    if tokens.is_empty() {
        return Err(CalcError::SyntaxError("Empty expression".to_string()));
    }
    let mut parser = Parser {
        tokens,
        pos: 0,
        depth: 0,
    };
    let expr = parser.parse_expr(0)?;
    if parser.peek().is_some() {
        return Err(CalcError::SyntaxError(
            "Unexpected trailing input".to_string(),
        ));
    }
    Ok(expr)
}

struct Parser {
    tokens: Vec<Token>,
    pos: usize,
    depth: usize,
}

impl Parser {
    fn peek(&self) -> Option<&Token> {
        self.tokens.get(self.pos)
    }

    fn next(&mut self) -> Option<Token> {
        let tok = self.tokens.get(self.pos).cloned();
        if tok.is_some() {
            self.pos += 1;
        }
        tok
    }

    fn enter_depth(&mut self) -> Result<(), CalcError> {
        self.depth += 1;
        if self.depth > MAX_PARSER_DEPTH {
            return Err(CalcError::SyntaxError(
                "Expression nesting is too deep".to_string(),
            ));
        }
        Ok(())
    }

    fn exit_depth(&mut self) {
        self.depth = self.depth.saturating_sub(1);
    }

    fn can_start_implicit_mul(tok: &Token) -> bool {
        matches!(
            tok,
            Token::Number(_) | Token::Ident(_) | Token::LParen | Token::SqrtSym
        ) && !matches!(tok, Token::Ident(s) if s.eq_ignore_ascii_case("mod"))
    }

    fn parse_expr(&mut self, min_bp: u8) -> Result<Expr, CalcError> {
        self.enter_depth()?;
        let res = self.parse_expr_inner(min_bp);
        self.exit_depth();
        res
    }

    fn parse_expr_inner(&mut self, min_bp: u8) -> Result<Expr, CalcError> {
        let mut lhs = self.parse_prefix()?;

        loop {
            // Check postfix operators first
            if let Some(op) = self.peek().and_then(postfix_op) {
                let l_bp = 35;
                if l_bp < min_bp {
                    break;
                }
                self.next();
                lhs = Expr::Postfix {
                    op,
                    expr: Box::new(lhs),
                };
                continue;
            }

            // Check explicit binary operators
            if let Some((op, l_bp, r_bp)) = self.peek().and_then(infix_binding_power) {
                if l_bp < min_bp {
                    break;
                }
                self.next();
                let rhs = self.parse_expr(r_bp)?;
                lhs = Expr::Binary {
                    op,
                    left: Box::new(lhs),
                    right: Box::new(rhs),
                };
                continue;
            }

            // Check implicit multiplication (e.g., 2π, 2(3+4), (2)(3), 2sin(30))
            if let Some(next_tok) = self.peek() {
                if Self::can_start_implicit_mul(next_tok) {
                    let (l_bp, r_bp) = (20, 21);
                    if l_bp < min_bp {
                        break;
                    }
                    let rhs = self.parse_expr(r_bp)?;
                    lhs = Expr::Binary {
                        op: BinaryOp::Mul,
                        left: Box::new(lhs),
                        right: Box::new(rhs),
                    };
                    continue;
                }
            }

            break;
        }

        Ok(lhs)
    }

    fn parse_prefix(&mut self) -> Result<Expr, CalcError> {
        let tok = self
            .next()
            .ok_or_else(|| CalcError::SyntaxError("Unexpected end of expression".to_string()))?;

        match tok {
            Token::Number(n) => Ok(Expr::Number(n)),
            Token::Plus => {
                let expr = self.parse_expr(25)?;
                Ok(Expr::Unary {
                    op: UnaryOp::Pos,
                    expr: Box::new(expr),
                })
            }
            Token::Minus => {
                let expr = self.parse_expr(25)?;
                Ok(Expr::Unary {
                    op: UnaryOp::Neg,
                    expr: Box::new(expr),
                })
            }
            Token::SqrtSym => {
                let expr = self.parse_expr(33)?;
                Ok(Expr::Unary {
                    op: UnaryOp::Sqrt,
                    expr: Box::new(expr),
                })
            }
            Token::LParen => {
                if matches!(self.peek(), Some(Token::RParen)) {
                    return Err(CalcError::SyntaxError("Empty parentheses".to_string()));
                }
                let inner = self.parse_expr(0)?;
                match self.next() {
                    Some(Token::RParen) => Ok(inner),
                    _ => Err(CalcError::SyntaxError(
                        "Missing closing parenthesis ')'".to_string(),
                    )),
                }
            }
            Token::Pipe => {
                if matches!(self.peek(), Some(Token::Pipe)) {
                    return Err(CalcError::SyntaxError("Empty absolute value".to_string()));
                }
                let inner = self.parse_expr(0)?;
                match self.next() {
                    Some(Token::Pipe) => Ok(Expr::Call {
                        name: "abs".to_string(),
                        args: vec![inner],
                    }),
                    _ => Err(CalcError::SyntaxError(
                        "Missing closing '|' bar".to_string(),
                    )),
                }
            }
            Token::Ident(name) => {
                if matches!(self.peek(), Some(Token::LParen)) {
                    self.next(); // consume '('
                    let mut args = Vec::new();
                    if matches!(self.peek(), Some(Token::RParen)) {
                        return Err(CalcError::SyntaxError(format!(
                            "Function '{name}' requires an argument"
                        )));
                    }
                    loop {
                        args.push(self.parse_expr(0)?);
                        match self.peek() {
                            Some(Token::Comma) => {
                                self.next();
                            }
                            Some(Token::RParen) => {
                                self.next();
                                break;
                            }
                            _ => {
                                return Err(CalcError::SyntaxError(format!(
                                    "Missing ')' after arguments to '{name}'"
                                )));
                            }
                        }
                    }
                    Ok(Expr::Call { name, args })
                } else if is_prefix_function_without_parens(&name) {
                    // Support expressions like `sin 30` or `log 100` safely
                    let arg = self.parse_expr(25)?;
                    Ok(Expr::Call {
                        name,
                        args: vec![arg],
                    })
                } else {
                    Ok(Expr::Constant(name))
                }
            }
            other => Err(CalcError::SyntaxError(format!(
                "Unexpected token: {other:?}"
            ))),
        }
    }
}

fn is_prefix_function_without_parens(name: &str) -> bool {
    matches!(
        name.to_ascii_lowercase().as_str(),
        "sin"
            | "cos"
            | "tan"
            | "asin"
            | "acos"
            | "atan"
            | "sinh"
            | "cosh"
            | "tanh"
            | "log10"
            | "log"
            | "ln"
            | "sqrt"
            | "cbrt"
            | "abs"
            | "exp"
    )
}

fn postfix_op(tok: &Token) -> Option<PostfixOp> {
    match tok {
        Token::Bang => Some(PostfixOp::Factorial),
        Token::Percent => Some(PostfixOp::Percent),
        Token::SquareSup => Some(PostfixOp::Square),
        Token::CubeSup => Some(PostfixOp::Cube),
        _ => None,
    }
}

fn infix_binding_power(tok: &Token) -> Option<(BinaryOp, u8, u8)> {
    match tok {
        Token::Plus => Some((BinaryOp::Add, 10, 11)),
        Token::Minus => Some((BinaryOp::Sub, 10, 11)),
        Token::Star => Some((BinaryOp::Mul, 20, 21)),
        Token::Slash => Some((BinaryOp::Div, 20, 21)),
        Token::Ident(s) if s.eq_ignore_ascii_case("mod") => Some((BinaryOp::Mod, 20, 21)),
        Token::Caret => Some((BinaryOp::Pow, 32, 31)), // right-associative, tighter than unary -
        _ => None,
    }
}
