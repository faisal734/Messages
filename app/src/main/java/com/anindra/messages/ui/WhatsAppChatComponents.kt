package com.anindra.messages.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Drafts
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anindra.messages.R
import com.anindra.messages.data.ChatWallpaperStyle
import com.anindra.messages.data.DeliveryIndicatorStyle
import com.anindra.messages.data.Message
import com.anindra.messages.data.SavedMessages
import com.anindra.messages.data.SettingsStore
import com.anindra.messages.ui.theme.waCheckDelivered
import com.anindra.messages.ui.theme.waCheckMuted
import com.anindra.messages.ui.theme.waIncomingBubble
import com.anindra.messages.ui.theme.waOnIncomingBubble
import com.anindra.messages.ui.theme.waOnOutgoingBubble
import com.anindra.messages.ui.theme.waOutgoingBubble
import com.anindra.messages.ui.theme.waPattern
import com.anindra.messages.ui.theme.waWallpaper

/**
 * Subtle geometric WhatsApp-style chat wallpaper drawn with Compose Canvas
 * using theme-aware semantic colors (zero heavy bitmap assets).
 */
@Composable
internal fun WhatsAppWallpaperBackground(
    modifier: Modifier = Modifier,
    style: ChatWallpaperStyle = ChatWallpaperStyle.PATTERN
) {
    val cs = MaterialTheme.colorScheme
    val bg = when (style) {
        ChatWallpaperStyle.PLAIN -> cs.surface
        ChatWallpaperStyle.SOLID_TINT, ChatWallpaperStyle.PATTERN -> cs.waWallpaper
    }
    val ink = cs.waPattern
    Box(modifier = modifier.background(bg)) {
        if (style != ChatWallpaperStyle.PATTERN) return@Box
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 56.dp.toPx()
            val strokeWidth = 1.1.dp.toPx()
            val rSmall = 6.dp.toPx()
            val rTiny = 3.dp.toPx()
            var row = 0
            var y = step * 0.45f
            while (y < size.height + step) {
                var col = 0
                var x = if (row % 2 == 0) step * 0.45f else step * 0.95f
                while (x < size.width + step) {
                    when ((row + col) % 4) {
                        0 -> drawCircle(
                            color = ink,
                            radius = rSmall,
                            center = Offset(x, y),
                            style = Stroke(width = strokeWidth)
                        )
                        1 -> drawRect(
                            color = ink,
                            topLeft = Offset(x - rSmall, y - rTiny * 1.4f),
                            size = androidx.compose.ui.geometry.Size(rSmall * 2f, rTiny * 2.8f),
                            style = Stroke(width = strokeWidth)
                        )
                        2 -> {
                            drawLine(
                                color = ink,
                                start = Offset(x - rSmall, y),
                                end = Offset(x + rSmall, y),
                                strokeWidth = strokeWidth
                            )
                            drawLine(
                                color = ink,
                                start = Offset(x, y - rSmall),
                                end = Offset(x, y + rSmall),
                                strokeWidth = strokeWidth
                            )
                        }
                        else -> drawCircle(
                            color = ink,
                            radius = rTiny,
                            center = Offset(x, y)
                        )
                    }
                    x += step
                    col++
                }
                y += step
                row++
            }
        }
    }
}

/**
 * Renders the outgoing delivery status indicator according to [style].
 * Used both inside message bubbles and inside the Settings live preview.
 */
