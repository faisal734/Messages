package com.anindra.messages.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Quickreply
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.BubbleMetaDisplay
import com.anindra.messages.data.ChatWallpaperStyle
import com.anindra.messages.data.MuteDuration
import com.anindra.messages.data.SimCard
import com.anindra.messages.ui.theme.waOnOutgoingBubble
import com.anindra.messages.ui.theme.waOutgoingBubble

@Composable
internal fun BubbleMetaDisplay.labelRes(): Int = when (this) {
    BubbleMetaDisplay.TIME_ONLY -> R.string.bubble_meta_time_only
    BubbleMetaDisplay.TIME_AND_STATUS -> R.string.bubble_meta_time_status
    BubbleMetaDisplay.DATE_TIME_AND_STATUS -> R.string.bubble_meta_date_time_status
}

@Composable
internal fun ChatWallpaperStyle.labelRes(): Int = when (this) {
    ChatWallpaperStyle.PATTERN -> R.string.wallpaper_style_pattern
    ChatWallpaperStyle.SOLID_TINT -> R.string.wallpaper_style_solid
    ChatWallpaperStyle.PLAIN -> R.string.wallpaper_style_plain
}

@Composable
internal fun BubbleMetaPickerDialog(
    current: BubbleMetaDisplay,
    onPick: (BubbleMetaDisplay) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_bubble_meta_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BubbleMetaDisplay.entries.forEach { option ->
                    val selected = option == current
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) cs.primaryContainer.copy(alpha = 0.35f) else cs.surfaceContainerLow)
                            .clickable { onPick(option) }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        RadioButton(selected = selected, onClick = { onPick(option) })
                        Spacer(Modifier.width(6.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(option.labelRes()),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = cs.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            val sample = when (option) {
                                BubbleMetaDisplay.TIME_ONLY -> "14:25"
                                BubbleMetaDisplay.TIME_AND_STATUS -> "14:25 · ${stringResource(R.string.status_delivered)}"
                                BubbleMetaDisplay.DATE_TIME_AND_STATUS -> "12/05 14:25 · ${stringResource(R.string.status_delivered)}"
                            }
                            Surface(
                                color = cs.waOutgoingBubble,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.waOnOutgoingBubble.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_ok)) }
        }
    )
}

@Composable
internal fun ChatWallpaperPickerDialog(
    current: ChatWallpaperStyle,
    onPick: (ChatWallpaperStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_wallpaper_style_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChatWallpaperStyle.entries.forEach { option ->
                    val selected = option == current
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) cs.primary else cs.outlineVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onPick(option) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        RadioButton(selected = selected, onClick = { onPick(option) })
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(0.5.dp, cs.outlineVariant, RoundedCornerShape(8.dp))
                        ) {
                            WhatsAppWallpaperBackground(
                                modifier = Modifier.matchParentSize(),
                                style = option
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(option.labelRes()),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = cs.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_ok)) }
        }
    )
}

@Composable
internal fun MuteConversationDialog(
    currentlyMuted: Boolean,
    onPick: (MuteDuration) -> Unit,
    onDismiss: () -> Unit
) {
    val options = buildList {
        add(MuteDuration.ONE_HOUR to R.string.mute_1_hour)
        add(MuteDuration.EIGHT_HOURS to R.string.mute_8_hours)
        add(MuteDuration.ONE_WEEK to R.string.mute_1_week)
        add(MuteDuration.ALWAYS to R.string.mute_always)
        if (currentlyMuted) add(MuteDuration.UNMUTE to R.string.mute_off)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                if (currentlyMuted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                contentDescription = null
            )
        },
        title = { Text(stringResource(R.string.mute_dialog_title)) },
        text = {
            Column {
                options.forEach { (duration, labelRes) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onPick(duration)
                                onDismiss()
                            }
                            .heightIn(min = A11y.MIN_TOUCH_DP.dp)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (duration == MuteDuration.UNMUTE) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        }
    )
}

@Composable
internal fun PreferredSimDialog(
    sims: List<SimCard>,
    currentSubId: Int,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val options = buildList {
        add(-1 to stringResource(R.string.settings_sim_default))
        sims.forEach { sim ->
            val label = sim.displayName?.takeIf { it.isNotBlank() }
                ?: sim.carrierName?.takeIf { it.isNotBlank() }
                ?: "SIM ${sim.slotIndex + 1}"
            add(sim.subscriptionId to "$label (SIM ${sim.slotIndex + 1})")
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.SimCard, contentDescription = null) },
        title = { Text(stringResource(R.string.preferred_sim_title)) },
        text = {
            Column {
                options.forEach { (subId, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onPick(subId)
                                onDismiss()
                            }
                            .heightIn(min = A11y.MIN_TOUCH_DP.dp)
                    ) {
                        RadioButton(selected = currentSubId == subId, onClick = {
                            onPick(subId)
                            onDismiss()
                        })
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickTemplatesSheet(
    templates: List<String>,
    onSelect: (String) -> Unit,
    onUpdateTemplates: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newTemplate by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Quickreply,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.quick_templates_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newTemplate,
                    onValueChange = { newTemplate = it },
                    placeholder = { Text(stringResource(R.string.quick_templates_add_hint)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = {
                        val trimmed = newTemplate.trim()
                        if (trimmed.isNotEmpty()) {
                            onUpdateTemplates(templates + trimmed)
                            newTemplate = ""
                        }
                    },
                    enabled = newTemplate.isNotBlank()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add))
                }
            }
            if (templates.isEmpty()) {
                Text(
                    text = stringResource(R.string.quick_templates_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    itemsIndexed(templates) { index, text ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelect(text)
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    onUpdateTemplates(templates.filterIndexed { i, _ -> i != index })
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.access_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (index != templates.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
