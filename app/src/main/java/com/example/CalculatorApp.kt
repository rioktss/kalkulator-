package com.example

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CalculatorTheme
import com.example.viewmodel.CalculatorViewModel

enum class SheetOverlay {
    NONE,
    HISTORY,
    CONVERTER,
    SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorApp(
    viewModel: CalculatorViewModel,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val calcState by viewModel.calcState.collectAsStateWithLifecycle()
    val converterState by viewModel.converterState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    var activeSheet by remember { mutableStateOf(SheetOverlay.NONE) }

    if (activeSheet != SheetOverlay.NONE) {
        BackHandler {
            activeSheet = SheetOverlay.NONE
        }
    }

    CalculatorTheme(
        themePreference = settings.themePreference,
        glassOpacity = settings.glassOpacity,
        blurIntensity = settings.blurIntensity,
    ) {
        LiquidGlassBackground(
            showAmbientAurora = activeSheet != SheetOverlay.NONE,
        ) {
            CalculatorScreen(
                calcState = calcState,
                settings = settings,
                viewModel = viewModel,
                onOpenHistory = { activeSheet = SheetOverlay.HISTORY },
                onOpenConverter = { activeSheet = SheetOverlay.CONVERTER },
                onOpenSettings = { activeSheet = SheetOverlay.SETTINGS },
            )

            if (activeSheet != SheetOverlay.NONE) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { activeSheet = SheetOverlay.NONE },
                    sheetState = sheetState,
                    containerColor = Color.Transparent,
                    scrimColor = Color.Black.copy(alpha = 0.45f),
                    dragHandle = null,
                ) {
                    when (activeSheet) {
                        SheetOverlay.HISTORY -> HistoryScreen(
                            history = history,
                            onBack = { activeSheet = SheetOverlay.NONE },
                            onSelectResult = { entry ->
                                viewModel.applyHistoryEntry(entry, useExpression = false)
                                activeSheet = SheetOverlay.NONE
                            },
                            onDeleteItem = viewModel::deleteHistoryItem,
                            onClearAll = viewModel::clearHistory,
                        )
                        SheetOverlay.CONVERTER -> ConverterScreen(
                            state = converterState,
                            settings = settings,
                            onBack = { activeSheet = SheetOverlay.NONE },
                            onSelectCategory = viewModel::selectConverterCategory,
                            onSelectFromUnit = viewModel::selectFromUnit,
                            onSelectToUnit = viewModel::selectToUnit,
                            onSwapUnits = viewModel::swapConverterUnits,
                            onKeyPress = viewModel::onConverterKey,
                        )
                        SheetOverlay.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onBack = { activeSheet = SheetOverlay.NONE },
                            onThemeChange = viewModel::setThemePreference,
                            onHapticChange = viewModel::setHapticEnabled,
                            onSoundChange = viewModel::setSoundEnabled,
                            onPrecisionChange = viewModel::setDecimalPrecision,
                            onDefaultAngleChange = viewModel::setDefaultAngleMode,
                            onGlassOpacityChange = viewModel::setGlassOpacity,
                            onBlurIntensityChange = viewModel::setBlurIntensity,
                        )
                        SheetOverlay.NONE -> Unit
                    }
                }
            }
        }
    }
}
