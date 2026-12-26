package com.anindra.messages.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import com.anindra.messages.MessagesApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class QuickReplyReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val address = intent.getStringExtra(EXTRA_ADDRESS) ?: return
        val from = intent.getStringExtra(EXTRA_FROM) ?: address
        if (!com.anindra.messages.data.AddressIdentity.isReplyable(address)) return
        val replyText = extractReplyText(intent)?.takeIf { it.isNotBlank() } ?: return
        // NotificationHelper passes the exact id it posted under; the hashCode
        // fallback covers stale intents from before the id scheme changed
        val notificationId = intent.getIntExtra(EXTRA_NOTIF_ID, from.hashCode())

        val pendingResult = goAsync()
        val wakeLock = ReceiverWakeLock.acquire(context, "quick-reply")
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as MessagesApplication
                val repo = app.repository

                val convoId = repo.getOrCreateConversationBlocking(address)
                val subId = repo.settings.simSubscriptionId
                val message = repo.sendText(convoId, replyText, subId)

                if (message != null) {
                    try {
                        NotificationManagerCompat.from(context).cancel(notificationId)
                    } catch (_: SecurityException) {
                    }
                    val handedOff = SmsSender.send(
                        context, message.id, address, replyText, subId,
                        repo.settings.deliveryReportsEnabled
                    )
                    if (!handedOff) {
                        val reason = SmsSendTracker.failureReasonOf(context, message.id)
                            ?: SendFailureReason.GENERIC
                        repo.markMessageStatusSuspend(message.id, "failed")
                        repo.writeFailedToSystem(address, replyText, subId, message.id)
                        NotificationHelper.showSendFailed(context, address, message.id, reason)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Quick reply failed", e)
            } finally {
                wakeLock.safeRelease()
                pendingResult.finish()
            }
        }
    }

    private fun extractReplyText(intent: Intent): String? {
        val results = RemoteInput.getResultsFromIntent(intent)
        return results?.getCharSequence("quick_reply")?.toString()
    }

    companion object {
        private const val TAG = "QuickReplyReceiver"
        const val ACTION_REPLY = "com.anindra.messages.QUICK_REPLY"
        const val EXTRA_ADDRESS = "address"
        const val EXTRA_FROM = "from"
        const val EXTRA_NOTIF_ID = "notif_id"
    }
}
