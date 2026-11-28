use crate::arithmetic::validate_finite;
use crate::errors::CalcError;
use crate::formatter::{format_number, format_scientific_optional};
use serde::Serialize;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize)]
pub enum UnitCategory {
    Length,
    Weight,
    Temperature,
    Area,
    Volume,
    Speed,
    Time,
    Data,
}

impl UnitCategory {
    pub fn from_id(id: &str) -> Result<Self, CalcError> {
        match id.to_ascii_lowercase().as_str() {
            "length" => Ok(UnitCategory::Length),
            "weight" | "mass" => Ok(UnitCategory::Weight),
            "temperature" | "temp" => Ok(UnitCategory::Temperature),
            "area" => Ok(UnitCategory::Area),
            "volume" => Ok(UnitCategory::Volume),
            "speed" => Ok(UnitCategory::Speed),
            "time" => Ok(UnitCategory::Time),
            "data" | "digital_data" => Ok(UnitCategory::Data),
            _ => Err(CalcError::UnknownUnit(format!("Unknown category: {id}"))),
        }
    }

    pub fn id(&self) -> &'static str {
        match self {
            UnitCategory::Length => "length",
            UnitCategory::Weight => "weight",
            UnitCategory::Temperature => "temperature",
            UnitCategory::Area => "area",
            UnitCategory::Volume => "volume",
            UnitCategory::Speed => "speed",
            UnitCategory::Time => "time",
            UnitCategory::Data => "data",
        }
    }

    pub fn label(&self) -> &'static str {
        match self {
            UnitCategory::Length => "Length",
            UnitCategory::Weight => "Weight",
            UnitCategory::Temperature => "Temperature",
            UnitCategory::Area => "Area",
            UnitCategory::Volume => "Volume",
            UnitCategory::Speed => "Speed",
            UnitCategory::Time => "Time",
            UnitCategory::Data => "Digital Data",
        }
    }
}

#[derive(Debug, Clone, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct UnitInfo {
    pub id: &'static str,
    pub symbol: &'static str,
    pub name: &'static str,
}

#[derive(Debug, Clone, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct CategoryCatalog {
    pub id: &'static str,
    pub label: &'static str,
    pub units: Vec<UnitInfo>,
}

#[derive(Debug, Clone, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct ConversionResult {
    pub value: f64,
    pub formatted: String,
    pub scientific_notation: Option<String>,
}

pub fn get_unit_catalog() -> Vec<CategoryCatalog> {
    let categories = [
        UnitCategory::Length,
        UnitCategory::Weight,
        UnitCategory::Temperature,
        UnitCategory::Area,
        UnitCategory::Volume,
        UnitCategory::Speed,
        UnitCategory::Time,
        UnitCategory::Data,
    ];
    categories
        .iter()
        .map(|cat| CategoryCatalog {
            id: cat.id(),
            label: cat.label(),
            units: units_for_category(*cat),
        })
        .collect()
}

