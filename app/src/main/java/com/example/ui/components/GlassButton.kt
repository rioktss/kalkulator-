package com.example.ui.components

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
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "ios_glass_scale",
    )

    val opacityFactor = (0.78f + (glassConfig.opacityScale - 1.0f) * 0.25f).coerceIn(0.55f, 1.0f)

    val baseBg = when (tone) {
        GlassButtonTone.NUMERIC -> palette.primaryGlass.copy(
            alpha = if (palette.isDark) (0.86f * opacityFactor).coerceIn(0.45f, 0.96f) else 0.96f
        )
        GlassButtonTone.UTILITY -> palette.utilityGlass.copy(
            alpha = if (palette.isDark) (0.78f * opacityFactor).coerceIn(0.42f, 0.92f) else 0.95f
        )
        GlassButtonTone.FUNCTION -> if (isActive) {
            palette.accent.copy(alpha = if (palette.isDark) 0.28f else 0.22f)
        } else {
            palette.secondaryGlass.copy(
                alpha = if (palette.isDark) (0.88f * opacityFactor).coerceIn(0.45f, 0.95f) else 0.92f
            )
        }
        GlassButtonTone.OPERATOR -> palette.operatorAccent.copy(
            alpha = (0.94f * (0.82f + glassConfig.opacityScale * 0.14f)).coerceIn(0.70f, 1.0f)
        )
        GlassButtonTone.EQUALS -> palette.equalsBackground
    }

    val pressedBg = when (tone) {
        GlassButtonTone.EQUALS, GlassButtonTone.OPERATOR -> Color(0xFFFFC15E)
        GlassButtonTone.UTILITY -> if (palette.isDark) Color(0xFF8E8E93) else Color(0xFFE5E5EA)
        GlassButtonTone.FUNCTION -> if (palette.isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)
        GlassButtonTone.NUMERIC -> if (palette.isDark) Color(0xFF48484A) else Color(0xFFE5E5EA)
    }

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed) pressedBg else baseBg,
        animationSpec = tween(durationMillis = 90),
        label = "ios_glass_bg",
    )

    val contentColor = when (tone) {
        GlassButtonTone.NUMERIC -> palette.textPrimary
        GlassButtonTone.UTILITY -> palette.textPrimary
        GlassButtonTone.FUNCTION -> if (isActive) palette.accent else palette.textPrimary
        GlassButtonTone.OPERATOR -> Color.White
        GlassButtonTone.EQUALS -> palette.equalsContent
    }

    // Optical Liquid Glass specular rim refraction (directional white top-left -> subtle -> soft bottom-right)
    val rimAlphaTop = when {
        isPressed -> 0.55f
        tone == GlassButtonTone.OPERATOR || tone == GlassButtonTone.EQUALS -> 0.42f
        palette.isDark -> (0.28f * glassConfig.opacityScale).coerceIn(0.12f, 0.48f)
        else -> 0.85f
    }
    val rimAlphaBottom = if (palette.isDark) 0.12f else 0.35f

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = rimAlphaTop),
            Color.White.copy(alpha = if (palette.isDark) 0.04f else 0.25f),
            Color.White.copy(alpha = rimAlphaBottom),
        )
    )

    // Subtle internal curved glass lens sheen
    val lensSheen = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(
                alpha = when {
                    tone == GlassButtonTone.OPERATOR || tone == GlassButtonTone.EQUALS -> 0.18f
                    palette.isDark -> 0.10f * glassConfig.opacityScale
                    else -> 0.40f
                }.coerceIn(0.03f, 0.45f)
            ),
            Color.Transparent,
            Color.Black.copy(alpha = if (palette.isDark) 0.10f else 0.03f),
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
            .background(animatedBg)
            .background(lensSheen)
            .border(width = 0.75.dp, brush = borderBrush, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    color = Color.White.copy(alpha = 0.25f)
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
