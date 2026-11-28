package com.example.ui.components

import android.view.SoundEffectConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassVisualConfig
import com.example.ui.theme.LocalLiquidGlassPalette

enum class GlassButtonTone {
    NUMERIC,
    UTILITY,
    FUNCTION,
    OPERATOR,
    EQUALS,
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: GlassButtonTone = GlassButtonTone.NUMERIC,
    shape: Shape = CircleShape,
    cornerRadiusHint: Dp = 20.dp,
    testTag: String,
    contentDescription: String,
    hapticEnabled: Boolean = true,
    soundEnabled: Boolean = true,
    isActive: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val glassConfig = LocalGlassVisualConfig.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "ios26_liquid_scale",
    )

    val pressBloom by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = 110),
        label = "ios26_liquid_bloom",
    )

    val opacityFactor = (0.76f + (glassConfig.opacityScale - 1.0f) * 0.24f).coerceIn(0.45f, 0.98f)

    val baseBg = when (tone) {
        GlassButtonTone.NUMERIC -> palette.primaryGlass.copy(
            alpha = if (palette.isDark) (0.78f * opacityFactor / 0.76f).coerceIn(0.46f, 0.92f) else 0.84f
        )
        GlassButtonTone.UTILITY -> palette.utilityGlass.copy(
            alpha = if (palette.isDark) (0.74f * opacityFactor / 0.76f).coerceIn(0.45f, 0.90f) else 0.88f
        )
        GlassButtonTone.FUNCTION -> if (isActive) {
            palette.accent.copy(alpha = if (palette.isDark) 0.36f else 0.28f)
        } else {
            palette.secondaryGlass.copy(
                alpha = if (palette.isDark) (0.74f * opacityFactor / 0.76f).coerceIn(0.45f, 0.90f) else 0.82f
            )
        }
        GlassButtonTone.OPERATOR -> palette.operatorAccent.copy(
            alpha = if (palette.isDark) (0.78f * opacityFactor / 0.76f).coerceIn(0.55f, 0.92f) else 0.86f
        )
        GlassButtonTone.EQUALS -> palette.equalsBackground.copy(
            alpha = if (palette.isDark) (0.86f * opacityFactor / 0.76f).coerceIn(0.62f, 0.96f) else 0.92f
        )
    }

    val pressedBg = when (tone) {
        GlassButtonTone.EQUALS, GlassButtonTone.OPERATOR -> Color(0xFFFFBC57).copy(alpha = 0.94f)
        GlassButtonTone.UTILITY -> if (palette.isDark) Color(0xFF565660).copy(alpha = 0.88f) else Color(0xFFE5E5EA)
        GlassButtonTone.FUNCTION -> if (palette.isDark) Color(0xFF2E3440).copy(alpha = 0.86f) else Color(0xFFD1D1D6)
        GlassButtonTone.NUMERIC -> if (palette.isDark) Color(0xFF2B303A).copy(alpha = 0.86f) else Color(0xFFFFFFFF)
    }

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed) pressedBg else baseBg,
        animationSpec = tween(durationMillis = 80),
        label = "ios26_liquid_bg",
    )

    val contentColor = when (tone) {
        GlassButtonTone.NUMERIC -> palette.textPrimary
        GlassButtonTone.UTILITY -> palette.textPrimary
        GlassButtonTone.FUNCTION -> if (isActive) palette.accent else palette.textPrimary
        GlassButtonTone.OPERATOR -> Color.White
        GlassButtonTone.EQUALS -> palette.equalsContent
    }

    // Razor-sharp curved dual-arc optical specular rim (bright crescent top-left & bottom-right, faint flanks)
    val rimTopAlpha = when {
        isPressed -> 0.98f
        tone == GlassButtonTone.OPERATOR || tone == GlassButtonTone.EQUALS -> 0.78f
        palette.isDark -> (0.82f * glassConfig.opacityScale).coerceIn(0.42f, 0.96f)
        else -> 0.98f
    }
    val rimBottomAlpha = when {
        isPressed -> 0.68f
        tone == GlassButtonTone.OPERATOR || tone == GlassButtonTone.EQUALS -> 0.44f
        palette.isDark -> 0.46f
        else -> 0.62f
    }
    val rimFlankAlpha = when {
        isPressed -> 0.20f
        palette.isDark -> 0.045f
        else -> 0.25f
    }

    val rimBrush = liquidGlassRimBrush(
        topAlpha = rimTopAlpha,
        bottomAlpha = rimBottomAlpha,
        flankAlpha = rimFlankAlpha,
        tintAccent = if (tone == GlassButtonTone.OPERATOR || tone == GlassButtonTone.EQUALS) {
            Color(0xFFFFE0B2)
        } else {
            Color.White
        },
    )

    // Curved top glass droplet crescent sheen + subtle bottom refraction bounce
    val dropletHighlight = Brush.verticalGradient(
        0.00f to Color.White.copy(
            alpha = when {
                tone == GlassButtonTone.OPERATOR || tone == GlassButtonTone.EQUALS -> 0.30f
                palette.isDark -> (0.16f * glassConfig.opacityScale).coerceIn(0.06f, 0.28f)
                else -> 0.56f
            }
        ),
        0.30f to Color.Transparent,
        0.82f to Color.Black.copy(alpha = if (palette.isDark) 0.16f else 0.03f),
        1.00f to Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.22f),
    )

    val bloomGlowColor = when (tone) {
        GlassButtonTone.OPERATOR, GlassButtonTone.EQUALS -> Color(0xFFFFD180)
        else -> Color(0xFFCDE6FF)
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(animatedBg)
            .background(dropletHighlight)
            .drawBehind {
                if (pressBloom > 0.01f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                bloomGlowColor.copy(alpha = 0.38f * pressBloom),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = size.minDimension * 0.72f,
                        ),
                        radius = size.minDimension * 0.72f,
                        center = center,
                    )
                }
            }
            .drawWithContent {
                drawContent()
                val strokePx = (if (isPressed) 1.5.dp else 1.2.dp).toPx()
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
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    color = Color.White.copy(alpha = 0.32f)
                ),
                role = Role.Button,
                onClick = {
                    if (hapticEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    if (soundEnabled) {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                    }
                    onClick()
                },
            )
            .testTag(testTag)
            .semantics {
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}
