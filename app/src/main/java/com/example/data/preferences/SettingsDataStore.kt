package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AngleMode
import com.example.core.AppSettings
import com.example.core.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calculator_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val HAPTIC = booleanPreferencesKey("haptic_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val PRECISION = intPreferencesKey("decimal_precision")
        val DEFAULT_ANGLE_MODE = stringPreferencesKey("default_angle_mode")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME] ?: ThemePreference.DARK.name
        val theme = runCatching { ThemePreference.valueOf(themeStr) }
            .getOrDefault(ThemePreference.DARK)

        val angleStr = prefs[Keys.DEFAULT_ANGLE_MODE] ?: AngleMode.DEG.name
        val angleMode = runCatching { AngleMode.valueOf(angleStr) }
            .getOrDefault(AngleMode.DEG)

        AppSettings(
            themePreference = theme,
            hapticEnabled = prefs[Keys.HAPTIC] ?: true,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            decimalPrecision = (prefs[Keys.PRECISION] ?: 10).coerceIn(1, 15),
            defaultAngleMode = angleMode,
            glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: 1.0f).coerceIn(0.4f, 1.5f),
            blurIntensity = (prefs[Keys.BLUR_INTENSITY] ?: 0.75f).coerceIn(0.0f, 1.0f),
        )
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.settingsDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTIC] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.settingsDataStore.edit { it[Keys.PRECISION] = precision.coerceIn(1, 15) }
    }

    suspend fun setDefaultAngleMode(mode: AngleMode) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_ANGLE_MODE] = mode.name }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.settingsDataStore.edit { it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.4f, 1.5f) }
    }

    suspend fun setBlurIntensity(intensity: Float) {
        context.settingsDataStore.edit { it[Keys.BLUR_INTENSITY] = intensity.coerceIn(0.0f, 1.0f) }
    }
}
