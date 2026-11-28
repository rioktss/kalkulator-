package com.example.ui.components

import android.os.Build
import android.view.SoundEffectConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
    val shaderHolder = rememberLiquidGlassShaderHolder()
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "glass_button_scale",
    )

    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = 95),
        label = "glass_button_press",
    )

    val isAccentTone = tone == GlassButtonTone.OPERATOR || tone == GlassButtonTone.EQUALS

    val baseBg = when (tone) {
        GlassButtonTone.NUMERIC -> palette.primaryGlass.copy(alpha = if (palette.isDark) 0.86f else 0.95f)
        GlassButtonTone.UTILITY -> palette.utilityGlass.copy(alpha = if (palette.isDark) 0.82f else 0.94f)
        GlassButtonTone.FUNCTION -> if (isActive) {
            palette.accent.copy(alpha = if (palette.isDark) 0.30f else 0.24f)
        } else {
            palette.secondaryGlass.copy(alpha = if (palette.isDark) 0.86f else 0.92f)
        }
        GlassButtonTone.OPERATOR -> palette.operatorAccent.copy(alpha = 0.92f)
        GlassButtonTone.EQUALS -> palette.equalsBackground.copy(alpha = 0.95f)
    }

    val pressedBg = when (tone) {
        GlassButtonTone.EQUALS, GlassButtonTone.OPERATOR -> Color(0xFFFFBC57)
        GlassButtonTone.UTILITY -> if (palette.isDark) Color(0xFF7C7C82) else Color(0xFFE5E5EA)
        GlassButtonTone.FUNCTION -> if (palette.isDark) Color(0xFF343438) else Color(0xFFD1D1D6)
        GlassButtonTone.NUMERIC -> if (palette.isDark) Color(0xFF3A3A3F) else Color(0xFFE5E5EA)
    }

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed) pressedBg else baseBg,
        animationSpec = tween(durationMillis = 85),
        label = "glass_button_bg",
    )

    val contentColor = when (tone) {
        GlassButtonTone.NUMERIC -> palette.textPrimary
        GlassButtonTone.UTILITY -> palette.textPrimary
        GlassButtonTone.FUNCTION -> if (isActive) palette.accent else palette.textPrimary
        GlassButtonTone.OPERATOR -> Color.White
        GlassButtonTone.EQUALS -> palette.equalsContent
    }

    val fallbackBorderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) (if (isAccentTone) 0.42f else 0.28f) else 0.85f),
            Color.White.copy(alpha = if (palette.isDark) 0.05f else 0.25f),
            Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.40f),
        )
    )
    val fallbackSheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isAccentTone) 0.16f else if (palette.isDark) 0.09f else 0.38f),
            Color.Transparent,
            Color.Black.copy(alpha = if (palette.isDark) 0.08f else 0.02f),
        )
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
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
                            baseColor = animatedBg,
                            pressProgress = pressProgress,
                            isAccent = isAccentTone,
                            isDark = palette.isDark,
                        )
                        drawRoundRect(
                            brush = shaderHolder.brush,
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                        )
                    }
                } else {
                    Modifier
                        .background(animatedBg)
                        .background(fallbackSheenBrush)
                        .border(width = 0.75.dp, brush = fallbackBorderBrush, shape = shape)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.22f)),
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
