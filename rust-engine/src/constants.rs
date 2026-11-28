pub const PI: f64 = std::f64::consts::PI;
pub const E: f64 = std::f64::consts::E;
pub const TAU: f64 = std::f64::consts::TAU;
pub const PHI: f64 = 1.618_033_988_749_895;

pub const MAX_FACTORIAL_N: u64 = 170;
pub const DEFAULT_PRECISION: u8 = 10;
pub const MIN_PRECISION: u8 = 1;
pub const MAX_PRECISION: u8 = 15;
pub const MAX_PARSER_DEPTH: usize = 128;

pub fn lookup_constant(name: &str, ans: f64) -> Option<f64> {
    match name.to_ascii_lowercase().as_str() {
        "pi" | "π" => Some(PI),
        "e" => Some(E),
        "tau" | "τ" => Some(TAU),
        "phi" | "φ" => Some(PHI),
        "ans" => Some(ans),
        _ => None,
    }
}
