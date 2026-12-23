package com.anindra.messages.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.MessageSwipeAction
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/** Label resource for any [MessageSwipeAction] inside settings pickers and accessibility strings. */
internal fun MessageSwipeAction.labelRes(): Int = when (this) {
    MessageSwipeAction.OFF -> R.string.swipe_action_off
    MessageSwipeAction.ACTIONS_MENU -> R.string.msg_swipe_action_menu
    MessageSwipeAction.REPLY -> R.string.chat_swipe_reply
    MessageSwipeAction.TRASH -> R.string.chat_swipe_trash
    MessageSwipeAction.DELETE_FOREVER -> R.string.chat_swipe_delete_forever
    MessageSwipeAction.ADD_NOTE -> R.string.chat_note_add
    MessageSwipeAction.STAR -> R.string.chat_star
    MessageSwipeAction.COPY -> R.string.icon_copy
    MessageSwipeAction.FORWARD -> R.string.chat_forward
}

internal fun MessageSwipeAction.icon(): ImageVector = when (this) {
    MessageSwipeAction.OFF -> Icons.Rounded.Block
    MessageSwipeAction.ACTIONS_MENU -> Icons.Rounded.MenuOpen
    MessageSwipeAction.REPLY -> Icons.AutoMirrored.Rounded.Reply
    MessageSwipeAction.TRASH -> Icons.Rounded.Delete
    MessageSwipeAction.DELETE_FOREVER -> Icons.Rounded.DeleteForever
    MessageSwipeAction.ADD_NOTE -> Icons.Rounded.StickyNote2
    MessageSwipeAction.STAR -> Icons.Rounded.Star
    MessageSwipeAction.COPY -> Icons.Rounded.ContentCopy
    MessageSwipeAction.FORWARD -> Icons.AutoMirrored.Rounded.Forward
}

/**
 * Physical horizontal swipe wrapper for chat message bubbles.
 *
 * Uses [absoluteOffset] intentionally so physical directions never mirror in RTL:
 * - Physical LEFT swipe (dragX < 0) runs [leftAction] (default: options tray).
 * - Physical RIGHT swipe (dragX > 0) runs [rightAction] (default: Reply).
 */
