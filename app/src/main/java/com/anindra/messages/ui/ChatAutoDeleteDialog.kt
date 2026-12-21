package com.anindra.messages.ui

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.ChatAutoDeleteAction
import com.anindra.messages.data.ChatAutoDeleteConfig
import com.anindra.messages.data.ChatAutoDeleteDuration

internal fun ChatAutoDeleteDuration.labelRes(): Int = when (this) {
    ChatAutoDeleteDuration.OFF -> R.string.chat_auto_delete_off
    ChatAutoDeleteDuration.ONE_HOUR -> R.string.chat_auto_delete_1h
    ChatAutoDeleteDuration.ONE_DAY -> R.string.chat_auto_delete_24h
    ChatAutoDeleteDuration.SEVEN_DAYS -> R.string.chat_auto_delete_7d
    ChatAutoDeleteDuration.THIRTY_DAYS -> R.string.chat_auto_delete_30d
    ChatAutoDeleteDuration.NINETY_DAYS -> R.string.chat_auto_delete_90d
}

internal fun ChatAutoDeleteAction.labelRes(): Int = when (this) {
    ChatAutoDeleteAction.TRASH -> R.string.chat_auto_delete_dest_trash
    ChatAutoDeleteAction.PERMANENT -> R.string.chat_auto_delete_dest_permanent
}

internal fun ChatAutoDeleteAction.descriptionRes(): Int = when (this) {
    ChatAutoDeleteAction.TRASH -> R.string.chat_auto_delete_dest_trash_desc
    ChatAutoDeleteAction.PERMANENT -> R.string.chat_auto_delete_dest_permanent_desc
}

internal fun chatAutoDeleteSummary(config: ChatAutoDeleteConfig, context: Context): String {
    if (!config.isEnabled) return context.getString(R.string.chat_auto_delete_off)
    return context.getString(
        R.string.chat_auto_delete_summary_active,
        context.getString(config.duration.labelRes()),
        context.getString(config.action.labelRes())
    )
}

@Composable
internal fun ChatAutoDeleteDialog(
    initial: ChatAutoDeleteConfig,
    onSave: (ChatAutoDeleteDuration, ChatAutoDeleteAction) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var selectedDuration by remember(initial) { mutableStateOf(initial.duration) }
    var selectedAction by remember(initial) { mutableStateOf(initial.action) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("chat_auto_delete_dialog"),
        title = { Text(stringResource(R.string.chat_auto_delete_dialog_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                ChatAutoDeleteDuration.entries.forEach { duration ->
                    val isChecked = selectedDuration == duration
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { selectedDuration = duration }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("auto_delete_duration_${duration.storageValue}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isChecked, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(duration.labelRes()),
                            style = MaterialTheme.typography.bodyLarge,
                            color = cs.onSurface
                        )
                    }
                }

                AnimatedVisibility(
                    visible = selectedDuration != ChatAutoDeleteDuration.OFF,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("auto_delete_destination_section")
                    ) {
                        HorizontalDivider(color = cs.outlineVariant)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.chat_auto_delete_dest_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.primary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                        ChatAutoDeleteAction.entries.forEach { action ->
                            val isChecked = selectedAction == action
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { selectedAction = action }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("auto_delete_action_${action.storageValue}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = isChecked, onClick = null)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(action.labelRes()),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (action == ChatAutoDeleteAction.PERMANENT && isChecked) {
                                            cs.error
                                        } else {
                                            cs.onSurface
                                        }
                                    )
                                    Text(
                                        text = stringResource(action.descriptionRes()),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.chat_auto_delete_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(selectedDuration, selectedAction) },
                modifier = Modifier.testTag("auto_delete_save_button")
            ) {
                Text(stringResource(R.string.chat_auto_delete_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("auto_delete_cancel_button")
            ) {
                Text(stringResource(R.string.chat_cancel))
            }
        }
    )
}