@Composable
internal fun DeliveryIndicator(
    rawStatus: String,
    deliveryReports: Boolean,
    style: DeliveryIndicatorStyle,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val status = MessageDetails.status(rawStatus)
    val effectiveMeta = MessageDetails.meta(rawStatus, deliveryReports)
    val isDelivered = effectiveMeta == MessageDetails.Meta.DELIVERED
    val isSending = status == MessageDetails.Status.SENDING
    val isFailed = status == MessageDetails.Status.FAILED
    val isSaved = status == MessageDetails.Status.SAVED

    val labelText = when {
        isSaved -> stringResource(R.string.message_status_saved)
        isFailed -> stringResource(R.string.message_status_failed)
        isSending -> stringResource(R.string.message_status_sending)
        isDelivered -> stringResource(R.string.status_delivered)
        else -> stringResource(R.string.message_status_sent)
    }

    val iconTint = when {
        isFailed -> cs.error
        style == DeliveryIndicatorStyle.COLORED_CHECKS && isDelivered -> cs.waCheckDelivered
        style == DeliveryIndicatorStyle.DOTS && isDelivered -> cs.waCheckDelivered
        style == DeliveryIndicatorStyle.ENVELOPE && isDelivered -> cs.waCheckDelivered
        else -> textColor
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        when (style) {
            DeliveryIndicatorStyle.TEXT -> {
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = if (isFailed) cs.error else textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            DeliveryIndicatorStyle.CHECKS, DeliveryIndicatorStyle.COLORED_CHECKS -> {
                when {
                    isFailed -> Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = labelText,
                        tint = cs.error,
                        modifier = Modifier.size(14.dp)
                    )
                    isSending -> Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = labelText,
                        tint = textColor,
                        modifier = Modifier.size(13.dp)
                    )
                    isDelivered -> Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = labelText,
                        tint = iconTint,
                        modifier = Modifier.size(15.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = labelText,
                        tint = iconTint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            DeliveryIndicatorStyle.TEXT_AND_CHECKS -> {
                when {
                    isFailed -> Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = cs.error,
                        modifier = Modifier.size(13.dp)
                    )
                    isSending -> Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(12.dp)
                    )
                    isDelivered -> Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = cs.waCheckDelivered,
                        modifier = Modifier.size(14.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = if (isFailed) cs.error else textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            DeliveryIndicatorStyle.DOTS -> {
                when {
                    isFailed -> Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(cs.error)
                    )
                    isSending -> Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, textColor.copy(alpha = 0.6f), CircleShape)
                    )
                    isDelivered -> Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(iconTint)
                    )
                    else -> Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, textColor, CircleShape)
                    )
                }
            }
            DeliveryIndicatorStyle.ENVELOPE -> {
                when {
                    isFailed -> Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = labelText,
                        tint = cs.error,
                        modifier = Modifier.size(14.dp)
                    )
                    isSending -> Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = labelText,
                        tint = textColor,
                        modifier = Modifier.size(13.dp)
                    )
                    isDelivered -> Icon(
                        imageVector = Icons.Outlined.Drafts,
                        contentDescription = labelText,
                        tint = iconTint,
                        modifier = Modifier.size(14.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = labelText,
                        tint = textColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Inline expandable details panel revealed directly underneath a message when tapped.
 * Shows both send date/time/status and receive/delivery date/time/status.
 */
@Composable
internal fun ExpandableMessageDetailsCard(
    msg: Message,
    visible: Boolean,
    deliveryReports: Boolean,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val is24Hour = is24HourFormat(context)
    val calendar = SettingsStore.calendarSystemOf(context)

    val sentTime = MessageDetails.sentTimestamp(msg)
    val deliveredTime = MessageDetails.deliveredAt(msg)
    val status = MessageDetails.status(msg.status)

    val sendStatusText = when {
        status == MessageDetails.Status.SAVED -> stringResource(R.string.message_status_saved)
        status == MessageDetails.Status.FAILED -> stringResource(R.string.message_status_failed)
        status == MessageDetails.Status.SENDING -> stringResource(R.string.message_status_sending)
        msg.isMe -> stringResource(R.string.message_status_sent)
        else -> stringResource(R.string.message_status_sent)
    }

    val receiveOrDeliveryLabel = if (msg.isMe) {
        stringResource(R.string.message_detail_delivery_row)
    } else {
        stringResource(R.string.message_detail_receive_row)
    }

    val receiveOrDeliveryStatus = if (msg.isMe) {
        when {
            status == MessageDetails.Status.SAVED -> stringResource(R.string.message_status_saved)
            status == MessageDetails.Status.FAILED -> stringResource(R.string.message_status_failed)
            status == MessageDetails.Status.SENDING -> stringResource(R.string.message_status_sending)
            status == MessageDetails.Status.DELIVERED -> stringResource(R.string.message_status_delivered)
            !deliveryReports -> stringResource(R.string.message_detail_reports_off)
            else -> stringResource(R.string.message_detail_pending_delivery)
        }
    } else {
        stringResource(R.string.message_status_received)
    }

    val receiveOrDeliveryTimeText = if (msg.isMe) {
        when {
            deliveredTime != null -> formatDateTime(deliveredTime, DateStyle.DayWithYear, is24Hour, calendar).inAppNumerals()
            status == MessageDetails.Status.DELIVERED -> stringResource(R.string.message_detail_time_unavailable)
            else -> "—"
        }
    } else {
        formatDateTime(msg.timestamp, DateStyle.DayWithYear, is24Hour, calendar).inAppNumerals()
    }

    val sendTimeText = if (sentTime != null) {
        formatDateTime(sentTime, DateStyle.DayWithYear, is24Hour, calendar).inAppNumerals()
    } else {
        stringResource(R.string.message_detail_time_unavailable)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            color = cs.surfaceContainerHigh.copy(alpha = 0.94f),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 1.dp,
            modifier = Modifier
                .padding(top = 4.dp, bottom = 4.dp)
                .widthIn(min = 210.dp, max = 300.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InlineDetailLine(
                    title = stringResource(R.string.message_detail_send_row),
                    dateTime = sendTimeText,
                    status = sendStatusText,
                    statusColor = if (status == MessageDetails.Status.FAILED) cs.error else cs.primary
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                InlineDetailLine(
                    title = receiveOrDeliveryLabel,
                    dateTime = receiveOrDeliveryTimeText,
                    status = receiveOrDeliveryStatus,
                    statusColor = when {
                        status == MessageDetails.Status.FAILED && msg.isMe -> cs.error
                        status == MessageDetails.Status.DELIVERED && msg.isMe -> cs.waCheckDelivered
                        !msg.isMe -> cs.primary
                        else -> cs.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
internal fun InlineDetailLine(
    title: String,
    dateTime: String,
    status: String,
    statusColor: Color
) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = cs.onSurfaceVariant
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = statusColor
            )
        }
        Text(
            text = dateTime,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurface
        )
    }
}

/** Label resource for each [DeliveryIndicatorStyle] option. */
internal fun DeliveryIndicatorStyle.labelRes(): Int = when (this) {
    DeliveryIndicatorStyle.TEXT -> R.string.delivery_style_text
    DeliveryIndicatorStyle.CHECKS -> R.string.delivery_style_checks
    DeliveryIndicatorStyle.COLORED_CHECKS -> R.string.delivery_style_colored_checks
    DeliveryIndicatorStyle.TEXT_AND_CHECKS -> R.string.delivery_style_text_and_checks
    DeliveryIndicatorStyle.DOTS -> R.string.delivery_style_dots
    DeliveryIndicatorStyle.ENVELOPE -> R.string.delivery_style_envelope
}

/** Settings dialog to choose the delivery indicator style with live sent/delivered previews. */
@Composable
internal fun DeliveryIndicatorPickerDialog(
    current: DeliveryIndicatorStyle,
    onPick: (DeliveryIndicatorStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_delivery_style_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DeliveryIndicatorStyle.entries.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .selectable(
                                selected = current == option,
                                onClick = { onPick(option) }
                            )
                            .heightIn(min = A11y.MIN_TOUCH_DP.dp)
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        RadioButton(selected = current == option, onClick = null)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        ) {
                            Text(
                                text = stringResource(option.labelRes()),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = cs.waOutgoingBubble,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "10:30",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = cs.waCheckMuted
                                        )
                                        DeliveryIndicator(
                                            rawStatus = "sent",
                                            deliveryReports = true,
                                            style = option,
                                            textColor = cs.waCheckMuted
                                        )
                                    }
                                }
                                Surface(
                                    color = cs.waOutgoingBubble,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "10:31",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = cs.waCheckMuted
                                        )
                                        DeliveryIndicator(
                                            rawStatus = "delivered",
                                            deliveryReports = true,
                                            style = option,
                                            textColor = cs.waCheckMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_close))
            }
        }
    )
}
