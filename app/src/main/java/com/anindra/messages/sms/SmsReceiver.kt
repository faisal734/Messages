package com.anindra.messages.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.anindra.messages.data.KeywordFilter
import com.anindra.messages.data.MessageBody
import com.anindra.messages.data.ReactionFallback
import com.anindra.messages.data.Repository
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Stores incoming SMS into the local database and posts a notification. */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION &&
            intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val pendingResult = goAsync()
        val wakeLock = ReceiverWakeLock.acquire(context, "sms-incoming")
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                processIncoming(context, intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process incoming SMS broadcast action=${intent.action}", e)
            } finally {
                wakeLock.safeRelease()
                pendingResult.finish()
            }
        }
    }

    private suspend fun processIncoming(context: Context, intent: Intent) {
        val repo = (context.applicationContext as com.anindra.messages.MessagesApplication).repository

        // As default handler the framework expects US to persist the SMS into the
        // system provider; check both sources of truth since getDefaultSmsPackage
        // can lag behind an updated role.
        val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)
        val isDefaultHandler = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName ||
            roleManager?.isRoleHeld(android.app.role.RoleManager.ROLE_SMS) == true

        // A long SMS arrives as one broadcast holding every multipart PDU;
        // segments of the same sender must be joined or each shows up as its
        // own message + notification. Preserve messages whose body is empty
        // (rather than null) so valid blank SMS PDUs are not dropped silently.
        val rawMsgs = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val droppedWithoutSender = rawMsgs.count { it.originatingAddress.isNullOrBlank() }
        if (droppedWithoutSender > 0) {
            Log.w(TAG, "Ignored $droppedWithoutSender SMS PDU(s) with missing originatingAddress")
        }
        val msgs = rawMsgs.filter { !it.originatingAddress.isNullOrBlank() && it.messageBody != null }
        val subId: Int = run {
            val fromIntent = intent.getIntExtra("subscription", -1)
            if (fromIntent > 0) return@run fromIntent
            val fromExtra = intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", -1)
            if (fromExtra > 0) return@run fromExtra
            val fromPhone = intent.getIntExtra("phone", -1)
            if (fromPhone > 0) return@run fromPhone
            val fromSim = intent.getIntExtra("simId", -1)
            if (fromSim > 0) return@run fromSim
            -1
        }
        for ((address, parts) in msgs.groupBy { it.originatingAddress!! }) {
            try {
                handleSenderMessage(context, repo, isDefaultHandler, address, parts, subId)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to persist incoming SMS from sender", e)
            }
        }
    }

    private suspend fun handleSenderMessage(
        context: Context,
        repo: Repository,
        isDefaultHandler: Boolean,
        address: String,
        parts: List<android.telephony.SmsMessage>,
        subId: Int
    ) {
        val body = MessageBody.normalize(parts.joinToString("") { it.messageBody.orEmpty() })
        val sentAt = parts.first().timestampMillis
        val isBlockedSender = repo.isAddressBlocked(address)
        val isBlockedKeyword = !isBlockedSender &&
            KeywordFilter.route(body, repo.settings.blockedKeywords) == KeywordFilter.Route.TRASH

        // Blocked/spam messages are still stored in the system provider for
        // recoverability when switching apps, but marked read+seen so they do
        // not trigger phantom unread counts in other apps or wearables.
        val sysId = if (isDefaultHandler) {
            insertIntoSystemInbox(
                context, address, body, sentAt, subId,
                markRead = isBlockedSender || isBlockedKeyword
            )
        } else {
            0L
        }

        // Blocked sender: keep the message in the "Spam & blocked" folder
        // (no notification, no sound) instead of dropping it.
        if (isBlockedSender) {
            persistWithRetry("receiveSpamMessage") {
                repo.receiveSpamMessage(address, body, sysId = sysId, subId = subId)
            }
            return
        }

        // Blocked keyword: store it soft-deleted for Spam & blocked and skip
        // the notification/sound. It does not go to Trash.
        if (isBlockedKeyword) {
            persistWithRetry("receiveBlockedMessage") {
                repo.receiveBlockedMessage(address, body, sysId = sysId, subId = subId)
            }
            return
        }

        // A reaction sent by another of our devices arrives as text (#188):
        // apply it to the referenced message instead of storing a bubble.
        ReactionFallback.parse(body)?.let { reaction ->
            val applied = repo.applyIncomingReaction(
                address, reaction.emoji, reaction.snippet, reaction.added
            )
            if (applied) return
        }

        // A thread the user is already looking at is read on arrival: the
        // badge must not climb for a message that is visible on screen, and
        // the notification is redundant with the open chat.
        val inForeground = ForegroundTracker.isAppInForeground
        val threadOpen = ForegroundTracker.isConversationOpen(address)
        val counts = NotificationPolicy.countsAsUnread(inForeground, threadOpen)
        val convoId = persistWithRetry("receiveMessage") {
            repo.receiveMessage(
                address,
                body,
                sysId,
                subId,
                markUnread = counts,
                sentAt = sentAt
            )
        } ?: return
        // A code moves the thread to the OTP tab: the category was decided
        // from the message that opened the thread, and a bank's OTPs arrive
        // in the same thread as its debits.
        if (OtpNotificationPolicy.carriesCode(body)) {
            repo.promoteToOtpCategory(convoId, address, body)
        }
        if (NotificationPolicy.skipForOpenThread(inForeground, threadOpen)) return
        // Posted on the chat the message was just filed into, not on a fresh
        // lookup of the sender: a group started from that chat carries the
        // same number, and resolving it again posted the group's record for
        // a private text (#524).
        NotificationHelper.show(context, address, body, conversationId = convoId)
    }

    private fun insertIntoSystemInbox(
        context: Context,
        address: String,
        body: String,
        sentAt: Long,
        subId: Int,
        markRead: Boolean = false
    ): Long {
        return try {
            val values = android.content.ContentValues().apply {
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, body)
                put(Telephony.Sms.DATE, System.currentTimeMillis())
                put(Telephony.Sms.DATE_SENT, sentAt)
                put(Telephony.Sms.READ, if (markRead) 1 else 0)
                put(Telephony.Sms.SEEN, if (markRead) 1 else 0)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
                if (subId > 0) put(Telephony.Sms.SUBSCRIPTION_ID, subId)
            }
            context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
                ?.lastPathSegment?.toLongOrNull() ?: 0L
        } catch (e: Exception) {
            Log.e(TAG, "System SMS inbox insert failed; message will still be stored locally", e)
            0L
        }
    }

    private fun persistWithRetry(label: String, action: () -> Long): Long? {
        return try {
            action()
        } catch (first: Exception) {
            Log.w(TAG, "$label failed on first attempt, retrying once", first)
            try {
                action()
            } catch (second: Exception) {
                Log.e(TAG, "$label failed after retry", second)
                null
            }
        }
    }

    private companion object {
        const val TAG = "SmsReceiver"
    }
}
