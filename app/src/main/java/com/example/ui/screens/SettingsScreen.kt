package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LensBlur
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AngleMode
import com.example.core.AppSettings
import com.example.core.ThemePreference
import com.example.ui.theme.LocalLiquidGlassPalette
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onPrecisionChange: (Int) -> Unit,
    onDefaultAngleChange: (AngleMode) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onBlurIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidGlassPalette.current
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val sheetBorder = com.example.ui.components.liquidGlassRimBrush(
        topAlpha = if (palette.isDark) 0.72f else 0.94f,
        bottomAlpha = if (palette.isDark) 0.30f else 0.60f,
        flankAlpha = if (palette.isDark) 0.08f else 0.25f,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 700.dp)
            .clip(sheetShape)
            .background(palette.sheetBackground.copy(alpha = if (palette.isDark) 0.76f else 0.88f))
            .border(1.1.dp, sheetBorder, sheetShape)
            .navigationBarsPadding(),
    ) {
        // iOS Grabber Handle
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 10.dp, bottom = 4.dp)
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(palette.textSecondary.copy(alpha = 0.45f)),
        )

        // Authentic iOS Sheet Navigation Header (Centered title + right "Done" action)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Text(
                text = stringResource(R.string.nav_settings),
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
                    .testTag("settings_back_button"),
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            IosSectionHeader("APPEARANCE")

            IosGroupedSection {
                // Theme Segmented Picker Row
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IosIconBadge(
                            icon = Icons.Rounded.DarkMode,
                            backgroundColor = Color(0xFF5E5CE6),
                        )
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = palette.textPrimary,
                        )
                    }

                    IosSegmentedControl(
                        options = ThemePreference.entries,
                        selectedOption = settings.themePreference,
                        labelSelector = { it.label },
                        tagSelector = { "theme_${it.name.lowercase()}" },
                        onOptionSelected = onThemeChange,
                    )
                }

                IosIndentedDivider()

                IosSliderRow(
                    icon = Icons.Rounded.BlurOn,
                    badgeColor = Color(0xFF0A84FF),
                    title = "Glass Opacity",
                    valueText = "${(settings.glassOpacity * 100).roundToInt()}%",
                    value = settings.glassOpacity,
                    valueRange = 0.4f..1.5f,
                    onValueChange = onGlassOpacityChange,
                    testTag = "slider_glass_opacity",
                )

                IosIndentedDivider()

                IosSliderRow(
                    icon = Icons.Rounded.LensBlur,
                    badgeColor = Color(0xFF32ADE6),
                    title = "Surface Sheen",
                    valueText = "${(settings.blurIntensity * 100).roundToInt()}%",
                    value = settings.blurIntensity,
                    valueRange = 0.0f..1.0f,
                    onValueChange = onBlurIntensityChange,
                    testTag = "slider_blur_intensity",
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            IosSectionHeader("CALCULATION")

            IosGroupedSection {
                IosSliderRow(
                    icon = Icons.Rounded.Tune,
                    badgeColor = Color(0xFFFF9F0A),
                    title = "Decimal Precision",
                    valueText = "${settings.decimalPrecision} digits",
                    value = settings.decimalPrecision.toFloat(),
                    valueRange = 2f..15f,
                    steps = 12,
                    onValueChange = { onPrecisionChange(it.roundToInt()) },
                    testTag = "slider_precision",
                )

                IosIndentedDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IosIconBadge(
                            icon = Icons.Rounded.Architecture,
                            backgroundColor = Color(0xFFFF375F),
                        )
                        Text(
                            text = "Angle Unit",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = palette.textPrimary,
                        )
                    }

                    IosSegmentedControl(
                        options = AngleMode.entries,
                        selectedOption = settings.defaultAngleMode,
                        labelSelector = { it.label },
                        tagSelector = { "default_angle_${it.name.lowercase()}" },
                        onOptionSelected = onDefaultAngleChange,
                        modifier = Modifier.width(142.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            IosSectionHeader("SOUND & HAPTICS")

            IosGroupedSection {
                IosSwitchRow(
                    icon = Icons.Rounded.Vibration,
                    badgeColor = Color(0xFFAF52DE),
                    title = "Haptic Feedback",
                    checked = settings.hapticEnabled,
                    onCheckedChange = onHapticChange,
                    testTag = "switch_haptic",
                )

                IosIndentedDivider()

                IosSwitchRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    badgeColor = Color(0xFF34C759),
                    title = "Keypad Clicks",
                    checked = settings.soundEnabled,
                    onCheckedChange = onSoundChange,
                    testTag = "switch_sound",
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Offline Rust Native Engine (IEEE 754 f64) • Factorials up to 170! • Swipe display left or right to delete.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = palette.textSecondary,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
        }
    }
}

@Composable
private fun IosSectionHeader(title: String) {
    val palette = LocalLiquidGlassPalette.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.5.sp,
        ),
        color = palette.textSecondary,
        modifier = Modifier.padding(start = 14.dp, bottom = 6.dp),
    )
}

@Composable
private fun IosGroupedSection(
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val cardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.groupedSurface.copy(alpha = if (palette.isDark) 0.68f else 0.86f))
            .border(0.75.dp, Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.75f), cardShape),
        content = content,
    )
}

@Composable
private fun IosIndentedDivider() {
    val palette = LocalLiquidGlassPalette.current
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp),
        thickness = 0.5.dp,
        color = palette.separator,
    )
}

@Composable
private fun IosIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun <T> IosSegmentedControl(
    options: List<T>,
    selectedOption: T,
    labelSelector: (T) -> String,
    tagSelector: (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidGlassPalette.current
    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)
    val trackColor = if (palette.isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    val thumbColor = if (palette.isDark) Color(0xFF636366) else Color.White

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(trackColor)
            .padding(2.dp),
    ) {
        val segmentWidth = maxWidth / options.size.coerceAtLeast(1)
        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "ios_segment_thumb",
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .then(
                    if (!palette.isDark) {
                        Modifier.shadow(2.dp, RoundedCornerShape(7.dp))
                    } else {
                        Modifier
                    }
                )
                .clip(RoundedCornerShape(7.dp))
                .background(thumbColor),
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(7.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onOptionSelected(option) },
                        )
                        .testTag(tagSelector(option)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = labelSelector(option),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun IosSliderRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val palette = LocalLiquidGlassPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IosIconBadge(icon = icon, backgroundColor = badgeColor)
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = palette.textPrimary,
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                color = palette.textSecondary,
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = palette.iosBlue,
                inactiveTrackColor = if (palette.isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6),
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .testTag(testTag),
        )
    }
}

@Composable
private fun IosSwitchRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val palette = LocalLiquidGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            IosIconBadge(icon = icon, backgroundColor = badgeColor)
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                color = palette.textPrimary,
            )
        }

        IosSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            testTag = testTag,
        )
    }
}

@Composable
private fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val palette = LocalLiquidGlassPalette.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) {
            palette.switchGreen
        } else if (palette.isDark) {
            Color(0xFF39393D)
        } else {
            Color(0xFFE9E9EA)
        },
        label = "ios_switch_track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "ios_switch_thumb",
    )

    Box(
        modifier = Modifier
            .width(51.dp)
            .height(31.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .testTag(testTag),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}
