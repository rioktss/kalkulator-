package com.example.data.repository

import com.example.core.AngleMode
import com.example.core.AppSettings
import com.example.core.ConversionOutput
import com.example.core.EvalOutput
import com.example.core.MemoryOutput
import com.example.core.RustBridge
import com.example.core.RustResult
import com.example.core.ThemePreference
import com.example.core.UnitCategoryCatalog
import com.example.data.database.HistoryDao
import com.example.data.database.HistoryEntity
import com.example.data.preferences.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class CalculatorRepository(
    private val historyDao: HistoryDao,
    private val settingsDataStore: SettingsDataStore,
) {
    val historyFlow: Flow<List<HistoryEntity>> = historyDao.getAllHistory()
    val settingsFlow: Flow<AppSettings> = settingsDataStore.settingsFlow

    fun evaluate(
        expression: String,
        angleMode: AngleMode,
        ans: Double,
        precision: Int,
    ): RustResult<EvalOutput> = RustBridge.evaluate(expression, angleMode.wireName, ans, precision)

    fun memoryOp(op: String, operand: Double, precision: Int): RustResult<MemoryOutput> =
        RustBridge.memoryOp(op, operand, precision)

    fun getUnitCatalog(): RustResult<List<UnitCategoryCatalog>> = RustBridge.getUnitCatalog()

    fun convertUnit(
        category: String,
        fromUnit: String,
        toUnit: String,
        value: Double,
        precision: Int,
    ): RustResult<ConversionOutput> =
        RustBridge.convertUnit(category, fromUnit, toUnit, value, precision)

    suspend fun saveHistory(expression: String, result: String, angleMode: AngleMode) {
        historyDao.insertHistory(
            HistoryEntity(
                expression = expression,
                result = result,
                angleMode = angleMode.wireName,
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearHistory() {
        historyDao.clearAll()
    }

    suspend fun setThemePreference(theme: ThemePreference) =
        settingsDataStore.setThemePreference(theme)

    suspend fun setHapticEnabled(enabled: Boolean) =
        settingsDataStore.setHapticEnabled(enabled)

    suspend fun setSoundEnabled(enabled: Boolean) =
        settingsDataStore.setSoundEnabled(enabled)

    suspend fun setDecimalPrecision(precision: Int) =
        settingsDataStore.setDecimalPrecision(precision)

    suspend fun setDefaultAngleMode(mode: AngleMode) =
        settingsDataStore.setDefaultAngleMode(mode)

    suspend fun setGlassOpacity(opacity: Float) =
        settingsDataStore.setGlassOpacity(opacity)

    suspend fun setBlurIntensity(intensity: Float) =
        settingsDataStore.setBlurIntensity(intensity)
}
