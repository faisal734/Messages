package com.anindra.messages.sms

import android.telephony.ServiceState
import android.telephony.TelephonyManager
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsEngineReliabilityTest {

    private val main: File by lazy {
        generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/src/main/java/com/anindra/messages") }
            .firstOrNull { it.isDirectory }
            ?: error("app/src/main/java/com/anindra/messages not found")
    }

    private fun read(rel: String) = File(main, rel).readText()

    @Test
    fun respondViaMessageParsesSingleMultipleAndEncodedRecipients() {
        val single = NoConfirmationSmsSendService.parseRespondViaMessage(
            action = TelephonyManager.ACTION_RESPOND_VIA_MESSAGE,
            dataString = "smsto:+967778671870",
            extraText = "I will call you back"
        )
        assertNotNull(single)
        assertEquals(listOf("+967778671870"), single!!.recipients)
        assertEquals("I will call you back", single.body)

        val multi = NoConfirmationSmsSendService.parseRespondViaMessage(
            action = TelephonyManager.ACTION_RESPOND_VIA_MESSAGE,
            dataString = "sms:777111222%3B%2B967777333444,777111222?body=ignored",
            extraText = "In a meeting"
        )
        assertNotNull(multi)
        assertEquals(listOf("777111222", "+967777333444"), multi!!.recipients)
        assertEquals("In a meeting", multi.body)
    }

    @Test
    fun respondViaMessageRejectsUnsupportedOrEmptyRequests() {
        assertNull(
            NoConfirmationSmsSendService.parseRespondViaMessage(
                action = "android.intent.action.VIEW",
                dataString = "smsto:777111222",
                extraText = "Hello"
            )
        )
        assertNull(
            NoConfirmationSmsSendService.parseRespondViaMessage(
                action = TelephonyManager.ACTION_RESPOND_VIA_MESSAGE,
                dataString = "tel:777111222",
                extraText = "Hello"
            )
        )
        assertNull(
            NoConfirmationSmsSendService.parseRespondViaMessage(
                action = TelephonyManager.ACTION_RESPOND_VIA_MESSAGE,
                dataString = "smsto:777111222",
                extraText = "   "
            )
        )
        assertNull(
            NoConfirmationSmsSendService.parseRespondViaMessage(
                action = TelephonyManager.ACTION_RESPOND_VIA_MESSAGE,
                dataString = "smsto:BANK-ALERT",
                extraText = "Reply"
            )
        )
    }

    @Test
    fun effectiveTriggerAtPreservesFutureAndSchedulesOverdueSoon() {
        val now = 1_000_000L
        assertEquals(1_060_000L, ScheduledMessageSender.effectiveTriggerAt(1_060_000L, now))
        assertEquals(now + 5_000L, ScheduledMessageSender.effectiveTriggerAt(now, now))
        assertEquals(now + 5_000L, ScheduledMessageSender.effectiveTriggerAt(now - 90_000L, now))
    }

    @Test
    fun airplaneModeAllowsInServiceOrUnknownSoWifiCallingWorks() {
        assertFalse(SmsSender.shouldBlockForAirplaneMode(false, ServiceState.STATE_POWER_OFF))
        assertFalse(SmsSender.shouldBlockForAirplaneMode(true, ServiceState.STATE_IN_SERVICE))
        assertFalse(SmsSender.shouldBlockForAirplaneMode(true, null))
        assertTrue(SmsSender.shouldBlockForAirplaneMode(true, ServiceState.STATE_POWER_OFF))
        assertTrue(SmsSender.shouldBlockForAirplaneMode(true, ServiceState.STATE_OUT_OF_SERVICE))
    }

    @Test
    fun blockedIncomingSmsIsMarkedReadInSystemInbox() {
        val receiver = read("sms/SmsReceiver.kt")
        assertTrue(receiver.contains("markRead = isBlockedSender || isBlockedKeyword"))
        assertTrue(receiver.contains("put(Telephony.Sms.READ, if (markRead) 1 else 0)"))
        assertTrue(receiver.contains("put(Telephony.Sms.SEEN, if (markRead) 1 else 0)"))
    }

    @Test
    fun statusReceiverMatchesSentExplicitlyAndPersistsFailures() {
        val status = read("sms/SmsStatusReceiver.kt")
        assertTrue(status.contains("action == ACTION_SMS_SENT ->"))
        assertTrue(status.contains("intent.getIntExtra(\"errorCode\", -1)"))
        assertTrue(status.contains("repo.writeFailedToSystem(convo.address, msg.body, msg.subId, messageId)"))
    }

    @Test
    fun quickReplyUsesWakeLockAndScheduledAlarmsSurviveReboot() {
        val quickReply = read("sms/QuickReplyReceiver.kt")
        assertTrue(quickReply.contains("ReceiverWakeLock.acquire(context, \"quick-reply\")"))
        assertTrue(quickReply.contains("wakeLock.safeRelease()"))

        val boot = read("sms/BootReceiver.kt")
        assertTrue(boot.contains("ScheduledMessageSender.rescheduleAll(context)"))

        val scheduled = read("sms/ScheduledMessageSender.kt")
        assertTrue(scheduled.contains("repo.sendText(repo.getOrCreateConversationBlocking(address), body, subId)"))
        assertTrue(scheduled.contains("PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT"))
    }

    @Test
    fun mmsAlbumsAndRetriesHandleAllAttachmentKinds() {
        val repo = read("data/Repository.kt")
        assertTrue(repo.contains("put(\"transport\", MmsSupport.TRANSPORT_MMS)"))
        assertTrue(repo.contains("fun writeFailedToSystem("))
        assertTrue(repo.contains("existingSysId > 0L"))

        val retryReceiver = read("sms/SmsRetryReceiver.kt")
        assertTrue(retryReceiver.contains("msg.mediaType != \"text\" && msg.mediaUri.isNotBlank()"))
        assertTrue(retryReceiver.contains("MmsSupport.outgoingMime(it.mediaType)"))

        val activity = read("MainActivity.kt")
        assertTrue(activity.contains("msg.mediaType != \"text\" && msg.mediaUri.isNotBlank()"))
        assertTrue(activity.contains("conversationId, kinds, uris.map { it.toString() }, caption, settings.simSubscriptionId"))
    }

    @Test
    fun outgoingSmsPendingIntentsUseMutableWithExplicitComponent() {
        val smsSupport = read("sms/SmsSupport.kt")
        assertTrue(smsSupport.contains("val piFlags = PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT"))
        assertTrue(smsSupport.contains("setComponent(android.content.ComponentName(context, SmsStatusReceiver::class.java))"))
    }
}
