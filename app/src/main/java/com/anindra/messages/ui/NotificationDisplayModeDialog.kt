package com.anindra.messages.ui

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.NotificationDisplayMode

internal fun NotificationDisplayMode.labelRes(): Int = when (this) {
    NotificationDisplayMode.MUTE_ALL -> R.string.notif_display_mode_mute_all
    NotificationDisplayMode.HAVE_MESSAGE -> R.string.notif_display_mode_have_message
    NotificationDisplayMode.SENDER_ONLY -> R.string.notif_display_mode_sender_only
    NotificationDisplayMode.SENDER_AND_BODY -> R.string.notif_display_mode_sender_body
}

internal fun NotificationDisplayMode.descriptionRes(): Int = when (this) {
    NotificationDisplayMode.MUTE_ALL -> R.string.notif_display_mode_mute_all_desc
    NotificationDisplayMode.HAVE_MESSAGE -> R.string.notif_display_mode_have_message_desc
    NotificationDisplayMode.SENDER_ONLY -> R.string.notif_display_mode_sender_only_desc
    NotificationDisplayMode.SENDER_AND_BODY -> R.string.notif_display_mode_sender_body_desc
}

internal fun notificationDisplayModeLabel(mode: NotificationDisplayMode, context: Context): String =
    context.getString(mode.labelRes())

@Composable
internal fun NotificationDisplayModeDialog(
    title: String,
    selected: NotificationDisplayMode?,
    allowDefaultOption: Boolean = false,
    appDefaultMode: NotificationDisplayMode = NotificationDisplayMode.SENDER_AND_BODY,
    onSelect: (NotificationDisplayMode?) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("notif_display_mode_dialog"),
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (allowDefaultOption) {
                    val isDefaultSelected = selected == null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelect(null) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("notif_mode_default"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isDefaultSelected, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    R.string.notif_display_mode_default,
                                    stringResource(appDefaultMode.labelRes())
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = cs.onSurface
                            )
                        }
                    }
                }
                NotificationDisplayMode.entries.forEach { mode ->
                    val isChecked = selected == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelect(mode) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("notif_mode_${mode.storageValue}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isChecked, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(mode.labelRes()),
                                style = MaterialTheme.typography.bodyLarge,
                                color = cs.onSurface
                            )
                            Text(
                                text = stringResource(mode.descriptionRes()),
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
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
