package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppSettings
import com.example.core.ConverterState
import com.example.core.UnitItem
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassButtonTone
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun ConverterScreen(
    state: ConverterState,
    settings: AppSettings,
    onBack: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectFromUnit: (String) -> Unit,
    onSelectToUnit: (String) -> Unit,
    onSwapUnits: () -> Unit,
    onKeyPress: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidGlassPalette.current
    val activeCategory = state.catalog.firstOrNull { it.id == state.selectedCategoryId }
    val units = activeCategory?.units.orEmpty()
    val fromUnit = units.firstOrNull { it.id == state.fromUnitId }
    val toUnit = units.firstOrNull { it.id == state.toUnitId }
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val sheetBorder = com.example.ui.components.liquidGlassRimBrush(
        topAlpha = if (palette.isDark) 0.72f else 0.94f,
        bottomAlpha = if (palette.isDark) 0.30f else 0.60f,
        flankAlpha = if (palette.isDark) 0.08f else 0.25f,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 720.dp)
            .clip(sheetShape)
            .background(palette.sheetBackground.copy(alpha = if (palette.isDark) 0.76f else 0.88f))
            .border(1.1.dp, sheetBorder, sheetShape)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 10.dp, bottom = 4.dp)
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(palette.textSecondary.copy(alpha = 0.45f)),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
        ) {
            Text(
                text = stringResource(R.string.nav_converter),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textPrimary,
                modifier = Modifier.align(Alignment.Center),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                    .clip(CircleShape)
                    .background(palette.groupedSurface.copy(alpha = if (palette.isDark) 0.72f else 0.88f))
                    .border(
                        1.dp,
                        com.example.ui.components.liquidGlassRimBrush(
                            topAlpha = if (palette.isDark) 0.68f else 0.92f,
                            bottomAlpha = if (palette.isDark) 0.34f else 0.62f,
                            flankAlpha = if (palette.isDark) 0.08f else 0.25f,
                        ),
                        CircleShape,
                    )
                    .clickable(role = Role.Button, onClick = onBack)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .testTag("converter_back_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.iosBlue,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.catalog, key = { it.id }) { cat ->
                val selected = cat.id == state.selectedCategoryId
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) palette.accent.copy(alpha = 0.22f) else palette.groupedSurface
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (selected) palette.accent else palette.separator,
                            shape = CircleShape,
                        )
                        .clickable { onSelectCategory(cat.id) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("converter_cat_${cat.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = cat.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) palette.accent else palette.textSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UnitValueCard(
                    label = "From",
                    valueText = state.inputText,
                    unit = fromUnit,
                    units = units,
                    onSelectUnit = onSelectFromUnit,
                    valueTestTag = "converter_input_value",
                    dropdownTestTag = "converter_from_dropdown",
                )

                UnitValueCard(
                    label = "To",
                    valueText = state.outputText,
                    unit = toUnit,
                    units = units,
                    onSelectUnit = onSelectToUnit,
                    isOutput = true,
                    scientificHint = state.scientificHint,
                    valueTestTag = "converter_output_value",
                    dropdownTestTag = "converter_to_dropdown",
                )
            }

            GlassButton(
                onClick = onSwapUnits,
                tone = GlassButtonTone.OPERATOR,
                shape = CircleShape,
                testTag = "converter_swap_button",
                contentDescription = stringResource(R.string.cd_swap_units),
                hapticEnabled = settings.hapticEnabled,
                soundEnabled = settings.soundEnabled,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
                    .size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = stringResource(R.string.cd_swap_units),
                )
            }
        }

        if (state.errorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.error,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val padRows = listOf(
            listOf("7", "8", "9", "AC"),
            listOf("4", "5", "6", "DEL"),
            listOf("1", "2", "3", "+/-"),
            listOf("0", "."),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 14.dp),
        ) {
            padRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { key ->
                        val isUtil = key in listOf("AC", "DEL", "+/-")
                        val weight = if (key == "0") 2f else 1f
                        GlassButton(
                            onClick = { onKeyPress(key) },
                            tone = if (isUtil) GlassButtonTone.UTILITY else GlassButtonTone.NUMERIC,
                            shape = CircleShape,
                            testTag = "conv_key_${key.lowercase()}",
                            contentDescription = key,
                            hapticEnabled = settings.hapticEnabled,
                            soundEnabled = settings.soundEnabled,
                            modifier = Modifier
                                .weight(weight)
                                .fillMaxHeight(),
                        ) {
                            if (key == "DEL") {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = stringResource(R.string.cd_backspace),
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = if (isUtil) 15.sp else 20.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitValueCard(
    label: String,
    valueText: String,
    unit: UnitItem?,
    units: List<UnitItem>,
    onSelectUnit: (String) -> Unit,
    isOutput: Boolean = false,
    scientificHint: String? = null,
    valueTestTag: String,
    dropdownTestTag: String,
) {
    val palette = LocalLiquidGlassPalette.current
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.groupedSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
            )

            Box {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(CircleShape)
                        .background(palette.secondaryGlass)
                        .border(0.75.dp, palette.separator, CircleShape)
                        .clickable { expanded = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag(dropdownTestTag),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = unit?.let { "${it.name} (${it.symbol})" } ?: "Select",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp),
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    units.forEach { candidate ->
                        DropdownMenuItem(
                            text = { Text("${candidate.name} (${candidate.symbol})") },
                            onClick = {
                                onSelectUnit(candidate.id)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp,
                ),
                color = if (isOutput) palette.accent else palette.textPrimary,
                maxLines = 1,
                modifier = Modifier.testTag(valueTestTag),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = unit?.symbol ?: "",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = palette.textSecondary,
            )
        }

        if (isOutput && scientificHint != null) {
            Text(
                text = scientificHint,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
        }
    }
}
