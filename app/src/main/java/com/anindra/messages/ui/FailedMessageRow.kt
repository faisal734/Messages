package com.anindra.messages.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.sms.SendFailureReason
import com.anindra.messages.sms.SmsSendTracker

/**
 * Displays an honest send-failure badge with the real Android error reason
 * (or network timeout) and a one-tap Retry control directly beneath the bubble.
 */
@Composable
internal fun FailedMessageRow(
    messageId: Long,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    overrideReason: SendFailureReason? = null,
    overrideDetail: String = ""
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val reason = overrideReason ?: remember(messageId) {
        SmsSendTracker.failureReasonOf(context, messageId) ?: SendFailureReason.GENERIC
    }
    val detail = overrideDetail.ifBlank {
        remember(messageId) { SmsSendTracker.failureDetailOf(context, messageId) }
    }
    val baseReason = stringResource(reason.messageRes())
    val fullReason = if (detail.isNotBlank()) "$baseReason ($detail)" else baseReason

    Row(
        modifier = modifier.padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = cs.errorContainer,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(0.5.dp, cs.error.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = stringResource(R.string.send_fail_title),
                    tint = cs.onErrorContainer,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.send_fail_inline, fullReason),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = cs.onErrorContainer
                )
            }
        }
        Surface(
            color = cs.error,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = onRetry)
                .testTag("retry_send_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.send_fail_retry_action),
                    tint = cs.onError,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.send_fail_retry_action),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onError
                )
            }
        }
    }
}