pub fn units_for_category(cat: UnitCategory) -> Vec<UnitInfo> {
    match cat {
        UnitCategory::Length => vec![
            UnitInfo { id: "mm", symbol: "mm", name: "Millimeter" },
            UnitInfo { id: "cm", symbol: "cm", name: "Centimeter" },
            UnitInfo { id: "m", symbol: "m", name: "Meter" },
            UnitInfo { id: "km", symbol: "km", name: "Kilometer" },
            UnitInfo { id: "in", symbol: "in", name: "Inch" },
            UnitInfo { id: "ft", symbol: "ft", name: "Foot" },
            UnitInfo { id: "yd", symbol: "yd", name: "Yard" },
            UnitInfo { id: "mi", symbol: "mi", name: "Mile" },
            UnitInfo { id: "nmi", symbol: "nmi", name: "Nautical Mile" },
        ],
        UnitCategory::Weight => vec![
            UnitInfo { id: "mg", symbol: "mg", name: "Milligram" },
            UnitInfo { id: "g", symbol: "g", name: "Gram" },
            UnitInfo { id: "kg", symbol: "kg", name: "Kilogram" },
            UnitInfo { id: "t", symbol: "t", name: "Metric Ton" },
            UnitInfo { id: "oz", symbol: "oz", name: "Ounce" },
            UnitInfo { id: "lb", symbol: "lb", name: "Pound" },
            UnitInfo { id: "st", symbol: "st", name: "Stone" },
        ],
        UnitCategory::Temperature => vec![
            UnitInfo { id: "c", symbol: "°C", name: "Celsius" },
            UnitInfo { id: "f", symbol: "°F", name: "Fahrenheit" },
            UnitInfo { id: "k", symbol: "K", name: "Kelvin" },
        ],
        UnitCategory::Area => vec![
            UnitInfo { id: "mm2", symbol: "mm²", name: "Square Millimeter" },
            UnitInfo { id: "cm2", symbol: "cm²", name: "Square Centimeter" },
            UnitInfo { id: "m2", symbol: "m²", name: "Square Meter" },
            UnitInfo { id: "ha", symbol: "ha", name: "Hectare" },
            UnitInfo { id: "km2", symbol: "km²", name: "Square Kilometer" },
            UnitInfo { id: "in2", symbol: "in²", name: "Square Inch" },
            UnitInfo { id: "ft2", symbol: "ft²", name: "Square Foot" },
            UnitInfo { id: "yd2", symbol: "yd²", name: "Square Yard" },
            UnitInfo { id: "acre", symbol: "ac", name: "Acre" },
            UnitInfo { id: "mi2", symbol: "mi²", name: "Square Mile" },
        ],
        UnitCategory::Volume => vec![
            UnitInfo { id: "ml", symbol: "mL", name: "Milliliter" },
            UnitInfo { id: "l", symbol: "L", name: "Liter" },
            UnitInfo { id: "m3", symbol: "m³", name: "Cubic Meter" },
            UnitInfo { id: "tsp", symbol: "tsp", name: "Teaspoon (US)" },
            UnitInfo { id: "tbsp", symbol: "tbsp", name: "Tablespoon (US)" },
            UnitInfo { id: "floz", symbol: "fl oz", name: "Fluid Ounce (US)" },
            UnitInfo { id: "cup", symbol: "cup", name: "Cup (US)" },
            UnitInfo { id: "pt", symbol: "pt", name: "Pint (US)" },
            UnitInfo { id: "qt", symbol: "qt", name: "Quart (US)" },
            UnitInfo { id: "gal", symbol: "gal", name: "Gallon (US)" },
        ],
        UnitCategory::Speed => vec![
            UnitInfo { id: "mps", symbol: "m/s", name: "Meters per second" },
            UnitInfo { id: "kmh", symbol: "km/h", name: "Kilometers per hour" },
            UnitInfo { id: "mph", symbol: "mph", name: "Miles per hour" },
            UnitInfo { id: "fps", symbol: "ft/s", name: "Feet per second" },
            UnitInfo { id: "knot", symbol: "kn", name: "Knot" },
            UnitInfo { id: "mach", symbol: "Ma", name: "Mach (std)" },
        ],
        UnitCategory::Time => vec![
            UnitInfo { id: "ms", symbol: "ms", name: "Millisecond" },
            UnitInfo { id: "s", symbol: "s", name: "Second" },
            UnitInfo { id: "min", symbol: "min", name: "Minute" },
            UnitInfo { id: "h", symbol: "h", name: "Hour" },
            UnitInfo { id: "d", symbol: "d", name: "Day" },
            UnitInfo { id: "wk", symbol: "wk", name: "Week" },
            UnitInfo { id: "mo", symbol: "mo", name: "Month (30.4375d)" },
            UnitInfo { id: "yr", symbol: "yr", name: "Year (365.25d)" },
        ],
        UnitCategory::Data => vec![
            UnitInfo { id: "bit", symbol: "b", name: "Bit" },
            UnitInfo { id: "byte", symbol: "B", name: "Byte" },
            UnitInfo { id: "kb", symbol: "KB", name: "Kilobyte (10³)" },
            UnitInfo { id: "mb", symbol: "MB", name: "Megabyte (10⁶)" },
            UnitInfo { id: "gb", symbol: "GB", name: "Gigabyte (10⁹)" },
            UnitInfo { id: "tb", symbol: "TB", name: "Terabyte (10¹²)" },
            UnitInfo { id: "pb", symbol: "PB", name: "Petabyte (10¹⁵)" },
            UnitInfo { id: "kib", symbol: "KiB", name: "Kibibyte (2¹⁰)" },
            UnitInfo { id: "mib", symbol: "MiB", name: "Mebibyte (2²⁰)" },
            UnitInfo { id: "gib", symbol: "GiB", name: "Gibibyte (2³⁰)" },
        ],
    }
}