@Composable
internal fun SwipeableMessageItem(
    enabled: Boolean,
    canReply: Boolean,
    hasBody: Boolean = true,
    isRevealed: Boolean,
    onRevealChange: (Boolean) -> Unit,
    onReply: () -> Unit,
    onAddNote: () -> Unit,
    onMoveToTrash: () -> Unit,
    onDeleteForever: () -> Unit,
    onToggleStar: () -> Unit = {},
    onCopy: () -> Unit = {},
    onForward: () -> Unit = {},
    leftAction: MessageSwipeAction = MessageSwipeAction.DEFAULT_LEFT,
    rightAction: MessageSwipeAction = MessageSwipeAction.DEFAULT_RIGHT,
    hapticsEnabled: Boolean = true,
    showTrayNote: Boolean = true,
    showTrayTrash: Boolean = true,
    showTrayDeleteForever: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme

    val effTrayCount = MessageSwipeAction.trayCount(showTrayNote, showTrayTrash, showTrayDeleteForever)
        .coerceAtLeast(1)
    val effectiveNote = showTrayNote || (!showTrayTrash && !showTrayDeleteForever)
    val revealWidthPx = with(density) { (effTrayCount * 50 + 14).dp.toPx() }
    val thresholdPx = with(density) { 64.dp.toPx() }
    val maxDirectPullPx = with(density) { 92.dp.toPx() }

    val allowLeft = enabled && leftAction.canRunOn(hasBody = hasBody, canReply = canReply)
    val allowRight = enabled && rightAction.canRunOn(hasBody = hasBody, canReply = canReply)

    val offsetX = remember { Animatable(0f) }
    var hapticFired by remember { mutableStateOf(false) }

    fun fireAction(action: MessageSwipeAction) {
        when (action) {
            MessageSwipeAction.REPLY -> onReply()
            MessageSwipeAction.ADD_NOTE -> onAddNote()
            MessageSwipeAction.TRASH -> onMoveToTrash()
            MessageSwipeAction.DELETE_FOREVER -> onDeleteForever()
            MessageSwipeAction.STAR -> onToggleStar()
            MessageSwipeAction.COPY -> onCopy()
            MessageSwipeAction.FORWARD -> onForward()
            MessageSwipeAction.ACTIONS_MENU, MessageSwipeAction.OFF -> Unit
        }
    }

    LaunchedEffect(isRevealed, enabled, allowLeft, allowRight) {
        if (!enabled || !isRevealed) {
            if (offsetX.value != 0f) {
                offsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                )
            }
        }
    }

    val currentOffset = offsetX.value
    val rightProgress = if (currentOffset > 0f) (currentOffset / thresholdPx).coerceIn(0f, 1f) else 0f
    val leftProgress = if (currentOffset < 0f) (abs(currentOffset) / thresholdPx).coerceIn(0f, 1f) else 0f

    val closeAndRun: (() -> Unit) -> Unit = { action ->
        onRevealChange(false)
        scope.launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
        action()
    }

    Box(modifier = modifier.fillMaxWidth()) {
        // Physical LEFT edge (revealed when swiping RIGHT)
        if (rightProgress > 0.04f || (isRevealed && rightAction.isMenu && currentOffset > 0f)) {
            if (rightAction.isMenu) {
                MessageSwipeActionTray(
                    alignment = Alignment.CenterStart,
                    alpha = if (isRevealed && currentOffset > 0f) 1f else rightProgress,
                    showNote = effectiveNote,
                    showTrash = showTrayTrash,
                    showDeleteForever = showTrayDeleteForever,
                    onNote = { closeAndRun(onAddNote) },
                    onTrash = { closeAndRun(onMoveToTrash) },
                    onDeleteForever = { closeAndRun(onDeleteForever) },
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp)
                )
            } else {
                DirectSwipeBadge(
                    action = rightAction,
                    progress = rightProgress,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp)
                )
            }
        }

        // Physical RIGHT edge (revealed when swiping LEFT)
        if (leftProgress > 0.04f || (isRevealed && leftAction.isMenu && currentOffset <= 0f)) {
            if (leftAction.isMenu) {
                MessageSwipeActionTray(
                    alignment = Alignment.CenterEnd,
                    alpha = if (isRevealed && currentOffset <= 0f) 1f else leftProgress,
                    showNote = effectiveNote,
                    showTrash = showTrayTrash,
                    showDeleteForever = showTrayDeleteForever,
                    onNote = { closeAndRun(onAddNote) },
                    onTrash = { closeAndRun(onMoveToTrash) },
                    onDeleteForever = { closeAndRun(onDeleteForever) },
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp)
                )
            } else {
                DirectSwipeBadge(
                    action = leftAction,
                    progress = leftProgress,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)
                )
            }
        }

        // Foreground bubble shifted physically left/right regardless of RTL
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .absoluteOffset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(allowLeft, allowRight, leftAction, rightAction, hapticsEnabled, revealWidthPx) {
                    if (!allowLeft && !allowRight) return@pointerInput
                    val minAllowed = when {
                        !allowLeft -> 0f
                        leftAction.isMenu -> -revealWidthPx
                        else -> -maxDirectPullPx
                    }
                    val maxAllowed = when {
                        !allowRight -> 0f
                        rightAction.isMenu -> revealWidthPx
                        else -> maxDirectPullPx
                    }
                    detectHorizontalDragGestures(
                        onDragStart = {
                            hapticFired = false
                        },
                        onDragCancel = {
                            scope.launch {
                                val target = when {
                                    allowLeft && leftAction.isMenu && offsetX.value <= -thresholdPx -> -revealWidthPx
                                    allowRight && rightAction.isMenu && offsetX.value >= thresholdPx -> revealWidthPx
                                    else -> 0f
                                }
                                onRevealChange(target != 0f)
                                offsetX.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow))
                            }
                        },
                        onDragEnd = {
                            val current = offsetX.value
                            scope.launch {
                                when {
                                    allowRight && current >= thresholdPx -> {
                                        if (rightAction.isMenu) {
                                            onRevealChange(true)
                                            offsetX.animateTo(revealWidthPx, spring(stiffness = Spring.StiffnessMediumLow))
                                        } else {
                                            fireAction(rightAction)
                                            onRevealChange(false)
                                            offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                        }
                                    }
                                    allowLeft && current <= -thresholdPx -> {
                                        if (leftAction.isMenu) {
                                            onRevealChange(true)
                                            offsetX.animateTo(-revealWidthPx, spring(stiffness = Spring.StiffnessMediumLow))
                                        } else {
                                            fireAction(leftAction)
                                            onRevealChange(false)
                                            offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                        }
                                    }
                                    else -> {
                                        onRevealChange(false)
                                        offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                    }
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            val nextRaw = offsetX.value + dragAmount
                            val clamped = nextRaw.coerceIn(minAllowed, maxAllowed)
                            if (clamped != offsetX.value) {
                                change.consume()
                                scope.launch { offsetX.snapTo(clamped) }
                                val crossed = (allowRight && clamped >= thresholdPx) ||
                                    (allowLeft && clamped <= -thresholdPx)
                                if (hapticsEnabled && crossed && !hapticFired) {
                                    hapticFired = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                } else if (abs(clamped) < thresholdPx * 0.7f) {
                                    hapticFired = false
                                }
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

@Composable
private fun DirectSwipeBadge(
    action: MessageSwipeAction,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val isDestructive = action == MessageSwipeAction.DELETE_FOREVER
    val activeBg = if (isDestructive) cs.error else cs.primary
    val activeFg = if (isDestructive) cs.onError else cs.onPrimary
    val idleBg = if (isDestructive) cs.errorContainer else cs.primaryContainer
    val idleFg = if (isDestructive) cs.onErrorContainer else cs.onPrimaryContainer

    Surface(
        shape = CircleShape,
        color = if (progress >= 1f) activeBg else idleBg,
        tonalElevation = 2.dp,
        modifier = modifier
            .size(40.dp)
            .alpha(progress)
            .scale(0.68f + 0.32f * progress)
            .testTag("swipe_direct_indicator")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = action.icon(),
                contentDescription = stringResource(action.labelRes()),
                tint = if (progress >= 1f) activeFg else idleFg,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MessageSwipeActionTray(
    alignment: Alignment,
    alpha: Float,
    showNote: Boolean,
    showTrash: Boolean,
    showDeleteForever: Boolean,
    onNote: () -> Unit,
    onTrash: () -> Unit,
    onDeleteForever: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .alpha(alpha)
            .testTag("swipe_message_actions")
    ) {
        if (showNote) {
            SwipeActionIconButton(
                icon = Icons.Rounded.StickyNote2,
                contentDescription = stringResource(R.string.chat_note_action),
                containerColor = cs.secondaryContainer,
                contentColor = cs.onSecondaryContainer,
                testTag = "swipe_action_note",
                onClick = onNote
            )
        }
        if (showTrash) {
            SwipeActionIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = stringResource(R.string.chat_swipe_trash),
                containerColor = cs.surfaceContainerHighest,
                contentColor = cs.onSurface,
                testTag = "swipe_action_trash",
                onClick = onTrash
            )
        }
        if (showDeleteForever) {
            SwipeActionIconButton(
                icon = Icons.Rounded.DeleteForever,
                contentDescription = stringResource(R.string.chat_swipe_delete_forever),
                containerColor = cs.errorContainer,
                contentColor = cs.onErrorContainer,
                testTag = "swipe_action_delete_forever",
                onClick = onDeleteForever
            )
        }
    }
}

@Composable
private fun SwipeActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Confirmation dialog for permanently deleting a single message from swipe actions. */
@Composable
internal fun PermanentDeleteMessageDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteForever,
                contentDescription = null,
                tint = cs.error
            )
        },
        title = {
            DialogText(stringResource(R.string.chat_delete_forever_title))
        },
        text = {
            DialogText(stringResource(R.string.chat_delete_forever_message))
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = cs.error),
                modifier = Modifier.testTag("confirm_permanent_delete_message_button")
            ) {
                Text(stringResource(R.string.chat_delete_forever_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
