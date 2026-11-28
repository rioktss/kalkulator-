package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Clean iOS OLED Dark Mode Palette (v1 + AGSL Liquid Glass)
val DarkBackground = Color(0xFF000000)
val DarkSheetBackground = Color(0xFF121214)
val DarkGroupedSurface = Color(0xFF1C1C1E)
val DarkSeparator = Color(0xFF38383A)
val DarkPrimaryGlass = Color(0xFF242428)       // iOS dark numeric circle base
val DarkSecondaryGlass = Color(0xFF1C1C1E)     // iOS scientific / capsule base
val DarkUtilityGlass = Color(0xFF5C5C60)       // iOS top utility circle base
val DarkBorder = Color(0x28FFFFFF)
val DarkSpecularHighlight = Color(0x52FFFFFF)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFF8E8E93)
val DarkAccent = Color(0xFFFF9F0A)             // iOS Calculator Orange
val DarkOperatorAccent = Color(0xFFFF9F0A)
val DarkIosBlue = Color(0xFF0A84FF)
val DarkSwitchGreen = Color(0xFF34C759)
val DarkErrorTint = Color(0xFFFF453A)

// Authentic iOS Light Mode Palette
val LightBackground = Color(0xFFF2F2F7)
val LightSheetBackground = Color(0xFFF2F2F7)
val LightGroupedSurface = Color(0xFFFFFFFF)
val LightSeparator = Color(0xFFC6C6C8)
val LightPrimaryGlass = Color(0xFFFFFFFF)
val LightSecondaryGlass = Color(0xFFE5E5EA)
val LightUtilityGlass = Color(0xFFD1D1D6)
val LightBorder = Color(0x99FFFFFF)
val LightSpecularHighlight = Color(0xEBFFFFFF)
val LightTextPrimary = Color(0xFF000000)
val LightTextSecondary = Color(0xFF6C6C70)
val LightAccent = Color(0xFFFF9F0A)
val LightOperatorAccent = Color(0xFFFF9F0A)
val LightIosBlue = Color(0xFF007AFF)
val LightSwitchGreen = Color(0xFF34C759)
val LightErrorTint = Color(0xFFFF3B30)

@Immutable
data class LiquidGlassPalette(
    val isDark: Boolean,
    val background: Color,
    val sheetBackground: Color,
    val groupedSurface: Color,
    val separator: Color,
    val primaryGlass: Color,
    val secondaryGlass: Color,
    val utilityGlass: Color,
    val border: Color,
    val specularHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val operatorAccent: Color,
    val iosBlue: Color,
    val switchGreen: Color,
    val equalsBackground: Color,
    val equalsContent: Color,
    val error: Color,
    val shadowColor: Color,
)

val DarkLiquidGlassPalette = LiquidGlassPalette(
    isDark = true,
    background = DarkBackground,
    sheetBackground = DarkSheetBackground,
    groupedSurface = DarkGroupedSurface,
    separator = DarkSeparator,
    primaryGlass = DarkPrimaryGlass,
    secondaryGlass = DarkSecondaryGlass,
    utilityGlass = DarkUtilityGlass,
    border = DarkBorder,
    specularHighlight = DarkSpecularHighlight,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    accent = DarkAccent,
    operatorAccent = DarkOperatorAccent,
    iosBlue = DarkIosBlue,
    switchGreen = DarkSwitchGreen,
    equalsBackground = DarkAccent,
    equalsContent = Color(0xFFFFFFFF),
    error = DarkErrorTint,
    shadowColor = Color(0x00000000),
)

val LightLiquidGlassPalette = LiquidGlassPalette(
    isDark = false,
    background = LightBackground,
    sheetBackground = LightSheetBackground,
    groupedSurface = LightGroupedSurface,
    separator = LightSeparator,
    primaryGlass = LightPrimaryGlass,
    secondaryGlass = LightSecondaryGlass,
    utilityGlass = LightUtilityGlass,
    border = LightBorder,
    specularHighlight = LightSpecularHighlight,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    accent = LightAccent,
    operatorAccent = LightOperatorAccent,
    iosBlue = LightIosBlue,
    switchGreen = LightSwitchGreen,
    equalsBackground = LightAccent,
    equalsContent = Color(0xFFFFFFFF),
    error = LightErrorTint,
    shadowColor = Color(0x14000000),
)
