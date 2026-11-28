package com.example.core

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

sealed class RustResult<out T> {
    data class Success<T>(val data: T) : RustResult<T>()
    data class Error(val code: String, val message: String) : RustResult<Nothing>()
}

data class EvalOutput(
    val value: Double,
    val formatted: String,
    val scientificNotation: String?,
)

data class MemoryOutput(
    val value: Double,
    val formatted: String,
    val hasValue: Boolean,
)

data class UnitItem(
    val id: String,
    val symbol: String,
    val name: String,
)

data class UnitCategoryCatalog(
    val id: String,
    val label: String,
    val units: List<UnitItem>,
)

data class ConversionOutput(
    val value: Double,
    val formatted: String,
    val scientificNotation: String?,
)

object RustBridge {
    @Volatile
    private var loaded: Boolean = false

    @Volatile
    private var loadError: String? = null

    init {
        ensureLoaded()
    }

    @Synchronized
    fun ensureLoaded(): Boolean {
        if (loaded) return true
        try {
            System.loadLibrary("rust_calculator")
            loaded = true
            loadError = null
            return true
        } catch (primaryErr: UnsatisfiedLinkError) {
            // Fallback for local JVM / Robolectric unit tests running on Linux host
            val startDir = File(System.getProperty("user.dir") ?: ".").absoluteFile
            val candidates = buildList {
                var dir: File? = startDir
                repeat(4) {
                    if (dir != null) {
                        add(File(dir, "rust-engine/target/release/librust_calculator.so"))
                        add(File(dir, "rust-engine/target/debug/librust_calculator.so"))
                        dir = dir.parentFile
                    }
                }
            }
            for (file in candidates) {
                if (file.exists()) {
                    try {
                        @Suppress("UnsafeDynamicallyLoadedCode")
                        System.load(file.absolutePath)
                        loaded = true
                        loadError = null
                        return true
                    } catch (_: UnsatisfiedLinkError) {
                    }
                }
            }
            loadError = primaryErr.message ?: "Native Rust calculation library not found"
            return false
        }
    }

    fun isAvailable(): Boolean = loaded || ensureLoaded()

    fun evaluate(
        expression: String,
        angleMode: String,
        ans: Double = 0.0,
        precision: Int = 10,
    ): RustResult<EvalOutput> {
        if (!ensureLoaded()) {
            return RustResult.Error("NATIVE_UNAVAILABLE", loadError ?: "Rust engine unavailable")
        }
        return try {
            val raw = nativeEvaluate(expression, angleMode, ans, precision)
            val json = JSONObject(raw)
            if (json.optBoolean("ok", false)) {
                val data = json.getJSONObject("data")
                val sci = if (data.isNull("scientificNotation")) null else data.optString("scientificNotation")
                RustResult.Success(
                    EvalOutput(
                        value = data.getDouble("value"),
                        formatted = data.getString("formatted"),
                        scientificNotation = sci,
                    )
                )
            } else {
                RustResult.Error(
                    code = json.optString("errorCode", "CALC_ERROR"),
                    message = json.optString("error", "Calculation error"),
                )
            }
        } catch (t: Throwable) {
            RustResult.Error("BRIDGE_ERROR", t.message ?: "Bridge error")
        }
    }

    fun memoryOp(
        op: String,
        operand: Double = 0.0,
        precision: Int = 10,
    ): RustResult<MemoryOutput> {
        if (!ensureLoaded()) {
            return RustResult.Error("NATIVE_UNAVAILABLE", loadError ?: "Rust engine unavailable")
        }
        return try {
            val raw = nativeMemoryOp(op, operand, precision)
            val json = JSONObject(raw)
            if (json.optBoolean("ok", false)) {
                val data = json.getJSONObject("data")
                RustResult.Success(
                    MemoryOutput(
                        value = data.getDouble("value"),
                        formatted = data.getString("formatted"),
                        hasValue = data.getBoolean("hasValue"),
                    )
                )
            } else {
                RustResult.Error(
                    code = json.optString("errorCode", "MEMORY_ERROR"),
                    message = json.optString("error", "Memory operation failed"),
                )
            }
        } catch (t: Throwable) {
            RustResult.Error("BRIDGE_ERROR", t.message ?: "Bridge error")
        }
    }

