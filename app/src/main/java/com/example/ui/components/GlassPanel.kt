package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassVisualConfig
import com.example.ui.theme.LocalLiquidGlassPalette

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    showAmbientAurora: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val glassConfig = LocalGlassVisualConfig.current
    val auroraAlpha by animateFloatAsState(
        targetValue = if (showAmbientAurora) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "sheet_aurora_visibility",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_glass_ambient")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ambient_drift",
    )

    val blurRadiusPx = (20f + glassConfig.blurIntensity * 46f).coerceIn(14f, 68f)
    val ambientStrength = (0.55f + glassConfig.blurIntensity * 0.45f).coerceIn(0.40f, 1.0f) * auroraAlpha

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        // Pure #000000 OLED behind the main keypad; soft blurred color aurora reveals only when sheets open
        if (auroraAlpha > 0.01f) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            renderEffect = RenderEffect.createBlurEffect(
                                blurRadiusPx,
                                blurRadiusPx,
                                Shader.TileMode.DECAL,
                            ).asComposeRenderEffect()
                        }
                    },
            ) {
                val w = size.width
                val h = size.height

                val orb1Color = if (palette.isDark) {
                    Color(0xFF1D56A8).copy(alpha = 0.34f * ambientStrength)
                } else {
                    Color(0xFF7EC0FF).copy(alpha = 0.38f * ambientStrength)
                }
                val orb2Color = if (palette.isDark) {
                    Color(0xFF146B82).copy(alpha = 0.28f * ambientStrength)
                } else {
                    Color(0xFF9BE7F5).copy(alpha = 0.32f * ambientStrength)
                }
                val orb3Color = if (palette.isDark) {
                    Color(0xFF8A490A).copy(alpha = 0.24f * ambientStrength)
                } else {
                    Color(0xFFFFD194).copy(alpha = 0.30f * ambientStrength)
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb1Color, Color.Transparent),
                        center = Offset(w * (0.22f + 0.08f * drift), h * 0.28f),
                        radius = w * 0.70f,
                    ),
                    radius = w * 0.70f,
                    center = Offset(w * (0.22f + 0.08f * drift), h * 0.28f),
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb2Color, Color.Transparent),
                        center = Offset(w * (0.80f - 0.08f * drift), h * 0.56f),
                        radius = w * 0.64f,
                    ),
                    radius = w * 0.64f,
                    center = Offset(w * (0.80f - 0.08f * drift), h * 0.56f),
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb3Color, Color.Transparent),
                        center = Offset(w * (0.65f - 0.06f * drift), h * 0.85f),
                        radius = w * 0.60f,
                    ),
                    radius = w * 0.60f,
                    center = Offset(w * (0.65f - 0.06f * drift), h * 0.85f),
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

/**
 * Dual-arc SweepGradient optical specular rim matching iOS 26 curved Liquid Glass highlights:
 * bright white crescent at top-left (~225deg) and bottom-right (~45deg), fading near 0 on flanks.
 */
internal fun liquidGlassRimBrush(
    topAlpha: Float,
    bottomAlpha: Float,
    flankAlpha: Float,
    tintAccent: Color = Color.White,
): Brush = Brush.sweepGradient(
    0.00f to tintAccent.copy(alpha = flankAlpha),
    0.11f to tintAccent.copy(alpha = bottomAlpha),
    0.22f to tintAccent.copy(alpha = flankAlpha * 1.4f),
    0.36f to tintAccent.copy(alpha = flankAlpha),
    0.52f to Color.White.copy(alpha = topAlpha * 0.55f),
    0.63f to Color.White.copy(alpha = topAlpha),
    0.74f to Color.White.copy(alpha = topAlpha * 0.45f),
    0.88f to tintAccent.copy(alpha = flankAlpha),
    1.00f to tintAccent.copy(alpha = flankAlpha),
)

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 0.dp,
    useSecondaryTint: Boolean = false,
    tintOverride: Color? = null,
    cornerRadiusHint: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val glassConfig = LocalGlassVisualConfig.current

    val baseTint = tintOverride ?: if (useSecondaryTint) palette.secondaryGlass else palette.groupedSurface
    val glassAlpha = if (palette.isDark) {
        (0.76f * (0.65f + glassConfig.opacityScale * 0.28f)).coerceIn(0.45f, 0.92f)
    } else {
        (0.82f * (0.70f + glassConfig.opacityScale * 0.22f)).coerceIn(0.58f, 0.96f)
    }

    val topRimAlpha = if (palette.isDark) {
        (0.68f * glassConfig.opacityScale).coerceIn(0.35f, 0.90f)
    } else {
        0.96f
    }
    val bottomRimAlpha = if (palette.isDark) 0.34f else 0.72f
    val flankRimAlpha = if (palette.isDark) 0.07f else 0.28f

    val rimBrush = liquidGlassRimBrush(
        topAlpha = topRimAlpha,
        bottomAlpha = bottomRimAlpha,
        flankAlpha = flankRimAlpha,
    )

    val sheenBrush = Brush.verticalGradient(
        0.0f to Color.White.copy(alpha = if (palette.isDark) 0.12f * glassConfig.opacityScale else 0.44f),
        0.38f to Color.Transparent,
        0.85f to Color.Black.copy(alpha = if (palette.isDark) 0.14f else 0.02f),
        1.0f to Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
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
            .drawWithContent {
                drawContent()
                val strokePx = 1.1.dp.toPx()
                val radiusPx = if (shape == CircleShape) {
                    size.minDimension / 2f
                } else {
                    cornerRadiusHint.toPx()
                }
                drawRoundRect(
                    brush = rimBrush,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = strokePx),
                )
            },
        content = content,
    )
}
