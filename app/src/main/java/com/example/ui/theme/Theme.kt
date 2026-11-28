package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.core.ThemePreference

@Immutable
data class GlassVisualConfig(
    val opacityScale: Float = 1.0f,
    val blurIntensity: Float = 0.75f,
)

val LocalLiquidGlassPalette = staticCompositionLocalOf { DarkLiquidGlassPalette }
val LocalGlassVisualConfig = staticCompositionLocalOf { GlassVisualConfig() }

private val CalculatorDarkScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = Color.White,
    secondary = DarkIosBlue,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkGroupedSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkPrimaryGlass,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkSeparator,
    error = DarkErrorTint,
)

private val CalculatorLightScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = Color.White,
    secondary = LightIosBlue,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightGroupedSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSecondaryGlass,
    onSurfaceVariant = LightTextSecondary,
    outline = LightSeparator,
    error = LightErrorTint,
)

@Composable
fun CalculatorTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    glassOpacity: Float = 1.0f,
    blurIntensity: Float = 0.75f,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> systemDark
    }

    val colorScheme = if (useDark) CalculatorDarkScheme else CalculatorLightScheme
    val palette = if (useDark) DarkLiquidGlassPalette else LightLiquidGlassPalette
    val glassConfig = GlassVisualConfig(
        opacityScale = glassOpacity.coerceIn(0.4f, 1.5f),
        blurIntensity = blurIntensity.coerceIn(0.0f, 1.0f),
    )

    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window
            if (window != null) {
                val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(
        LocalLiquidGlassPalette provides palette,
        LocalGlassVisualConfig provides glassConfig,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
