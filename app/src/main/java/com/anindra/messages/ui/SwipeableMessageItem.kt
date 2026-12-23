package com.anindra.messages.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.AbsoluteAlignment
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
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
 * Horizontal swipe wrapper for chat message bubbles.
 *
 * Uses [AbsoluteAlignment], [absolutePadding], and [absoluteOffset] together so
 * the revealed action tray always matches the physical space freed behind the
 * bubble in both LTR and RTL. The primary (menu) action always opens inward
 * toward the center of the screen so sent and received bubbles never disappear
 * off-screen when swiped.
 */
@Composable
internal fun SwipeableMessageItem(
    enabled: Boolean,
    isMe: Boolean = false,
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
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val bubbleOnPhysicalLeft = (isMe == isRtl)

    // In RTL: sent bubbles sit on the physical LEFT (swipe RIGHT inward to reveal tray on left),
    // received bubbles sit on the physical RIGHT (swipe LEFT inward to reveal tray on right).
    val swipeRightAction = if (bubbleOnPhysicalLeft) leftAction else rightAction
    val swipeLeftAction = if (bubbleOnPhysicalLeft) rightAction else leftAction

    val effTrayCount = MessageSwipeAction.trayCount(showTrayNote, showTrayTrash, showTrayDeleteForever)
        .coerceAtLeast(1)
    val effectiveNote = showTrayNote || (!showTrayTrash && !showTrayDeleteForever)
    val revealWidthPx = with(density) { (effTrayCount * 50 + 14).dp.toPx() }
    val thresholdPx = with(density) { 56.dp.toPx() }
    val maxDirectPullPx = with(density) { 64.dp.toPx() }

    val allowLeft = enabled && swipeLeftAction.canRunOn(hasBody = hasBody, canReply = canReply)
    val allowRight = enabled && swipeRightAction.canRunOn(hasBody = hasBody, canReply = canReply)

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
        // Physical LEFT edge (revealed when bubble is dragged RIGHT, offsetX > 0)
        if (rightProgress > 0.04f || (isRevealed && swipeRightAction.isMenu && currentOffset > 0f)) {
            val trayZ = if (isRevealed && swipeRightAction.isMenu && currentOffset > 0f) 2f else 0f
            if (swipeRightAction.isMenu) {
                MessageSwipeActionTray(
                    alpha = if (isRevealed && currentOffset > 0f) 1f else rightProgress,
                    showNote = effectiveNote,
                    showTrash = showTrayTrash,
                    showDeleteForever = showTrayDeleteForever,
                    onNote = { closeAndRun(onAddNote) },
                    onTrash = { closeAndRun(onMoveToTrash) },
                    onDeleteForever = { closeAndRun(onDeleteForever) },
                    modifier = Modifier
                        .align(AbsoluteAlignment.CenterLeft)
                        .absolutePadding(left = 6.dp)
                        .zIndex(trayZ)
                )
            } else {
                DirectSwipeBadge(
                    action = swipeRightAction,
                    progress = rightProgress,
                    modifier = Modifier
                        .align(AbsoluteAlignment.CenterLeft)
                        .absolutePadding(left = 12.dp)
                        .zIndex(0f)
                )
            }
        }

        // Physical RIGHT edge (revealed when bubble is dragged LEFT, offsetX < 0)
        if (leftProgress > 0.04f || (isRevealed && swipeLeftAction.isMenu && currentOffset < 0f)) {
            val trayZ = if (isRevealed && swipeLeftAction.isMenu && currentOffset < 0f) 2f else 0f
            if (swipeLeftAction.isMenu) {
                MessageSwipeActionTray(
                    alpha = if (isRevealed && currentOffset < 0f) 1f else leftProgress,
                    showNote = effectiveNote,
                    showTrash = showTrayTrash,
                    showDeleteForever = showTrayDeleteForever,
                    onNote = { closeAndRun(onAddNote) },
                    onTrash = { closeAndRun(onMoveToTrash) },
                    onDeleteForever = { closeAndRun(onDeleteForever) },
                    modifier = Modifier
                        .align(AbsoluteAlignment.CenterRight)
                        .absolutePadding(right = 6.dp)
                        .zIndex(trayZ)
                )
            } else {
                DirectSwipeBadge(
                    action = swipeLeftAction,
                    progress = leftProgress,
                    modifier = Modifier
                        .align(AbsoluteAlignment.CenterRight)
                        .absolutePadding(right = 12.dp)
                        .zIndex(0f)
                )
            }
        }

        // Foreground bubble shifted physically left/right matching the tray alignment above
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(1f)
                .absoluteOffset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(allowLeft, allowRight, swipeLeftAction, swipeRightAction, hapticsEnabled, revealWidthPx) {
                    if (!allowLeft && !allowRight) return@pointerInput
                    val minAllowed = when {
                        !allowLeft -> 0f
                        swipeLeftAction.isMenu -> -revealWidthPx
                        else -> -maxDirectPullPx
                    }
                    val maxAllowed = when {
                        !allowRight -> 0f
                        swipeRightAction.isMenu -> revealWidthPx
                        else -> maxDirectPullPx
                    }
                    detectHorizontalDragGestures(
                        onDragStart = {
                            hapticFired = false
                        },
                        onDragCancel = {
                            scope.launch {
                                val target = when {
                                    allowLeft && swipeLeftAction.isMenu && offsetX.value <= -thresholdPx -> -revealWidthPx
                                    allowRight && swipeRightAction.isMenu && offsetX.value >= thresholdPx -> revealWidthPx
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
                                        if (swipeRightAction.isMenu) {
                                            onRevealChange(true)
                                            offsetX.animateTo(revealWidthPx, spring(stiffness = Spring.StiffnessMediumLow))
                                        } else {
                                            fireAction(swipeRightAction)
                                            onRevealChange(false)
                                            offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                        }
                                    }
                                    allowLeft && current <= -thresholdPx -> {
                                        if (swipeLeftAction.isMenu) {
                                            onRevealChange(true)
                                            offsetX.animateTo(-revealWidthPx, spring(stiffness = Spring.StiffnessMediumLow))
                                        } else {
                                            fireAction(swipeLeftAction)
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

/** Confirmation dialog for moving a single message to Trash from swipe actions. */
@Composable
internal fun TrashMessageConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = null,
                tint = cs.error
            )
        },
        title = {
            DialogText(stringResource(R.string.chat_trash_confirm_title))
        },
        text = {
            DialogText(stringResource(R.string.chat_trash_confirm_message))
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = cs.error),
                modifier = Modifier.testTag("confirm_trash_message_button")
            ) {
                Text(stringResource(R.string.chat_swipe_trash))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

/** Confirmation dialog for moving a conversation to Trash from inbox swipe gestures. */
@Composable
internal fun TrashConversationConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = null,
                tint = cs.error
            )
        },
        title = {
            DialogText(stringResource(R.string.convo_trash_confirm_title))
        },
        text = {
            DialogText(stringResource(R.string.convo_trash_confirm_message))
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = cs.error),
                modifier = Modifier.testTag("confirm_trash_convo_button")
            ) {
                Text(stringResource(R.string.chat_swipe_trash))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
