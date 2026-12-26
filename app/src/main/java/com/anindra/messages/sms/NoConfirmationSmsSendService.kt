package com.anindra.messages.sms

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.telephony.TelephonyManager
import android.util.Log
import com.anindra.messages.MessagesApplication
import com.anindra.messages.data.AddressIdentity
import java.net.URLDecoder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Sends a quick-reply SMS requested by the Phone app when rejecting an incoming call. */
class NoConfirmationSmsSendService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val parsed = parseRespondViaMessage(
            action = intent?.action,
            dataString = intent?.dataString,
            extraText = intent?.getStringExtra(Intent.EXTRA_TEXT)
        )
        if (parsed == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val subId = intent?.getIntExtra("subscription_id", -1)
            ?.takeIf { it > 0 }
            ?: intent?.getIntExtra(TelephonyManager.EXTRA_SUBSCRIPTION_ID, -1)
                ?.takeIf { it > 0 }
            ?: (applicationContext as MessagesApplication).repository.settings.simSubscriptionId

        val wakeLock = ReceiverWakeLock.acquire(applicationContext, "respond-via-message")
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repo = (applicationContext as MessagesApplication).repository
                val address = parsed.recipients.first()
                val convoId = repo.getOrCreateConversationBlocking(address)
                val stored = repo.sendText(convoId, parsed.body, subId) ?: return@launch
                val handedOff = SmsSender.sendToRecipients(
                    applicationContext,
                    stored.id,
                    parsed.recipients,
                    parsed.body,
                    subId,
                    repo.settings.deliveryReportsEnabled
                )
                if (!handedOff) {
                    val reason = SmsSendTracker.failureReasonOf(applicationContext, stored.id)
                        ?: SendFailureReason.GENERIC
                    repo.markMessageStatusSuspend(stored.id, "failed")
                    repo.writeFailedToSystem(address, parsed.body, subId, stored.id)
                    NotificationHelper.showSendFailed(applicationContext, address, stored.id, reason)
                }
            } catch (e: Exception) {
                Log.e(TAG, "RESPOND_VIA_MESSAGE send failed", e)
            } finally {
                wakeLock.safeRelease()
                stopSelf(startId)
            }
        }
        return START_NOT_STICKY
    }

    internal data class RespondRequest(
        val recipients: List<String>,
        val body: String
    )

    companion object {
        private const val TAG = "NoConfirmSmsService"
        private val SUPPORTED_SCHEMES = setOf("sms", "smsto", "mms", "mmsto")

        /** Pure JVM parser for ACTION_RESPOND_VIA_MESSAGE intents. */
        internal fun parseRespondViaMessage(
            action: String?,
            dataString: String?,
            extraText: String?
        ): RespondRequest? {
            if (action != TelephonyManager.ACTION_RESPOND_VIA_MESSAGE) return null
            val body = extraText?.takeIf { it.isNotBlank() } ?: return null
            val rawUri = dataString?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            val colon = rawUri.indexOf(':')
            if (colon <= 0) return null
            val scheme = rawUri.substring(0, colon).lowercase()
            if (scheme !in SUPPORTED_SCHEMES) return null
            val ssp = rawUri.substring(colon + 1)
                .substringBefore('?')
                .substringBefore('#')
                .trimStart('/')
            val decoded = runCatching {
                URLDecoder.decode(ssp.replace("+", "%2B"), Charsets.UTF_8.name())
            }.getOrDefault(ssp)
            val recipients = decoded.split(';', ',')
                .map { it.trim() }
                .filter { it.isNotEmpty() && AddressIdentity.isReplyable(it) }
                .distinct()
            if (recipients.isEmpty()) return null
            return RespondRequest(recipients = recipients, body = body)
        }
    }
}
