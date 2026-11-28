#!/usr/bin/env bash
set -euo pipefail

if [ -f "$HOME/.cargo/env" ]; then
  # shellcheck disable=SC1091
  source "$HOME/.cargo/env"
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RUST_DIR="$SCRIPT_DIR/rust-engine"
JNI_LIBS_DIR="$SCRIPT_DIR/app/src/main/jniLibs"

SDK_ROOT="${ANDROID_SDK_ROOT:-/opt/android/sdk}"
NDK_DIR="${ANDROID_NDK_HOME:-$(ls -d "$SDK_ROOT"/ndk/* 2>/dev/null | sort -V | tail -n 1)}"
if [ -z "$NDK_DIR" ] || [ ! -d "$NDK_DIR" ]; then
  echo "ERROR: Android NDK not found under $SDK_ROOT/ndk"
  exit 1
fi

TOOLCHAIN_BIN="$NDK_DIR/toolchains/llvm/prebuilt/linux-x86_64/bin"
API_LEVEL=24

echo "Using NDK: $NDK_DIR"
echo "Running Rust unit tests..."
(cd "$RUST_DIR" && cargo test)

echo "Building host shared library for JVM / Robolectric tests..."
(cd "$RUST_DIR" && cargo build --release)

build_android_abi() {
  local TARGET="$1"
  local ABI="$2"
  local CC_BIN="$3"
  local AR_BIN="$TOOLCHAIN_BIN/llvm-ar"

  echo "Building $ABI ($TARGET)..."
  mkdir -p "$JNI_LIBS_DIR/$ABI"

  (
    cd "$RUST_DIR"
    env \
      CC="$CC_BIN" \
      AR="$AR_BIN" \
      CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$TOOLCHAIN_BIN/aarch64-linux-android${API_LEVEL}-clang" \
      CARGO_TARGET_ARMV7_LINUX_ANDROIDEABI_LINKER="$TOOLCHAIN_BIN/armv7a-linux-androideabi${API_LEVEL}-clang" \
      CARGO_TARGET_X86_64_LINUX_ANDROID_LINKER="$TOOLCHAIN_BIN/x86_64-linux-android${API_LEVEL}-clang" \
      cargo build --release --target "$TARGET"
  )

  cp "$RUST_DIR/target/$TARGET/release/librust_calculator.so" "$JNI_LIBS_DIR/$ABI/librust_calculator.so"
}

build_android_abi "aarch64-linux-android" "arm64-v8a" "$TOOLCHAIN_BIN/aarch64-linux-android${API_LEVEL}-clang"
build_android_abi "armv7-linux-androideabi" "armeabi-v7a" "$TOOLCHAIN_BIN/armv7a-linux-androideabi${API_LEVEL}-clang"
build_android_abi "x86_64-linux-android" "x86_64" "$TOOLCHAIN_BIN/x86_64-linux-android${API_LEVEL}-clang"

echo "Native libraries built successfully:"
ls -lh "$JNI_LIBS_DIR"/*/*.so
