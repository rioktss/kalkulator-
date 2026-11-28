package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.AppSettings
import com.example.core.CalculatorState
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.GlassTopBar
import com.example.viewmodel.CalculatorViewModel

@Composable
fun CalculatorScreen(
    calcState: CalculatorState,
    settings: AppSettings,
    viewModel: CalculatorViewModel,
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val isLandscapeOrWide = availableWidth > availableHeight && availableWidth >= 600.dp
        val compactHeight = availableHeight < 660.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isLandscapeOrWide) 1040.dp else 600.dp),
        ) {
            GlassTopBar(
                mode = calcState.mode,
                memoryHasValue = calcState.memoryHasValue,
                hapticEnabled = settings.hapticEnabled,
                soundEnabled = settings.soundEnabled,
                onSelectMode = viewModel::setMode,
                onToggleMode = viewModel::toggleMode,
                onOpenHistory = onOpenHistory,
                onOpenConverter = onOpenConverter,
                onOpenSettings = onOpenSettings,
            )

            Spacer(modifier = Modifier.height(if (compactHeight) 6.dp else 10.dp))

            if (isLandscapeOrWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        CalculatorDisplay(
                            state = calcState,
                            hapticEnabled = settings.hapticEnabled,
                            soundEnabled = settings.soundEnabled,
                            onToggleMode = viewModel::toggleMode,
                            onToggleAngle = viewModel::toggleAngleMode,
                            onSwipeDelete = viewModel::onBackspace,
                            compact = availableHeight < 480.dp,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        CalculatorKeypad(
                            mode = calcState.mode,
                            angleMode = calcState.angleMode,
                            isSecondPage = calcState.isSecondFunctionPage,
                            hapticEnabled = settings.hapticEnabled,
                            soundEnabled = settings.soundEnabled,
                            viewModel = viewModel,
                            compactHeight = true,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    CalculatorDisplay(
                        state = calcState,
                        hapticEnabled = settings.hapticEnabled,
                        soundEnabled = settings.soundEnabled,
                        onToggleMode = viewModel::toggleMode,
                        onToggleAngle = viewModel::toggleAngleMode,
                        onSwipeDelete = viewModel::onBackspace,
                        compact = compactHeight,
                        modifier = Modifier.weight(1f, fill = false),
                    )

                    Spacer(modifier = Modifier.height(if (compactHeight) 6.dp else 12.dp))

                    CalculatorKeypad(
                        mode = calcState.mode,
                        angleMode = calcState.angleMode,
                        isSecondPage = calcState.isSecondFunctionPage,
                        hapticEnabled = settings.hapticEnabled,
                        soundEnabled = settings.soundEnabled,
                        viewModel = viewModel,
                        compactHeight = compactHeight,
                    )
                }
            }
        }
    }
}
