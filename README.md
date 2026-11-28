# Calculator — Liquid Glass Android App (Kotlin + Rust JNI)

An offline, ad-free Android calculator combining a **Jetpack Compose Liquid Glass UI** with a **native Rust mathematical calculation engine** bridged via JNI.

## Architecture

- **Rust Calculation Engine (`rust-engine/`)**
  - `src/parser.rs`: Tokenizer and depth-limited Pratt AST parser supporting operator precedence, parentheses, implicit multiplication, and scientific notation (`1.5e-4`).
  - `src/evaluator.rs`: AST evaluator with `ans` support and structured error handling.
  - `src/arithmetic.rs`: Checked `+`, `-`, `×`, `÷`, `mod`, `%`, unary negation, and right-associative exponentiation (`^`).
  - `src/scientific.rs`: `sin`, `cos`, `tan`, `asin`, `acos`, `atan`, `sinh`, `cosh`, `tanh`, `log10`, `ln`, `sqrt`, `cbrt`, `abs`, `exp`, `pow10`, `1/x`, and factorial (`0! .. 170!`) in `DEG` and `RAD`.
  - `src/unit_converter.rs`: 8 categories (Length, Weight, Temperature, Area, Volume, Speed, Time, Digital Data).
  - `src/memory.rs`: Thread-safe memory store (`MC`, `MR`, `M+`, `M-`, `MS`).
  - `src/formatter.rs`: Precision-aware formatting (1–15 digits) with floating-point noise cleanup and scientific notation fallback.
  - `src/jni_bridge.rs`: Panic-safe JNI exports (`catch_unwind`) returning structured JSON payloads to Kotlin.

- **Android UI & Persistence (`app/src/main/java/com/example/`)**
  - `core/RustBridge.kt`: Loads `librust_calculator.so` and translates native JSON responses into `RustResult<T>`.
  - `viewmodel/CalculatorViewModel.kt`: Unidirectional state flow, live expression preview, memory, converter, and settings actions.
  - `data/`: Room database (`calculation_history`) + Jetpack DataStore (`calculator_settings`).
  - `ui/`: Liquid Glass components (`GlassPanel`, `GlassButton`, `GlassTopBar`, `CalculatorDisplay`, `CalculatorKeypad`) using Android 12+ `RenderEffect` backdrop blur, specular borders, and spring animations.

## Precision & Domain Limits

- Uses IEEE 754 `f64` double-precision floating-point arithmetic (~15–17 significant decimal digits).
- Configurable display decimal precision from 1 to 15 digits.
- Factorials are supported for non-negative integers `0 <= n <= 170` (`171!` returns an overflow error).
- Division by zero, `tan(90°)`, `sqrt` of negative numbers, `ln`/`log10` of `<= 0`, and `asin`/`acos` outside `[-1, 1]` return safe domain errors without crashing.

## Building Native Rust Libraries

Ensure Rust (`rustup`, `cargo`) and the Android NDK are installed with targets `aarch64-linux-android`, `armv7-linux-androideabi`, and `x86_64-linux-android`:

```bash
./build-rust.sh
```

This runs `cargo test`, builds the host shared library for JVM/Robolectric unit tests, and outputs stripped `librust_calculator.so` binaries into:
- `app/src/main/jniLibs/arm64-v8a/librust_calculator.so`
- `app/src/main/jniLibs/armeabi-v7a/librust_calculator.so`
- `app/src/main/jniLibs/x86_64/librust_calculator.so`

## Running Tests & Building APK

```bash
# Run unit & Robolectric tests
gradle :app:testDebugUnitTest

# Build Debug APK
gradle :app:assembleDebug
```