    fun convertUnit(
        category: String,
        fromUnit: String,
        toUnit: String,
        value: Double,
        precision: Int = 10,
    ): RustResult<ConversionOutput> {
        if (!ensureLoaded()) {
            return RustResult.Error("NATIVE_UNAVAILABLE", loadError ?: "Rust engine unavailable")
        }
        return try {
            val raw = nativeConvertUnit(category, fromUnit, toUnit, value, precision)
            val json = JSONObject(raw)
            if (json.optBoolean("ok", false)) {
                val data = json.getJSONObject("data")
                val sci = if (data.isNull("scientificNotation")) null else data.optString("scientificNotation")
                RustResult.Success(
                    ConversionOutput(
                        value = data.getDouble("value"),
                        formatted = data.getString("formatted"),
                        scientificNotation = sci,
                    )
                )
            } else {
                RustResult.Error(
                    code = json.optString("errorCode", "CONVERSION_ERROR"),
                    message = json.optString("error", "Conversion failed"),
                )
            }
        } catch (t: Throwable) {
            RustResult.Error("BRIDGE_ERROR", t.message ?: "Bridge error")
        }
    }

    fun getUnitCatalog(): RustResult<List<UnitCategoryCatalog>> {
        if (!ensureLoaded()) {
            return RustResult.Error("NATIVE_UNAVAILABLE", loadError ?: "Rust engine unavailable")
        }
        return try {
            val raw = nativeGetUnitCatalog()
            val json = JSONObject(raw)
            if (json.optBoolean("ok", false)) {
                val arr: JSONArray = json.getJSONArray("data")
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val catObj = arr.getJSONObject(i)
                        val unitsArr = catObj.getJSONArray("units")
                        val units = buildList {
                            for (j in 0 until unitsArr.length()) {
                                val uObj = unitsArr.getJSONObject(j)
                                add(
                                    UnitItem(
                                        id = uObj.getString("id"),
                                        symbol = uObj.getString("symbol"),
                                        name = uObj.getString("name"),
                                    )
                                )
                            }
                        }
                        add(
                            UnitCategoryCatalog(
                                id = catObj.getString("id"),
                                label = catObj.getString("label"),
                                units = units,
                            )
                        )
                    }
                }
                RustResult.Success(list)
            } else {
                RustResult.Error(
                    code = json.optString("errorCode", "CATALOG_ERROR"),
                    message = json.optString("error", "Failed to load unit catalog"),
                )
            }
        } catch (t: Throwable) {
            RustResult.Error("BRIDGE_ERROR", t.message ?: "Bridge error")
        }
    }

    fun formatNumber(value: Double, precision: Int = 10): RustResult<String> {
        if (!ensureLoaded()) {
            return RustResult.Error("NATIVE_UNAVAILABLE", loadError ?: "Rust engine unavailable")
        }
        return try {
            val raw = nativeFormatNumber(value, precision)
            val json = JSONObject(raw)
            if (json.optBoolean("ok", false)) {
                RustResult.Success(json.getString("data"))
            } else {
                RustResult.Error(
                    code = json.optString("errorCode", "FORMAT_ERROR"),
                    message = json.optString("error", "Formatting error"),
                )
            }
        } catch (t: Throwable) {
            RustResult.Error("BRIDGE_ERROR", t.message ?: "Bridge error")
        }
    }

    private external fun nativeEvaluate(
        expression: String,
        angleMode: String,
        ans: Double,
        precision: Int,
    ): String

    private external fun nativeMemoryOp(
        op: String,
        operand: Double,
        precision: Int,
    ): String

    private external fun nativeConvertUnit(
        category: String,
        fromUnit: String,
        toUnit: String,
        value: Double,
        precision: Int,
    ): String

    private external fun nativeGetUnitCatalog(): String

    private external fun nativeFormatNumber(value: Double, precision: Int): String
}
