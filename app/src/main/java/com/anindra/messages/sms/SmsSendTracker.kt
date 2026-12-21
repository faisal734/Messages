package com.anindra.messages.sms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.anindra.messages.data.Repository
import java.util.concurrent.atomic.AtomicInteger

/**
 * Tracks per-part and per-recipient SMS status callbacks, exact failure reasons,
 * and timeout watchdogs so messages are ONLY marked "sent" or "delivered" after
 * real Activity.RESULT_OK confirmation from the radio for EVERY part.
 */
object SmsSendTracker {
    enum class Outcome {
        PENDING,
        ALL_OK,
        FAILED,
        ALREADY_FAILED,
        STALE
    }

    const val SEND_TIMEOUT_MS = 45_000L
    const val STALE_SENDING_MS = 60_000L

    private const val PREFS_NAME = "sms_send_tracker"
    private val seq = AtomicInteger(0)
    private val lock = Any()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun tokenKey(messageId: Long) = "tok_$messageId"
    private fun remKey(messageId: Long) = "rem_$messageId"
    private fun dremKey(messageId: Long) = "drem_$messageId"
    private fun failKey(messageId: Long) = "fail_$messageId"
    private fun reasonKey(messageId: Long) = "rsn_$messageId"
    private fun detailKey(messageId: Long) = "dtl_$messageId"
    private fun startKey(messageId: Long) = "str_$messageId"

    /** Starts tracking a fresh send attempt for [messageId] covering [expectedParts] parts. */
    fun begin(context: Context, messageId: Long, expectedParts: Int, trackDelivery: Boolean): Long {
        val count = expectedParts.coerceAtLeast(1)
        val token = (System.currentTimeMillis() shl 8) or (seq.incrementAndGet() and 0xFF).toLong()
        synchronized(lock) {
            prefs(context).edit()
                .putLong(tokenKey(messageId), token)
                .putInt(remKey(messageId), count)
                .putInt(dremKey(messageId), if (trackDelivery) count else 0)
                .putBoolean(failKey(messageId), false)
                .putLong(startKey(messageId), System.currentTimeMillis())
                .remove(reasonKey(messageId))
                .remove(detailKey(messageId))
                .apply()
        }
        return token
    }

    /** Records the real failure reason and optional diagnostic detail (e.g., HTTP status). */
    fun recordFailureReason(
        context: Context,
        messageId: Long,
        reason: SendFailureReason,
        detail: String = ""
    ) {
        synchronized(lock) {
            val ed = prefs(context).edit()
                .putString(reasonKey(messageId), reason.key)
                .putBoolean(failKey(messageId), true)
                .putInt(remKey(messageId), 0)
                .remove(startKey(messageId))
            if (detail.isNotBlank()) ed.putString(detailKey(messageId), detail)
            else ed.remove(detailKey(messageId))
            ed.apply()
        }
    }

    fun failureReasonOf(context: Context, messageId: Long): SendFailureReason? =
        synchronized(lock) {
            SendFailureReason.fromKey(prefs(context).getString(reasonKey(messageId), null))
        }

    fun failureDetailOf(context: Context, messageId: Long): String =
        synchronized(lock) {
            prefs(context).getString(detailKey(messageId), null).orEmpty()
        }

    fun clearFailureReason(context: Context, messageId: Long) {
        synchronized(lock) {
            prefs(context).edit()
                .remove(reasonKey(messageId))
                .remove(detailKey(messageId))
                .apply()
        }
    }

    /** Computes the next outcome for a sent-callback part. */
    fun recordSent(context: Context, messageId: Long, token: Long, ok: Boolean): Outcome {
        synchronized(lock) {
            val sp = prefs(context)
            val storedToken = sp.getLong(tokenKey(messageId), 0L)
            if (storedToken == 0L) {
                return if (ok) Outcome.ALL_OK else Outcome.FAILED
            }
            if (token != 0L && token != storedToken) return Outcome.STALE
            val alreadyFailed = sp.getBoolean(failKey(messageId), false)
            if (!ok) {
                if (alreadyFailed) return Outcome.ALREADY_FAILED
                sp.edit()
                    .putBoolean(failKey(messageId), true)
                    .putInt(remKey(messageId), 0)
                    .remove(startKey(messageId))
                    .apply()
                return Outcome.FAILED
            }
            if (alreadyFailed) return Outcome.ALREADY_FAILED
            val next = sp.getInt(remKey(messageId), 1) - 1
            return if (next <= 0) {
                val ed = sp.edit()
                    .remove(remKey(messageId))
                    .remove(startKey(messageId))
                    .remove(reasonKey(messageId))
                    .remove(detailKey(messageId))
                if (sp.getInt(dremKey(messageId), 0) <= 0) {
                    ed.remove(failKey(messageId))
                }
                ed.apply()
                Outcome.ALL_OK
            } else {
                sp.edit().putInt(remKey(messageId), next).apply()
                Outcome.PENDING
            }
        }
    }

    /** Computes the next outcome for a delivery-report callback part. */
    fun recordDelivered(context: Context, messageId: Long, token: Long, ok: Boolean): Outcome {
        synchronized(lock) {
            val sp = prefs(context)
            val storedToken = sp.getLong(tokenKey(messageId), 0L)
            if (storedToken == 0L) return if (ok) Outcome.ALL_OK else Outcome.FAILED
            if (token != 0L && token != storedToken) return Outcome.STALE
            if (sp.getBoolean(failKey(messageId), false)) return Outcome.ALREADY_FAILED
            if (!ok) {
                // Missing or failed carrier delivery reports only mean delivery confirmation
                // did not arrive; the SMS itself was already transmitted by the radio.
                sp.edit()
                    .remove(dremKey(messageId))
                    .remove(failKey(messageId))
                    .remove(startKey(messageId))
                    .apply()
                return Outcome.FAILED
            }
            val next = sp.getInt(dremKey(messageId), 1) - 1
            return if (next <= 0) {
                sp.edit()
                    .remove(dremKey(messageId))
                    .remove(failKey(messageId))
                    .remove(startKey(messageId))
                    .remove(reasonKey(messageId))
                    .remove(detailKey(messageId))
                    .apply()
                Outcome.ALL_OK
            } else {
                sp.edit().putInt(dremKey(messageId), next).apply()
                Outcome.PENDING
            }
        }
    }

