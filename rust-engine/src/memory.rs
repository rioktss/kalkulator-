use crate::arithmetic;
use crate::errors::CalcError;
use crate::formatter::format_number;
use serde::Serialize;
use std::sync::Mutex;

#[derive(Debug, Clone, Default)]
struct MemoryState {
    value: f64,
    has_value: bool,
}

#[derive(Debug, Clone, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct MemorySnapshot {
    pub value: f64,
    pub formatted: String,
    pub has_value: bool,
}

pub struct MemoryManager {
    state: Mutex<MemoryState>,
}

impl MemoryManager {
    pub const fn new() -> Self {
        Self {
            state: Mutex::new(MemoryState {
                value: 0.0,
                has_value: false,
            }),
        }
    }

    pub fn execute(
        &self,
        op: &str,
        operand: f64,
        precision: u8,
    ) -> Result<MemorySnapshot, CalcError> {
        let mut guard = self
            .state
            .lock()
            .unwrap_or_else(|poisoned| poisoned.into_inner());

        match op.to_ascii_uppercase().as_str() {
            "MC" => {
                guard.value = 0.0;
                guard.has_value = false;
            }
            "MR" | "GET" => {
                // Read current state
            }
            "MS" => {
                let valid = arithmetic::validate_finite(operand)?;
                guard.value = valid;
                guard.has_value = true;
            }
            "M+" => {
                let valid = arithmetic::validate_finite(operand)?;
                guard.value = arithmetic::add(guard.value, valid)?;
                guard.has_value = true;
            }
            "M-" => {
                let valid = arithmetic::validate_finite(operand)?;
                guard.value = arithmetic::sub(guard.value, valid)?;
                guard.has_value = true;
            }
            other => {
                return Err(CalcError::SyntaxError(format!(
                    "Unknown memory operation: {other}"
                )));
            }
        }

        let formatted = format_number(guard.value, precision)?;
        Ok(MemorySnapshot {
            value: guard.value,
            formatted,
            has_value: guard.has_value,
        })
    }
}

pub static GLOBAL_MEMORY: MemoryManager = MemoryManager::new();
