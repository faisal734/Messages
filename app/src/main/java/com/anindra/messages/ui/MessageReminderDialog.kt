package com.anindra.messages.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.MessageReminder
import com.anindra.messages.data.MessageRemindersCodec
import com.anindra.messages.data.SettingsStore

/** Picker dialog for scheduling or cancelling a reminder on a single message. */
@Composable
internal fun MessageReminderDialog(
    existing: MessageReminder?,
    onSchedule: (triggerAtMillis: Long) -> Unit,
    onRemove: () -> Unit,
    onPickCustom: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val now = System.currentTimeMillis()
    val tomorrow = MessageRemindersCodec.tomorrowMorningMillis(now)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("message_reminder_dialog"),
        icon = {
            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = cs.primary)
        },
        title = { Text(stringResource(R.string.reminder_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (existing != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cs.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = cs.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatDateTime(
                                    existing.triggerAtMillis,
                                    DateStyle.Day,
                                    is24HourFormat(context),
                                    SettingsStore.calendarSystemOf(context)
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onPrimaryContainer
                            )
                        }
                    }
                }
                ReminderPresetRow(
                    icon = Icons.Rounded.Schedule,
                    label = stringResource(R.string.reminder_in_15m),
                    tag = "reminder_preset_15m",
                    onClick = { onSchedule(now + 15L * 60_000L) }
                )
                ReminderPresetRow(
                    icon = Icons.Rounded.Schedule,
                    label = stringResource(R.string.reminder_in_1h),
                    tag = "reminder_preset_1h",
                    onClick = { onSchedule(now + 60L * 60_000L) }
                )
                ReminderPresetRow(
                    icon = Icons.Rounded.Schedule,
                    label = stringResource(R.string.reminder_in_3h),
                    tag = "reminder_preset_3h",
                    onClick = { onSchedule(now + 3L * 60L * 60_000L) }
                )
                ReminderPresetRow(
                    icon = Icons.Rounded.WbSunny,
                    label = stringResource(R.string.reminder_tomorrow_morning),
                    tag = "reminder_preset_tomorrow",
                    onClick = { onSchedule(tomorrow) }
                )
                ReminderPresetRow(
                    icon = Icons.Rounded.Alarm,
                    label = stringResource(R.string.reminder_custom_time),
                    tag = "reminder_preset_custom",
                    onClick = onPickCustom
                )
                if (existing != null) {
                    Spacer(Modifier.height(4.dp))
                    HorizontalDivider(color = cs.outlineVariant)
                    ReminderPresetRow(
                        icon = Icons.Rounded.DeleteOutline,
                        label = stringResource(R.string.reminder_remove),
                        tag = "reminder_remove_button",
                        tint = cs.error,
                        onClick = onRemove
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.chat_cancel))
            }
        }
    )
}

@Composable
internal fun ReminderPresetRow(
    icon: ImageVector,
    label: String,
    tag: String,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint
        )
    }
}