    /** Marks a send attempt as timed out ONLY if no confirmation has settled it yet. */
    fun markTimedOut(context: Context, messageId: Long, token: Long): Outcome {
        synchronized(lock) {
            val sp = prefs(context)
            val storedToken = sp.getLong(tokenKey(messageId), 0L)
            val remaining = sp.getInt(remKey(messageId), 0)
            val alreadyFailed = sp.getBoolean(failKey(messageId), false)
            if (!shouldTimeout(remaining, alreadyFailed, storedToken, token)) {
                return when {
                    storedToken != 0L && token != storedToken -> Outcome.STALE
                    alreadyFailed -> Outcome.ALREADY_FAILED
                    else -> Outcome.PENDING
                }
            }
            sp.edit()
                .putBoolean(failKey(messageId), true)
                .putInt(remKey(messageId), 0)
                .putString(reasonKey(messageId), SendFailureReason.TIMEOUT.key)
                .remove(startKey(messageId))
                .apply()
            return Outcome.FAILED
        }
    }

    private fun timeoutPendingIntent(context: Context, messageId: Long, token: Long): PendingIntent {
        val intent = Intent(SmsStatusReceiver.ACTION_SMS_TIMEOUT).apply {
            setPackage(context.packageName)
            component = ComponentName(context, SmsStatusReceiver::class.java)
            data = Uri.parse("sms-status://msg/$messageId/tok/$token/timeout")
            putExtra(SmsStatusReceiver.EXTRA_MESSAGE_ID, messageId)
            putExtra(SmsStatusReceiver.EXTRA_SEND_TOKEN, token)
        }
        val reqCode = ((messageId xor token).toInt()) and 0x7FFFFFFF
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    fun scheduleTimeout(context: Context, messageId: Long, token: Long, delayMs: Long = SEND_TIMEOUT_MS) {
        runCatching {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            val pi = timeoutPendingIntent(context, messageId, token)
            val triggerAt = System.currentTimeMillis() + delayMs
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun cancelTimeout(context: Context, messageId: Long, token: Long) {
        if (token == 0L) return
        runCatching {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            am.cancel(timeoutPendingIntent(context, messageId, token))
        }
    }

    fun cancelCurrentTimeout(context: Context, messageId: Long) {
        val storedToken = synchronized(lock) { prefs(context).getLong(tokenKey(messageId), 0L) }
        cancelTimeout(context, messageId, storedToken)
    }

    /**
     * Converts any locally authored messages stuck in "sending" past [maxAgeMs]
     * into honest "failed" (TIMEOUT) rows so nothing stays spinning forever.
     */
    suspend fun expireStaleSending(context: Context, repo: Repository, maxAgeMs: Long = STALE_SENDING_MS) {
        val now = System.currentTimeMillis()
        val stale = repo.sendingMessagesOlderThan(now - maxAgeMs)
        if (stale.isEmpty()) return
        for (msg in stale) {
            val sp = prefs(context)
            val hasTrackedStart = synchronized(lock) { sp.contains(startKey(msg.id)) }
            if (!shouldExpireUntrackedRow(msg.sysId, hasTrackedStart)) {
                // Imported/historical system messages without active send-tracker state
                // were misclassified as 'sending'; heal them quietly instead of failing.
                clearFailureReason(context, msg.id)
                repo.markMessageStatusSuspend(msg.id, "sent")
                continue
            }
            val startedAt = synchronized(lock) { sp.getLong(startKey(msg.id), msg.timestamp) }
            if (now - startedAt < maxAgeMs) continue
            recordFailureReason(context, msg.id, SendFailureReason.TIMEOUT)
            repo.markMessageStatusSuspend(msg.id, "failed")
            val convo = repo.conversationByIdSuspend(msg.conversationId)
            if (convo != null) {
                NotificationHelper.showSendFailed(
                    context, convo.address, msg.id, SendFailureReason.TIMEOUT
                )
            }
        }
    }

    /** Pure JVM decision helper: only fail-expire untracked rows when locally authored (sysId <= 0). */
    fun shouldExpireUntrackedRow(sysId: Long, hasTrackedStart: Boolean): Boolean =
        hasTrackedStart || sysId <= 0L

    /** Pure JVM decision helper for unit tests. */
    fun evaluatePart(remaining: Int, alreadyFailed: Boolean, ok: Boolean): Pair<Outcome, Int> {
        if (!ok) {
            return if (alreadyFailed) Outcome.ALREADY_FAILED to 0
            else Outcome.FAILED to 0
        }
        if (alreadyFailed) return Outcome.ALREADY_FAILED to remaining
        val next = (remaining - 1).coerceAtLeast(0)
        return (if (next == 0) Outcome.ALL_OK else Outcome.PENDING) to next
    }

    /** Pure JVM helper deciding whether a timeout watchdog should fail the send. */
    fun shouldTimeout(
        remaining: Int,
        alreadyFailed: Boolean,
        storedToken: Long,
        expectedToken: Long
    ): Boolean {
        if (storedToken != 0L && expectedToken != storedToken) return false
        if (alreadyFailed) return false
        return remaining > 0
    }
}
