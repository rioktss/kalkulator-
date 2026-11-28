package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.database.HistoryEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<HistoryEntity>,
    onBack: () -> Unit,
    onSelectResult: (HistoryEntity) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidGlassPalette.current
    var showClearDialog by remember { mutableStateOf(false) }
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val sheetBorder = com.example.ui.components.liquidGlassRimBrush(
        topAlpha = if (palette.isDark) 0.72f else 0.94f,
        bottomAlpha = if (palette.isDark) 0.30f else 0.60f,
        flankAlpha = if (palette.isDark) 0.08f else 0.25f,
    )

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear History?") },
            text = { Text("All saved calculation history on this device will be permanently removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear All", color = palette.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 340.dp, max = 640.dp)
            .clip(sheetShape)
            .background(palette.sheetBackground.copy(alpha = if (palette.isDark) 0.76f else 0.88f))
            .border(1.1.dp, sheetBorder, sheetShape)
            .navigationBarsPadding(),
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
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = history.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Box(
                    modifier = Modifier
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
                        .clickable(role = Role.Button, onClick = { showClearDialog = true })
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("history_clear_all_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                        color = palette.error,
                    )
                }
            }

            Text(
                text = stringResource(R.string.nav_history),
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
                    .testTag("history_back_button"),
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

        Spacer(modifier = Modifier.height(6.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.empty_history_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.empty_history_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("history_list"),
                contentPadding = PaddingValues(bottom = 20.dp),
            ) {
                itemsIndexed(history, key = { _, item -> item.id }) { index, item ->
                    val isFirst = index == 0
                    val isLast = index == history.lastIndex
                    val itemShape = RoundedCornerShape(
                        topStart = if (isFirst) 14.dp else 0.dp,
                        topEnd = if (isFirst) 14.dp else 0.dp,
                        bottomStart = if (isLast) 14.dp else 0.dp,
                        bottomEnd = if (isLast) 14.dp else 0.dp,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(palette.groupedSurface.copy(alpha = if (palette.isDark) 0.68f else 0.86f)),
                    ) {
                        HistoryRow(
                            item = item,
                            onSelect = { onSelectResult(item) },
                            onDelete = { onDeleteItem(item.id) },
                        )
                        if (!isLast) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 16.dp),
                                thickness = 0.5.dp,
                                color = palette.separator,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    item: HistoryEntity,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalLiquidGlassPalette.current
    val timeFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("history_item_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = item.angleMode,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                )
                Text(
                    text = timeFormat.format(Date(item.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.expression,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.result,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .defaultMinSize(48.dp, 48.dp)
                .clip(CircleShape)
                .testTag("history_delete_${item.id}"),
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_item),
                tint = palette.textSecondary,
            )
        }
    }
}
