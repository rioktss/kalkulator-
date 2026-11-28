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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLiquidGlassPalette

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    showAmbientAurora: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val auroraAlpha by animateFloatAsState(
        targetValue = if (showAmbientAurora) 1f else 0f,
        animationSpec = tween(durationMillis = 280),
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        // Pure #000000 OLED behind main keypad; soft RenderEffect-blurred aurora fades in behind open sheets
        if (auroraAlpha > 0.01f) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            renderEffect = RenderEffect.createBlurEffect(
                                46f,
                                46f,
                                Shader.TileMode.DECAL,
                            ).asComposeRenderEffect()
                        }
                    },
            ) {
                val w = size.width
                val h = size.height

                val orb1Color = if (palette.isDark) {
                    Color(0xFF1A4B8C).copy(alpha = 0.26f * auroraAlpha)
                } else {
                    Color(0xFF7EC0FF).copy(alpha = 0.34f * auroraAlpha)
                }
                val orb2Color = if (palette.isDark) {
                    Color(0xFF125A6E).copy(alpha = 0.22f * auroraAlpha)
                } else {
                    Color(0xFF9BE7F5).copy(alpha = 0.28f * auroraAlpha)
                }
                val orb3Color = if (palette.isDark) {
                    Color(0xFF7A4109).copy(alpha = 0.18f * auroraAlpha)
                } else {
                    Color(0xFFFFD194).copy(alpha = 0.24f * auroraAlpha)
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb1Color, Color.Transparent),
                        center = Offset(w * (0.22f + 0.08f * drift), h * 0.28f),
                        radius = w * 0.68f,
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * (0.22f + 0.08f * drift), h * 0.28f),
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb2Color, Color.Transparent),
                        center = Offset(w * (0.80f - 0.08f * drift), h * 0.56f),
                        radius = w * 0.62f,
                    ),
                    radius = w * 0.62f,
                    center = Offset(w * (0.80f - 0.08f * drift), h * 0.56f),
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb3Color, Color.Transparent),
                        center = Offset(w * (0.65f - 0.06f * drift), h * 0.85f),
                        radius = w * 0.58f,
                    ),
                    radius = w * 0.58f,
                    center = Offset(w * (0.65f - 0.06f * drift), h * 0.85f),
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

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
    val shaderHolder = rememberLiquidGlassShaderHolder()

    val baseTint = tintOverride ?: if (useSecondaryTint) palette.secondaryGlass else palette.groupedSurface
    val panelBaseColor = baseTint.copy(alpha = if (palette.isDark) 0.84f else 0.90f)

    val fallbackBorderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.28f else 0.92f),
            palette.border.copy(alpha = if (palette.isDark) 0.08f else 0.45f),
            Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.65f),
        )
    )
    val fallbackSheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.35f),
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
            .then(
                if (shaderHolder != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Modifier.drawBehind {
                        val radiusPx = if (shape == CircleShape) {
                            size.minDimension / 2f
                        } else {
                            cornerRadiusHint.toPx()
                        }
                        shaderHolder.update(
                            widthPx = size.width,
                            heightPx = size.height,
                            cornerRadiusPx = radiusPx,
                            baseColor = panelBaseColor,
                            pressProgress = 0f,
                            isAccent = false,
                            isDark = palette.isDark,
                        )
                        drawRoundRect(
                            brush = shaderHolder.brush,
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                        )
                    }
                } else {
                    Modifier
                        .background(panelBaseColor)
                        .background(fallbackSheenBrush)
                        .border(width = 0.75.dp, brush = fallbackBorderBrush, shape = shape)
                }
            ),
        content = content,
    )
}
