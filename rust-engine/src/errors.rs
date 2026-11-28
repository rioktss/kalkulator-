use serde::Serialize;
use std::fmt;

#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub enum CalcError {
    DivisionByZero,
    DomainError(String),
    Overflow,
    SyntaxError(String),
    UnknownFunction(String),
    UnknownIdentifier(String),
    InvalidPrecision,
    UnknownUnit(String),
    IncompatibleUnits(String, String),
}

impl CalcError {
    pub fn error_code(&self) -> &'static str {
        match self {
            CalcError::DivisionByZero => "DIVISION_BY_ZERO",
            CalcError::DomainError(_) => "DOMAIN_ERROR",
            CalcError::Overflow => "OVERFLOW",
            CalcError::SyntaxError(_) => "SYNTAX_ERROR",
            CalcError::UnknownFunction(_) => "UNKNOWN_FUNCTION",
            CalcError::UnknownIdentifier(_) => "UNKNOWN_IDENTIFIER",
            CalcError::InvalidPrecision => "INVALID_PRECISION",
            CalcError::UnknownUnit(_) => "UNKNOWN_UNIT",
            CalcError::IncompatibleUnits(_, _) => "INCOMPATIBLE_UNITS",
        }
    }

    pub fn user_message(&self) -> String {
        self.to_string()
    }
}

impl fmt::Display for CalcError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            CalcError::DivisionByZero => write!(f, "Cannot divide by zero"),
            CalcError::DomainError(msg) => write!(f, "{msg}"),
            CalcError::Overflow => write!(f, "Result is too large"),
            CalcError::SyntaxError(msg) => write!(f, "{msg}"),
            CalcError::UnknownFunction(name) => write!(f, "Unknown function: {name}"),
            CalcError::UnknownIdentifier(name) => write!(f, "Unknown symbol: {name}"),
            CalcError::InvalidPrecision => write!(f, "Precision must be between 1 and 15"),
            CalcError::UnknownUnit(unit) => write!(f, "Unknown unit: {unit}"),
            CalcError::IncompatibleUnits(a, b) => {
                write!(f, "Cannot convert between {a} and {b}")
            }
        }
    }
}

impl std::error::Error for CalcError {}
