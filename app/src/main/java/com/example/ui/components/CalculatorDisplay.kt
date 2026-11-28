package com.example.ui.components

import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CalculatorState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.abs

@Composable
fun CalculatorDisplay(
    state: CalculatorState,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onToggleMode: () -> Unit,
    onToggleAngle: () -> Unit,
    onSwipeDelete: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val palette = LocalLiquidGlassPalette.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 40.dp.toPx() }
    val exprScrollState = rememberScrollState()

    var accumulatedDrag by remember { mutableFloatStateOf(0f) }
    var triggeredInGesture by remember { mutableStateOf(false) }

    LaunchedEffect(state.expression) {
        exprScrollState.animateScrollTo(exprScrollState.maxValue)
    }

    val primaryFontSize = when {
        compact && state.expression.length > 14 -> 34.sp
        compact -> 44.sp
        state.expression.length > 18 -> 34.sp
        state.expression.length > 12 -> 46.sp
        state.expression.length > 8 -> 56.sp
        else -> 68.sp
    }

    val triggerSwipeDelete = {
        if (state.expression.isNotEmpty()) {
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (soundEnabled) {
                view.playSoundEffect(SoundEffectConstants.CLICK)
            }
            onSwipeDelete()
        }
    }

    // Pure open iOS display area (no boxy background card) with horizontal swipe-to-delete
    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(state.expression, exprScrollState.maxValue) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        accumulatedDrag = 0f
                        triggeredInGesture = false
                    },
                    onDragEnd = {
                        accumulatedDrag = 0f
                        triggeredInGesture = false
                    },
                    onDragCancel = {
                        accumulatedDrag = 0f
                        triggeredInGesture = false
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (!triggeredInGesture) {
                            accumulatedDrag += dragAmount
                            if (abs(accumulatedDrag) >= swipeThresholdPx) {
                                triggeredInGesture = true
                                triggerSwipeDelete()
                            }
                        }
                    },
                )
            }
            .testTag("display_swipe_area"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 12.dp),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ModePillBadge(
                    mode = state.mode,
                    angleLabel = state.angleMode.label,
                    onToggleMode = onToggleMode,
                    onToggleAngle = onToggleAngle,
                )

                if (state.memoryHasValue) {
                    Text(
                        text = "M = ${state.memoryFormatted}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 6.dp else 16.dp))

            // Faint secondary previous expression line (iOS Calculator style)
            AnimatedVisibility(
                visible = state.previousExpression.isNotEmpty(),
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut(),
            ) {
                Text(
                    text = "${state.previousExpression} = ${state.previousResult}",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = if (compact) 15.sp else 18.sp,
                    ),
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("previous_calculation_text"),
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Large iOS numeral display with horizontal scroll when overflowing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (exprScrollState.maxValue > 0) {
                            Modifier.horizontalScroll(exprScrollState)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = state.expression.ifEmpty { "0" },
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = primaryFontSize,
                        lineHeight = primaryFontSize * 1.06f,
                        fontWeight = FontWeight.Light,
                    ),
                    color = if (state.expression.isEmpty()) {
                        palette.textPrimary.copy(alpha = 0.85f)
                    } else {
                        palette.textPrimary
                    },
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.End,
                    modifier = Modifier.testTag("display_expression"),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Real-time Rust preview / error / scientific hint
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 22.dp else 28.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedContent(
                    targetState = Triple(state.errorMessage, state.liveResult, state.scientificHint),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "display_subline",
                ) { (err, live, sci) ->
                    when {
                        err != null -> {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("display_error"),
                            )
                        }
                        live.isNotEmpty() -> {
                            Text(
                                text = "= $live",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = if (compact) 20.sp else 24.sp,
                                ),
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("display_live_result"),
                            )
                        }
                        sci != null && state.hasEvaluated -> {
                            Text(
                                text = sci,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                            )
                        }
                        else -> {
                            Spacer(modifier = Modifier.height(1.dp))
                        }
                    }
                }
            }
        }
    }
}
