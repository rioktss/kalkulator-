package com.example.ui.components

import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.CalculatorMode
import com.example.ui.theme.LocalLiquidGlassPalette
import kotlin.math.roundToInt

@Composable
fun GlassTopBar(
    mode: CalculatorMode,
    memoryHasValue: Boolean,
    hapticEnabled: Boolean = true,
    soundEnabled: Boolean = true,
    onSelectMode: (CalculatorMode) -> Unit,
    onToggleMode: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidGlassPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Left circular Liquid Glass orb: History + compact Memory badge
        Box(contentAlignment = Alignment.TopEnd) {
            LiquidGlassOrbButton(
                icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                contentDesc = stringResource(R.string.cd_history),
                testTag = "top_history_button",
                onClick = onOpenHistory,
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = memoryHasValue,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "M",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Center iOS 26 Signature Floating Sliding Liquid Glass Pill Dock with oversized magnifying lens
        LiquidGlassSlidingDock(
            mode = mode,
            hapticEnabled = hapticEnabled,
            soundEnabled = soundEnabled,
            onSelectMode = onSelectMode,
            onToggleMode = onToggleMode,
            onOpenConverter = onOpenConverter,
            modifier = Modifier.weight(1f),
        )

        // Right circular Liquid Glass orb: Settings
        LiquidGlassOrbButton(
            icon = Icons.Rounded.Settings,
            contentDesc = stringResource(R.string.cd_settings),
            testTag = "top_settings_button",
            onClick = onOpenSettings,
        )
    }
}

@Composable
private fun LiquidGlassOrbButton(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    GlassPanel(
        shape = CircleShape,
        useSecondaryTint = true,
        modifier = Modifier.size(52.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick)
                .testTag(testTag)
                .semantics { contentDescription = contentDesc },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = palette.textPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private data class DockTabSpec(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
    val contentDesc: String,
)

@Composable
private fun LiquidGlassSlidingDock(
    mode: CalculatorMode,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onSelectMode: (CalculatorMode) -> Unit,
    onToggleMode: () -> Unit,
    onOpenConverter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidGlassPalette.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current

    val activeIndex = if (mode == CalculatorMode.SCIENTIFIC) 1 else 0
    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var hoveredIndex by remember { mutableIntStateOf(activeIndex) }

    val tabs = listOf(
        DockTabSpec(
            label = "Calc",
            icon = Icons.Rounded.Dialpad,
            testTag = "top_standard_button",
            contentDesc = stringResource(R.string.mode_standard),
        ),
        DockTabSpec(
            label = "Sci",
            icon = Icons.Rounded.Functions,
            testTag = "top_mode_button",
            contentDesc = stringResource(R.string.cd_toggle_mode),
        ),
        DockTabSpec(
            label = "Unit",
            icon = Icons.Rounded.Straighten,
            testTag = "top_converter_button",
            contentDesc = stringResource(R.string.cd_converter),
        ),
    )

    // Oversized magnifying water-drop lens swells above the track when dragged or tapped
    val lensScaleX by animateFloatAsState(
        targetValue = if (isDragging) 1.12f else 1.04f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dock_lens_scale_x",
    )
    val lensScaleY by animateFloatAsState(
        targetValue = if (isDragging) 1.24f else 1.10f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dock_lens_scale_y",
    )

    Box(
        modifier = modifier.height(54.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Base smoked Liquid Glass capsule track (clipped cleanly inside CircleShape)
        GlassPanel(
            shape = CircleShape,
            useSecondaryTint = true,
            modifier = Modifier.fillMaxSize(),
        ) {}

        // Unclipped overlay container so the oversized magnifying droplet lens spills proudly over the track
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 3.dp),
        ) {
            val slotWidth = maxWidth / 3f
            val slotWidthPx = with(density) { slotWidth.toPx() }
            val maxLensPx = (slotWidthPx * 2f).coerceAtLeast(1f)

            val targetOffsetDp = slotWidth * activeIndex
            val animatedOffsetDp by animateDpAsState(
                targetValue = targetOffsetDp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "dock_lens_glide",
            )

            val lensRimBrush = liquidGlassRimBrush(
                topAlpha = if (isDragging) 0.98f else 0.88f,
                bottomAlpha = if (isDragging) 0.72f else 0.56f,
                flankAlpha = if (isDragging) 0.24f else 0.14f,
                tintAccent = Color(0xFFAAD8FF),
            )

            val lensFillBrush = Brush.verticalGradient(
                colors = if (palette.isDark) {
                    listOf(
                        Color(0xFFE6F3FF).copy(alpha = if (isDragging) 0.36f else 0.24f),
                        Color(0xFF7BC4FF).copy(alpha = if (isDragging) 0.20f else 0.12f),
                        Color.White.copy(alpha = if (isDragging) 0.26f else 0.16f),
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.96f),
                        Color(0xFFE2F0FF).copy(alpha = 0.88f),
                    )
                }
            )

            // Oversized magnifying water-drop refraction lens with icy halo & dual-arc rim
            Box(
                modifier = Modifier
                    .offset {
                        val px = if (isDragging) {
                            dragOffsetPx.roundToInt()
                        } else {
                            with(density) { animatedOffsetDp.roundToPx() }
                        }
                        IntOffset(x = px, y = 0)
                    }
                    .width(slotWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = lensScaleX
                        scaleY = lensScaleY
                    }
                    .drawBehind {
                        // Chromatic icy-cyan refraction halo around the magnifying lens
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF8CD0FF).copy(alpha = if (isDragging) 0.30f else 0.16f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = size.maxDimension * 0.75f,
                            ),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                        )
                    }
                    .clip(CircleShape)
                    .background(lensFillBrush)
                    .drawWithContent {
                        drawContent()
                        val r = size.height / 2f
                        drawRoundRect(
                            brush = lensRimBrush,
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = (if (isDragging) 1.5.dp else 1.25.dp).toPx()),
                        )
                    },
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(activeIndex, slotWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                val initialIdx = (startOffset.x / slotWidthPx).toInt().coerceIn(0, 2)
                                hoveredIndex = initialIdx
                                dragOffsetPx = (startOffset.x - slotWidthPx * 0.5f).coerceIn(0f, maxLensPx)
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, maxLensPx)
                                val newIdx = ((dragOffsetPx + slotWidthPx * 0.5f) / slotWidthPx)
                                    .toInt()
                                    .coerceIn(0, 2)
                                if (newIdx != hoveredIndex) {
                                    hoveredIndex = newIdx
                                    if (hapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            },
                            onDragEnd = {
                                val chosen = hoveredIndex
                                isDragging = false
                                if (soundEnabled) {
                                    view.playSoundEffect(SoundEffectConstants.CLICK)
                                }
                                when (chosen) {
                                    0 -> onSelectMode(CalculatorMode.STANDARD)
                                    1 -> onSelectMode(CalculatorMode.SCIENTIFIC)
                                    2 -> onOpenConverter()
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                            },
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = if (isDragging) hoveredIndex == index else activeIndex == index
                    val contentColor by animateColorAsState(
                        targetValue = when {
                            isSelected && palette.isDark -> Color(0xFF7FD0FF)
                            isSelected && !palette.isDark -> palette.iosBlue
                            else -> palette.textPrimary.copy(alpha = 0.88f)
                        },
                        label = "dock_tab_color_$index",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 46.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Tab,
                                onClick = {
                                    if (hapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    if (soundEnabled) {
                                        view.playSoundEffect(SoundEffectConstants.CLICK)
                                    }
                                    when (index) {
                                        0 -> onSelectMode(CalculatorMode.STANDARD)
                                        1 -> onToggleMode()
                                        2 -> onOpenConverter()
                                    }
                                },
                            )
                            .testTag(tab.testTag)
                            .semantics { contentDescription = tab.contentDesc },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.contentDesc,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModePillBadge(
    mode: CalculatorMode,
    angleLabel: String,
    onToggleMode: () -> Unit,
    onToggleAngle: () -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (mode == CalculatorMode.SCIENTIFIC) {
            GlassPanel(
                shape = CircleShape,
                tintOverride = palette.accent.copy(alpha = 0.24f),
                modifier = Modifier
                    .defaultMinSize(minHeight = 32.dp)
                    .clickable(role = Role.Button, onClick = onToggleAngle)
                    .testTag("angle_mode_toggle"),
            ) {
                Text(
                    text = angleLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            GlassPanel(
                shape = CircleShape,
                useSecondaryTint = true,
                modifier = Modifier
                    .defaultMinSize(minHeight = 32.dp)
                    .clickable(role = Role.Button, onClick = onToggleMode)
                    .testTag("mode_pill_toggle"),
            ) {
                Text(
                    text = stringResource(R.string.mode_scientific),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }
    }
}
