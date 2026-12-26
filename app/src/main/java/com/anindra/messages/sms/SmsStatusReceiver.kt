package com.anindra.messages.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.anindra.messages.MessagesApplication
import com.anindra.messages.data.Repository
import com.anindra.messages.mms.transport.SystemMmsTransport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

/** Confirms SMS/MMS delivery results and updates the stored message row. */
class SmsStatusReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val messageId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1L)
        val sendToken = intent.getLongExtra(EXTRA_SEND_TOKEN, 0L)
        val action = intent.action
        // getResultCode() is only valid on the receiver thread; snapshot before goAsync().
        val resultCodeSnapshot = resultCode
        MmsTrace.i(
            "MmsSend",
            "receiver fired action=$action messageId=$messageId code=$resultCodeSnapshot " +
                "trId=${intent.getStringExtra(SystemMmsTransport.EXTRA_TRANSACTION_ID)}"
        )

        val app = context.applicationContext as MessagesApplication
        val repo = app.repository
        val pending = goAsync()
        val wakeLock = ReceiverWakeLock.acquire(context, "sms-status")
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when {
                    action == SystemMmsTransport.ACTION_SEND_SENT -> mms(
                        repo, context, intent, resultCodeSnapshot
                    )
                    action == ACTION_SMS_TIMEOUT -> {
                        val outcome = SmsSendTracker.markTimedOut(context, messageId, sendToken)
                        if (outcome == SmsSendTracker.Outcome.FAILED) {
                            fail(repo, context, messageId, SendFailureReason.TIMEOUT)
                        }
                    }
                    action == ACTION_SMS_DELIVERED -> {
                        val outcome = SmsSendTracker.recordDelivered(
                            context, messageId, sendToken, resultCodeSnapshot == Activity.RESULT_OK
                        )
                        if (outcome == SmsSendTracker.Outcome.ALL_OK) {
                            delivered(repo, context, messageId)
                        }
                    }
                    action == ACTION_SMS_SENT -> {
                        val outcome = SmsSendTracker.recordSent(
                            context, messageId, sendToken, resultCodeSnapshot == Activity.RESULT_OK
                        )
                        when (outcome) {
                            SmsSendTracker.Outcome.ALL_OK -> {
                                SmsSendTracker.cancelTimeout(context, messageId, sendToken)
                                sent(repo, context, messageId)
                            }
                            SmsSendTracker.Outcome.FAILED -> {
                                SmsSendTracker.cancelTimeout(context, messageId, sendToken)
                                val errorCode = intent.getIntExtra("errorCode", -1)
                                val detail = if (errorCode >= 0) "errorCode=$errorCode" else ""
                                fail(
                                    repo, context, messageId,
                                    SendFailureReason.fromSmsResultCode(resultCodeSnapshot),
                                    detail
                                )
                            }
                            else -> Unit
                        }
                    }
                    else -> Unit
                }
            } finally {
                wakeLock.safeRelease()
                pending.finish()
            }
        }
    }

    /**
     * MMS result: move the provider outbox row to Sent/Failed and drop the
     * composed PDU file. The app row is updated by status alone — unlike SMS an
     * MMS must never be mirrored into the SMS sent box (#91).
     */
    private suspend fun mms(
        repo: Repository,
        context: Context,
        intent: Intent,
        resultCode: Int
    ) {
        val ok = resultCode == Activity.RESULT_OK
        val transactionId = intent.getStringExtra(SystemMmsTransport.EXTRA_TRANSACTION_ID)
        val httpStatus = intent.getIntExtra(android.telephony.SmsManager.EXTRA_MMS_HTTP_STATUS, 0)
        MmsTrace.i("MmsSend", "MMS send finished: code=$resultCode httpStatus=$httpStatus trId=$transactionId")
        intent.getStringExtra(SystemMmsTransport.EXTRA_LOCATION)
            ?.let { File(context.cacheDir, File(it).name).delete() }
        if (transactionId == null) {
            MmsTrace.w("MmsSend", "MMS result carried no transaction id; row not settled")
            return
        }
        MmsPendingSends.rowOf(context, transactionId)?.let { row ->
            runCatching {
                context.contentResolver.update(
                    row,
                    ContentValues().apply {
                        put(
                            Telephony.Mms.MESSAGE_BOX,
                            if (ok) Telephony.Mms.MESSAGE_BOX_SENT
                            else Telephony.Mms.MESSAGE_BOX_FAILED
                        )
                    }, null, null
                )
            }.onFailure { MmsTrace.w("MmsSend", "could not move provider row to its final box", it) }
        } ?: MmsTrace.w("MmsSend", "no provider row for trId=$transactionId")
        val messageId = MmsPendingSends.take(context, transactionId) ?: return
        MmsTrace.i("MmsSend", "MMS result applied id=$messageId ok=$ok")
        if (ok) {
            SmsSendTracker.clearFailureReason(context, messageId)
            repo.markMessageStatusSuspend(messageId, "sent")
            if (repo.settings.soundsEnabled) NotificationHelper.playSentSound(context, "mms")
        } else {
            val detail = if (httpStatus > 0) "HTTP $httpStatus" else ""
            fail(repo, context, messageId, SendFailureReason.MMS_FAILED, detail)
        }
    }

    private suspend fun sent(repo: Repository, context: Context, messageId: Long) {
        // Guard against overwriting a row that was already marked failed by another part.
        val existing = repo.messageByIdSuspend(messageId) ?: return
        if (existing.status == "failed" || existing.status == "delivered") return
        SmsSendTracker.clearFailureReason(context, messageId)
        repo.markMessageStatusSuspend(messageId, "sent")
        if (repo.settings.soundsEnabled) NotificationHelper.playSentSound(context)
        if (existing.mediaType == "text" &&
            existing.transport != com.anindra.messages.data.MmsSupport.TRANSPORT_MMS
        ) {
            val convo = repo.conversationByIdSuspend(existing.conversationId) ?: return
            repo.writeSentToSystem(convo.address, existing.body, existing.subId, messageId)
        }
    }

    private suspend fun delivered(repo: Repository, context: Context, messageId: Long) {
        val existing = repo.messageByIdSuspend(messageId) ?: return
        if (existing.status == "failed") return
        SmsSendTracker.clearFailureReason(context, messageId)
        repo.markMessageStatusSuspend(messageId, "delivered")
        val convo = repo.conversationByIdSuspend(existing.conversationId) ?: return
        NotificationHelper.showDelivered(context, convo.address, messageId)
    }

    private suspend fun fail(
        repo: Repository,
        context: Context,
        messageId: Long,
        reason: SendFailureReason,
        detail: String = ""
    ) {
        SmsSendTracker.recordFailureReason(context, messageId, reason, detail)
        repo.markMessageStatusSuspend(messageId, "failed")
        val msg = repo.messageByIdSuspend(messageId) ?: return
        val convo = repo.conversationByIdSuspend(msg.conversationId) ?: return
        if (msg.mediaType == "text" &&
            msg.transport != com.anindra.messages.data.MmsSupport.TRANSPORT_MMS
        ) {
            repo.writeFailedToSystem(convo.address, msg.body, msg.subId, messageId)
        }
        NotificationHelper.showSendFailed(context, convo.address, messageId, reason)
    }

    companion object {
        const val ACTION_SMS_SENT = "com.anindra.messages.SMS_SENT"
        const val ACTION_SMS_DELIVERED = "com.anindra.messages.SMS_DELIVERED"
        const val ACTION_SMS_TIMEOUT = "com.anindra.messages.SMS_TIMEOUT"
        const val EXTRA_MESSAGE_ID = "mid"
        const val EXTRA_SEND_TOKEN = "send_token"
        const val EXTRA_PART_INDEX = "part_idx"
    }
}
