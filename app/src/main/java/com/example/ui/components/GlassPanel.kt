package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassVisualConfig
import com.example.ui.theme.LocalLiquidGlassPalette

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val topSheenAlpha = if (palette.isDark) 0.04f else 0.55f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = topSheenAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(300f, 0f),
                    radius = 1100f,
                )
            ),
        content = content,
    )
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 0.dp,
    useSecondaryTint: Boolean = false,
    tintOverride: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val glassConfig = LocalGlassVisualConfig.current

    val baseTint = tintOverride ?: if (useSecondaryTint) palette.secondaryGlass else palette.groupedSurface
    val glassAlpha = if (palette.isDark) {
        (0.84f * (0.65f + glassConfig.opacityScale * 0.25f)).coerceIn(0.58f, 0.96f)
    } else {
        (0.92f * (0.75f + glassConfig.opacityScale * 0.15f)).coerceIn(0.75f, 0.98f)
    }

    val specularTopAlpha = if (palette.isDark) {
        (0.24f * glassConfig.opacityScale).coerceIn(0.10f, 0.42f)
    } else {
        0.92f
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = specularTopAlpha),
            palette.border.copy(alpha = if (palette.isDark) 0.10f else 0.45f),
            Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.65f),
        )
    )

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.06f * glassConfig.opacityScale else 0.35f),
            Color.Transparent,
        )
    )

    val effectiveElevation = if (palette.isDark) 0.dp else elevation

    Box(
        modifier = modifier
            .then(
                if (effectiveElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = effectiveElevation,
                        shape = shape,
                        ambientColor = palette.shadowColor,
                        spotColor = palette.shadowColor,
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(baseTint.copy(alpha = glassAlpha))
            .background(sheenBrush)
            .border(width = 0.75.dp, brush = borderBrush, shape = shape),
        content = content,
    )
}
