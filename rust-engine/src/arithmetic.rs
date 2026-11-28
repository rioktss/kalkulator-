use crate::errors::CalcError;

#[inline]
pub fn validate_finite(val: f64) -> Result<f64, CalcError> {
    if val.is_nan() {
        Err(CalcError::DomainError("Undefined mathematical result".to_string()))
    } else if val.is_infinite() {
        Err(CalcError::Overflow)
    } else if val == 0.0 {
        Ok(0.0)
    } else {
        Ok(val)
    }
}

pub fn add(a: f64, b: f64) -> Result<f64, CalcError> {
    validate_finite(a + b)
}

pub fn sub(a: f64, b: f64) -> Result<f64, CalcError> {
    validate_finite(a - b)
}

pub fn mul(a: f64, b: f64) -> Result<f64, CalcError> {
    validate_finite(a * b)
}

pub fn div(a: f64, b: f64) -> Result<f64, CalcError> {
    if b == 0.0 {
        return Err(CalcError::DivisionByZero);
    }
    validate_finite(a / b)
}

pub fn modulo(a: f64, b: f64) -> Result<f64, CalcError> {
    if b == 0.0 {
        return Err(CalcError::DivisionByZero);
    }
    validate_finite(a % b)
}

pub fn negate(a: f64) -> Result<f64, CalcError> {
    validate_finite(-a)
}

pub fn percent(a: f64) -> Result<f64, CalcError> {
    validate_finite(a / 100.0)
}

pub fn pow(base: f64, exp: f64) -> Result<f64, CalcError> {
    if base == 0.0 && exp < 0.0 {
        return Err(CalcError::DivisionByZero);
    }
    if base < 0.0 && (exp - exp.round()).abs() > 1e-12 {
        return Err(CalcError::DomainError(
            "Negative base with fractional exponent is not real".to_string(),
        ));
    }
    let result = base.powf(exp);
    validate_finite(result)
}
