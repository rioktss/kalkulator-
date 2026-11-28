use crate::arithmetic::validate_finite;
use crate::constants::{MAX_FACTORIAL_N, PI};
use crate::errors::CalcError;
use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
pub enum AngleMode {
    Deg,
    Rad,
}

impl AngleMode {
    pub fn from_str_lossy(s: &str) -> Self {
        if s.eq_ignore_ascii_case("RAD") {
            AngleMode::Rad
        } else {
            AngleMode::Deg
        }
    }
}

const TRIG_ZERO_EPS: f64 = 1e-12;

fn snap_trig_zero(v: f64) -> f64 {
    if v.abs() < TRIG_ZERO_EPS {
        0.0
    } else {
        v
    }
}

fn to_radians(angle: f64, mode: AngleMode) -> f64 {
    match mode {
        AngleMode::Deg => angle.to_radians(),
        AngleMode::Rad => angle,
    }
}

fn from_radians(rad: f64, mode: AngleMode) -> f64 {
    match mode {
        AngleMode::Deg => rad.to_degrees(),
        AngleMode::Rad => rad,
    }
}

pub fn sin(x: f64, mode: AngleMode) -> Result<f64, CalcError> {
    if mode == AngleMode::Deg {
        let norm = x.rem_euclid(360.0);
        if (norm - 0.0).abs() < 1e-12
            || (norm - 180.0).abs() < 1e-12
            || (norm - 360.0).abs() < 1e-12
        {
            return Ok(0.0);
        }
        if (norm - 90.0).abs() < 1e-12 {
            return Ok(1.0);
        }
        if (norm - 270.0).abs() < 1e-12 {
            return Ok(-1.0);
        }
    }
    let val = snap_trig_zero(to_radians(x, mode).sin());
    validate_finite(val)
}

pub fn cos(x: f64, mode: AngleMode) -> Result<f64, CalcError> {
    if mode == AngleMode::Deg {
        let norm = x.rem_euclid(360.0);
        if (norm - 90.0).abs() < 1e-12 || (norm - 270.0).abs() < 1e-12 {
            return Ok(0.0);
        }
        if (norm - 0.0).abs() < 1e-12 || (norm - 360.0).abs() < 1e-12 {
            return Ok(1.0);
        }
        if (norm - 180.0).abs() < 1e-12 {
            return Ok(-1.0);
        }
    }
    let val = snap_trig_zero(to_radians(x, mode).cos());
    validate_finite(val)
}

pub fn tan(x: f64, mode: AngleMode) -> Result<f64, CalcError> {
    if mode == AngleMode::Deg {
        let norm = x.rem_euclid(180.0);
        if (norm - 90.0).abs() < 1e-12 {
            return Err(CalcError::DomainError("tan(90°) is undefined".to_string()));
        }
        if (norm - 0.0).abs() < 1e-12 || (norm - 180.0).abs() < 1e-12 {
            return Ok(0.0);
        }
        if (norm - 45.0).abs() < 1e-12 {
            return Ok(1.0);
        }
        if (norm - 135.0).abs() < 1e-12 {
            return Ok(-1.0);
        }
    } else {
        let c = to_radians(x, mode).cos();
        if c.abs() < 1e-14 {
            return Err(CalcError::DomainError(
                "Tangent undefined at odd multiples of π/2".to_string(),
            ));
        }
    }
    let rad = to_radians(x, mode);
    let val = snap_trig_zero(rad.sin() / rad.cos());
    validate_finite(val)
}

pub fn asin(x: f64, mode: AngleMode) -> Result<f64, CalcError> {
    if x < -1.0 - TRIG_ZERO_EPS || x > 1.0 + TRIG_ZERO_EPS {
        return Err(CalcError::DomainError(
            "asin input must be in [-1, 1]".to_string(),
        ));
    }
    let clamped = x.clamp(-1.0, 1.0);
    let res = from_radians(clamped.asin(), mode);
    validate_finite(snap_trig_zero(res))
}

pub fn acos(x: f64, mode: AngleMode) -> Result<f64, CalcError> {
    if x < -1.0 - TRIG_ZERO_EPS || x > 1.0 + TRIG_ZERO_EPS {
        return Err(CalcError::DomainError(
            "acos input must be in [-1, 1]".to_string(),
        ));
    }
    let clamped = x.clamp(-1.0, 1.0);
    let res = from_radians(clamped.acos(), mode);
    validate_finite(snap_trig_zero(res))
}

pub fn atan(x: f64, mode: AngleMode) -> Result<f64, CalcError> {
    let res = from_radians(x.atan(), mode);
    validate_finite(snap_trig_zero(res))
}

pub fn sinh(x: f64) -> Result<f64, CalcError> {
    validate_finite(snap_trig_zero(x.sinh()))
}

pub fn cosh(x: f64) -> Result<f64, CalcError> {
    validate_finite(x.cosh())
}

pub fn tanh(x: f64) -> Result<f64, CalcError> {
    validate_finite(snap_trig_zero(x.tanh()))
}

pub fn log10(x: f64) -> Result<f64, CalcError> {
    if x <= 0.0 {
        return Err(CalcError::DomainError(
            "log10 requires a positive argument".to_string(),
        ));
    }
    validate_finite(x.log10())
}

pub fn ln(x: f64) -> Result<f64, CalcError> {
    if x <= 0.0 {
        return Err(CalcError::DomainError(
            "ln requires a positive argument".to_string(),
        ));
    }
    validate_finite(x.ln())
}

pub fn sqrt(x: f64) -> Result<f64, CalcError> {
    if x < 0.0 {
        return Err(CalcError::DomainError(
            "Square root of negative number".to_string(),
        ));
    }
    validate_finite(x.sqrt())
}

pub fn cbrt(x: f64) -> Result<f64, CalcError> {
    validate_finite(x.cbrt())
}

pub fn abs(x: f64) -> Result<f64, CalcError> {
    validate_finite(x.abs())
}

pub fn reciprocal(x: f64) -> Result<f64, CalcError> {
    if x == 0.0 {
        return Err(CalcError::DivisionByZero);
    }
    validate_finite(1.0 / x)
}

pub fn exp(x: f64) -> Result<f64, CalcError> {
    validate_finite(x.exp())
}

pub fn pow10(x: f64) -> Result<f64, CalcError> {
    validate_finite(10f64.powf(x))
}

pub fn square(x: f64) -> Result<f64, CalcError> {
    validate_finite(x * x)
}

pub fn cube(x: f64) -> Result<f64, CalcError> {
    validate_finite(x * x * x)
}

pub fn factorial(x: f64) -> Result<f64, CalcError> {
    if !x.is_finite() {
        return Err(CalcError::Overflow);
    }
    if x < 0.0 {
        return Err(CalcError::DomainError(
            "Factorial is undefined for negative numbers".to_string(),
        ));
    }
    let rounded = x.round();
    if (x - rounded).abs() > 1e-12 {
        return Err(CalcError::DomainError(
            "Factorial requires a non-negative integer".to_string(),
        ));
    }
    let n = rounded as u64;
    if n > MAX_FACTORIAL_N {
        return Err(CalcError::Overflow);
    }
    let mut acc = 1.0_f64;
    for i in 2..=n {
        acc *= i as f64;
    }
    validate_finite(acc)
}

#[allow(dead_code)]
pub fn pi_rad_check(x: f64) -> f64 {
    x % (2.0 * PI)
}
