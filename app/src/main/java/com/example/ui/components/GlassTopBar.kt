package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CalculatorMode
import com.example.ui.theme.LocalLiquidGlassPalette

@Composable
fun GlassTopBar(
    mode: CalculatorMode,
    memoryHasValue: Boolean,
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
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Left: Minimalist v1 History circular glass button + optional Memory indicator pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassPanel(
                shape = CircleShape,
                useSecondaryTint = true,
            ) {
                TopBarIconButton(
                    icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                    contentDesc = stringResource(R.string.cd_history),
                    testTag = "top_history_button",
                    onClick = onOpenHistory,
                )
            }

            AnimatedVisibility(
                visible = memoryHasValue,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.20f))
                        .border(0.75.dp, palette.accent.copy(alpha = 0.45f), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.memory_indicator),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Right: Clean v1 glass capsule for Scientific, Converter, and Settings
        GlassPanel(
            shape = CircleShape,
            useSecondaryTint = true,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopBarIconButton(
                    icon = Icons.Rounded.Functions,
                    contentDesc = stringResource(R.string.cd_toggle_mode),
                    testTag = "top_mode_button",
                    isActive = mode == CalculatorMode.SCIENTIFIC,
                    onClick = onToggleMode,
                )
                TopBarIconButton(
                    icon = Icons.Rounded.Straighten,
                    contentDesc = stringResource(R.string.cd_converter),
                    testTag = "top_converter_button",
                    onClick = onOpenConverter,
                )
                TopBarIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDesc = stringResource(R.string.cd_settings),
                    testTag = "top_settings_button",
                    onClick = onOpenSettings,
                )
            }
        }
    }
}

@Composable
private fun TopBarIconButton(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    isActive: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val tint by animateColorAsState(
        targetValue = if (isActive) palette.accent else palette.textPrimary,
        label = "topbar_icon_tint",
    )
    val bgColor by animateColorAsState(
        targetValue = if (isActive) palette.accent.copy(alpha = 0.18f) else Color.Transparent,
        label = "topbar_icon_bg",
    )

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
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
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 32.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.18f))
                    .border(0.75.dp, palette.accent.copy(alpha = 0.45f), CircleShape)
                    .clickable(role = Role.Button, onClick = onToggleAngle)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("angle_mode_toggle"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = angleLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accent,
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 32.dp)
                    .clip(CircleShape)
                    .background(palette.secondaryGlass)
                    .border(0.75.dp, palette.border, CircleShape)
                    .clickable(role = Role.Button, onClick = onToggleMode)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("mode_pill_toggle"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.mode_scientific),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                )
            }
        }
    }
}
