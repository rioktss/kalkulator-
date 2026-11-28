use crate::constants::{MAX_PRECISION, MIN_PRECISION};
use crate::errors::CalcError;

pub fn format_number(value: f64, precision: u8) -> Result<String, CalcError> {
    if precision < MIN_PRECISION || precision > MAX_PRECISION {
        return Err(CalcError::InvalidPrecision);
    }
    if !value.is_finite() {
        return Err(if value.is_nan() {
            CalcError::DomainError("Undefined mathematical result".to_string())
        } else {
            CalcError::Overflow
        });
    }

    let clean = if value.abs() < 1e-14 { 0.0 } else { value };
    if clean == 0.0 {
        return Ok("0".to_string());
    }

    let abs_val = clean.abs();
    let p = precision as usize;

    // Use scientific notation for very large or very small non-zero numbers
    let sci_lower_threshold = 10f64.powi(-((precision as i32).min(9)));
    if abs_val >= 1e12 || abs_val < sci_lower_threshold {
        return Ok(format_scientific(clean, p.min(10)));
    }

    // Round to requested decimal places to remove binary floating-point artifacts
    let formatted = format!("{clean:.p$}");
    let trimmed = trim_decimal_zeros(&formatted);

    // If rounding a tiny non-zero value produced "0", fall back to scientific notation
    if trimmed == "0" || trimmed == "-0" {
        return Ok(format_scientific(clean, p.min(8)));
    }

    Ok(trimmed)
}

pub fn format_scientific_optional(value: f64, precision: u8) -> Option<String> {
    if !value.is_finite() || value == 0.0 {
        return None;
    }
    let abs = value.abs();
    if abs >= 1e6 || abs < 1e-4 {
        Some(format_scientific(value, (precision as usize).clamp(2, 8)))
    } else {
        None
    }
}

pub fn format_scientific(value: f64, sig_decimals: usize) -> String {
    let raw = format!("{value:.sig_decimals$e}");
    if let Some((mantissa, exp)) = raw.split_once('e') {
        let trimmed_mantissa = trim_decimal_zeros(mantissa);
        format!("{trimmed_mantissa}e{exp}")
    } else {
        raw
    }
}

fn trim_decimal_zeros(s: &str) -> String {
    if !s.contains('.') {
        return if s == "-0" { "0".to_string() } else { s.to_string() };
    }
    let trimmed = s.trim_end_matches('0').trim_end_matches('.');
    if trimmed == "-0" || trimmed.is_empty() {
        "0".to_string()
    } else {
        trimmed.to_string()
    }
}