fn linear_factor_to_base(cat: UnitCategory, unit: &str) -> Option<f64> {
    let u = unit.to_ascii_lowercase();
    match cat {
        UnitCategory::Length => match u.as_str() {
            "mm" => Some(0.001),
            "cm" => Some(0.01),
            "m" => Some(1.0),
            "km" => Some(1000.0),
            "in" => Some(0.0254),
            "ft" => Some(0.3048),
            "yd" => Some(0.9144),
            "mi" => Some(1609.344),
            "nmi" => Some(1852.0),
            _ => None,
        },
        UnitCategory::Weight => match u.as_str() {
            "mg" => Some(1e-6),
            "g" => Some(0.001),
            "kg" => Some(1.0),
            "t" => Some(1000.0),
            "oz" => Some(0.028_349_523_125),
            "lb" => Some(0.453_592_37),
            "st" => Some(6.350_293_18),
            _ => None,
        },
        UnitCategory::Area => match u.as_str() {
            "mm2" => Some(1e-6),
            "cm2" => Some(1e-4),
            "m2" => Some(1.0),
            "ha" => Some(10_000.0),
            "km2" => Some(1_000_000.0),
            "in2" => Some(0.000_645_16),
            "ft2" => Some(0.092_903_04),
            "yd2" => Some(0.836_127_36),
            "acre" => Some(4_046.856_422_4),
            "mi2" => Some(2_589_988.110_336),
            _ => None,
        },
        UnitCategory::Volume => match u.as_str() {
            "ml" => Some(0.001),
            "l" => Some(1.0),
            "m3" => Some(1000.0),
            "tsp" => Some(0.004_928_921_593_75),
            "tbsp" => Some(0.014_786_764_781_25),
            "floz" => Some(0.029_573_529_562_5),
            "cup" => Some(0.236_588_236_5),
            "pt" => Some(0.473_176_473),
            "qt" => Some(0.946_352_946),
            "gal" => Some(3.785_411_784),
            _ => None,
        },
        UnitCategory::Speed => match u.as_str() {
            "mps" => Some(1.0),
            "kmh" => Some(1.0 / 3.6),
            "mph" => Some(0.44704),
            "fps" => Some(0.3048),
            "knot" => Some(1852.0 / 3600.0),
            "mach" => Some(340.29),
            _ => None,
        },
        UnitCategory::Time => match u.as_str() {
            "ms" => Some(0.001),
            "s" => Some(1.0),
            "min" => Some(60.0),
            "h" => Some(3600.0),
            "d" => Some(86_400.0),
            "wk" => Some(604_800.0),
            "mo" => Some(2_629_800.0),  // 30.4375 days
            "yr" => Some(31_557_600.0), // 365.25 days
            _ => None,
        },
        UnitCategory::Data => match u.as_str() {
            "bit" => Some(0.125),
            "byte" => Some(1.0),
            "kb" => Some(1_000.0),
            "mb" => Some(1_000_000.0),
            "gb" => Some(1_000_000_000.0),
            "tb" => Some(1_000_000_000_000.0),
            "pb" => Some(1_000_000_000_000_000.0),
            "kib" => Some(1_024.0),
            "mib" => Some(1_048_576.0),
            "gib" => Some(1_073_741_824.0),
            _ => None,
        },
        UnitCategory::Temperature => None,
    }
}

fn convert_temperature(from: &str, to: &str, value: f64) -> Result<f64, CalcError> {
    let celsius = match from.to_ascii_lowercase().as_str() {
        "c" => value,
        "f" => (value - 32.0) * 5.0 / 9.0,
        "k" => value - 273.15,
        _ => return Err(CalcError::UnknownUnit(from.to_string())),
    };

    let result = match to.to_ascii_lowercase().as_str() {
        "c" => celsius,
        "f" => celsius * 9.0 / 5.0 + 32.0,
        "k" => celsius + 273.15,
        _ => return Err(CalcError::UnknownUnit(to.to_string())),
    };

    validate_finite(result)
}

pub fn convert_unit(
    category: &str,
    from_unit: &str,
    to_unit: &str,
    value: f64,
    precision: u8,
) -> Result<ConversionResult, CalcError> {
    let input = validate_finite(value)?;
    let cat = UnitCategory::from_id(category)?;

    let raw = if cat == UnitCategory::Temperature {
        convert_temperature(from_unit, to_unit, input)?
    } else {
        let from_factor = linear_factor_to_base(cat, from_unit)
            .ok_or_else(|| CalcError::UnknownUnit(from_unit.to_string()))?;
        let to_factor = linear_factor_to_base(cat, to_unit)
            .ok_or_else(|| CalcError::UnknownUnit(to_unit.to_string()))?;
        validate_finite((input * from_factor) / to_factor)?
    };

    let formatted = format_number(raw, precision)?;
    let scientific_notation = format_scientific_optional(raw, precision);

    Ok(ConversionResult {
        value: raw,
        formatted,
        scientific_notation,
    })
}
