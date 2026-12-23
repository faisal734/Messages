package com.anindra.messages.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.SwipeLeft
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.MessageSwipeAction
import com.anindra.messages.data.SwipeAction

/**
 * Both inbox conversation-row swipe actions and inside-chat message swipe
 * actions on one clean settings page.
 */
@Composable
internal fun SwipeActionsScreen(
    leftAction: SwipeAction,
    rightAction: SwipeAction,
    onLeftChange: (SwipeAction) -> Unit,
    onRightChange: (SwipeAction) -> Unit,
    onBack: () -> Unit,
    messageSwipeEnabled: Boolean = true,
    messageLeftAction: MessageSwipeAction = MessageSwipeAction.DEFAULT_LEFT,
    messageRightAction: MessageSwipeAction = MessageSwipeAction.DEFAULT_RIGHT,
    messageHapticsEnabled: Boolean = true,
    showTrayTrash: Boolean = true,
    showTrayDeleteForever: Boolean = true,
    showTrayNote: Boolean = true,
    onMessageSwipeEnabledChange: (Boolean) -> Unit = {},
    onMessageLeftChange: (MessageSwipeAction) -> Unit = {},
    onMessageRightChange: (MessageSwipeAction) -> Unit = {},
    onMessageHapticsChange: (Boolean) -> Unit = {},
    onTrayTrashChange: (Boolean) -> Unit = {},
    onTrayDeleteForeverChange: (Boolean) -> Unit = {},
    onTrayNoteChange: (Boolean) -> Unit = {},
    onResetMessageDefaults: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    var pickingDirection by remember { mutableStateOf<SwipeDirection?>(null) }
    var pickingMessageDirection by remember { mutableStateOf<SwipeDirection?>(null) }

    val anyUsesMenu = messageLeftAction.isMenu || messageRightAction.isMenu
    val controlsEnabled = messageSwipeEnabled

    SettingsScaffold(
        title = stringResource(R.string.settings_swipe_actions_title),
        onBack = onBack
    ) {
        SettingsGroup {
            SettingsRow(
                position = RowPosition.FIRST,
                title = stringResource(R.string.swipe_left_title),
                subtitle = stringResource(leftAction.labelRes()),
                onClick = { pickingDirection = SwipeDirection.LEFT },
                trailing = { ChangeAffordance() },
                preview = { SwipeActionPreview(SwipeDirection.LEFT, leftAction) }
            )
            SettingsRow(
                position = RowPosition.LAST,
                title = stringResource(R.string.swipe_right_title),
                subtitle = stringResource(rightAction.labelRes()),
                onClick = { pickingDirection = SwipeDirection.RIGHT },
                trailing = { ChangeAffordance() },
                preview = { SwipeActionPreview(SwipeDirection.RIGHT, rightAction) }
            )
        }
        SettingsFooter(stringResource(R.string.settings_inbox_footer))

        SettingsSectionHeader(stringResource(R.string.msg_swipe_section_title))
        SettingsGroup {
            SettingsRow(
                position = RowPosition.FIRST,
                title = stringResource(R.string.msg_swipe_enable_title),
                subtitle = stringResource(R.string.msg_swipe_enable_subtitle),
                checked = messageSwipeEnabled,
                onChecked = onMessageSwipeEnabledChange,
                leadingIcon = Icons.Rounded.Swipe
            )
            SettingsRow(
                position = RowPosition.MIDDLE,
                title = stringResource(R.string.swipe_left_title),
                subtitle = stringResource(messageLeftAction.labelRes()),
                enabled = controlsEnabled,
                onClick = { pickingMessageDirection = SwipeDirection.LEFT },
                leadingIcon = Icons.Rounded.SwipeLeft,
                trailing = { ChangeAffordance() }
            )
            SettingsRow(
                position = RowPosition.MIDDLE,
                title = stringResource(R.string.swipe_right_title),
                subtitle = stringResource(messageRightAction.labelRes()),
                enabled = controlsEnabled,
                onClick = { pickingMessageDirection = SwipeDirection.RIGHT },
                leadingIcon = Icons.Rounded.SwipeRight,
                trailing = { ChangeAffordance() }
            )
            SettingsRow(
                position = if (anyUsesMenu) RowPosition.MIDDLE else RowPosition.LAST,
                title = stringResource(R.string.msg_swipe_haptics_title),
                checked = messageHapticsEnabled,
                enabled = controlsEnabled,
                onChecked = onMessageHapticsChange,
                leadingIcon = Icons.Rounded.Vibration
            )
            if (anyUsesMenu) {
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.chat_swipe_trash),
                    checked = showTrayTrash,
                    enabled = controlsEnabled && MessageSwipeAction.canTurnOffTrayItem(
                        currentlyOn = showTrayTrash,
                        showNote = showTrayNote,
                        showTrash = showTrayTrash,
                        showDeleteForever = showTrayDeleteForever
                    ),
                    onChecked = onTrayTrashChange,
                    leadingIcon = Icons.Rounded.Delete
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.chat_swipe_delete_forever),
                    checked = showTrayDeleteForever,
                    enabled = controlsEnabled && MessageSwipeAction.canTurnOffTrayItem(
                        currentlyOn = showTrayDeleteForever,
                        showNote = showTrayNote,
                        showTrash = showTrayTrash,
                        showDeleteForever = showTrayDeleteForever
                    ),
                    onChecked = onTrayDeleteForeverChange,
                    leadingIcon = Icons.Rounded.DeleteForever
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.chat_note_add),
                    checked = showTrayNote,
                    enabled = controlsEnabled && MessageSwipeAction.canTurnOffTrayItem(
                        currentlyOn = showTrayNote,
                        showNote = showTrayNote,
                        showTrash = showTrayTrash,
                        showDeleteForever = showTrayDeleteForever
                    ),
                    onChecked = onTrayNoteChange,
                    leadingIcon = Icons.Rounded.StickyNote2
                )
                SettingsRow(
                    position = RowPosition.LAST,
                    title = stringResource(R.string.msg_swipe_reset_defaults),
                    onClick = onResetMessageDefaults,
                    leadingIcon = Icons.Rounded.Restore
                )
            }
        }
        SettingsFooter(stringResource(R.string.msg_swipe_footer))
    }

    pickingDirection?.let { direction ->
        SwipeActionDialog(
            current = if (direction == SwipeDirection.LEFT) leftAction else rightAction,
            onPick = { picked ->
                if (direction == SwipeDirection.LEFT) onLeftChange(picked) else onRightChange(picked)
                pickingDirection = null
            },
            onDismiss = { pickingDirection = null }
        )
    }

    pickingMessageDirection?.let { direction ->
        MessageSwipeActionDialog(
            current = if (direction == SwipeDirection.LEFT) messageLeftAction else messageRightAction,
            direction = direction,
            onPick = { picked ->
                if (direction == SwipeDirection.LEFT) onMessageLeftChange(picked) else onMessageRightChange(picked)
                pickingMessageDirection = null
            },
            onDismiss = { pickingMessageDirection = null }
        )
    }
}

@Composable
internal fun MessageSwipeActionDialog(
    current: MessageSwipeAction,
    direction: SwipeDirection,
    onPick: (MessageSwipeAction) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val options = MessageSwipeAction.entries
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(cs.primaryContainer, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (direction == SwipeDirection.LEFT) Icons.Rounded.SwipeLeft else Icons.Rounded.SwipeRight,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer
                )
            }
        },
        title = {
            Text(
                text = stringResource(
                    if (direction == SwipeDirection.LEFT) R.string.swipe_left_title
                    else R.string.swipe_right_title
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { option ->
                    val selected = current == option
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) cs.primaryContainer else cs.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = selected,
                                onClick = { onPick(option) }
                            )
                            .testTag("msg_swipe_option_${option.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = option.icon(),
                                contentDescription = null,
                                tint = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(option.labelRes()),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) cs.onPrimaryContainer else cs.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            RadioButton(selected = selected, onClick = null)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
