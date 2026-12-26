package com.anindra.messages.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationManagerCompat
import com.anindra.messages.MessagesApplication
import com.anindra.messages.data.MmsSupport
import com.anindra.messages.ui.isPhoneNumber
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Handles the "Retry" action button directly from a send-failed notification. */
class SmsRetryReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_RETRY_SEND) return
        val messageId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1L)
        if (messageId <= 0L) return
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)

        val pending = goAsync()
        val wakeLock = ReceiverWakeLock.acquire(context, "sms-retry")
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (notifId >= 0) {
                    runCatching { NotificationManagerCompat.from(context).cancel("failed", notifId) }
                }
                val app = context.applicationContext as MessagesApplication
                val repo = app.repository
                val msg = repo.messageByIdSuspend(messageId) ?: return@launch
                if (!msg.isMe) return@launch
                val convo = repo.conversationByIdSuspend(msg.conversationId) ?: return@launch
                if (!isPhoneNumber(convo.address)) return@launch

                SmsSendTracker.cancelCurrentTimeout(context, messageId)
                SmsSendTracker.clearFailureReason(context, messageId)
                repo.markMessageStatusSuspend(messageId, "sending")

                val subId = msg.subId.takeIf { it > 0 } ?: repo.settings.simSubscriptionId
                val recipients = repo.conversationRecipients(msg.conversationId)
                    .filter { isPhoneNumber(it) }
                    .ifEmpty { listOf(convo.address) }

                val handedOff = when {
                    msg.mediaType == "text" && msg.transport == MmsSupport.TRANSPORT_MMS &&
                        recipients.size > 1 -> SmsSender.sendMms(
                        context, listOf(messageId), recipients, emptyList(), subId, msg.body
                    )
                    msg.mediaType != "text" && msg.mediaUri.isNotBlank() -> {
                        val album = if (msg.sysId > 0) repo.messagesBySysId(msg.sysId) else emptyList()
                        val rows = album.filter { it.mediaUri.isNotBlank() }.ifEmpty { listOf(msg) }
                        SmsSender.sendMms(
                            context, rows.map { it.id }, recipients,
                            rows.map { Uri.parse(it.mediaUri) }, subId,
                            rows.firstOrNull { it.body.isNotBlank() }?.body.orEmpty(),
                            rows.map { MmsSupport.outgoingMime(it.mediaType) }
                        )
                    }
                    else -> SmsSender.sendToRecipients(
                        context, messageId, recipients, msg.body,
                        subId, repo.settings.deliveryReportsEnabled
                    )
                }

                if (!handedOff) {
                    val reason = SmsSendTracker.failureReasonOf(context, messageId)
                        ?: if (msg.transport == MmsSupport.TRANSPORT_MMS || msg.mediaType != "text") {
                            SendFailureReason.MMS_FAILED
                        } else {
                            SendFailureReason.GENERIC
                        }
                    repo.markMessageStatusSuspend(messageId, "failed")
                    if (msg.mediaType == "text" && msg.transport != MmsSupport.TRANSPORT_MMS) {
                        repo.writeFailedToSystem(convo.address, msg.body, subId, messageId)
                    }
                    NotificationHelper.showSendFailed(context, convo.address, messageId, reason)
                }
            } finally {
                wakeLock.safeRelease()
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_RETRY_SEND = "com.anindra.messages.ACTION_RETRY_SEND"
        const val EXTRA_MESSAGE_ID = "retry_mid"
        const val EXTRA_NOTIF_ID = "retry_notif_id"
    }
}
