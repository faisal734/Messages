package com.anindra.messages.sms

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DeliveryReportNotificationTest {

    private val main: File by lazy {
        generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/src/main") }
            .firstOrNull { File(it, "java").isDirectory }
            ?: error("app/src/main not found")
    }

    private fun src(rel: String) = File(main, "java/com/anindra/messages/$rel").readText()

    @Test
    fun deliveryReportChannelIsDefinedAndRegistered() {
        val channels = src("sms/NotificationChannels.kt")
        assertTrue(
            "DELIVERY_REPORT channel id must be defined",
            channels.contains("const val DELIVERY_REPORT = \"delivery_report\"")
        )
        assertTrue(
            "delivery report title/desc helpers must point at string resources",
            channels.contains("notification_channel_delivery_report_title") &&
                channels.contains("notification_channel_delivery_report_desc")
        )
        val support = src("sms/SmsSupport.kt")
        assertTrue(
            "ensureChannels must register the delivery report channel",
            support.contains("ensureDeliveryReportChannel(context)")
        )
        assertTrue(
            "delivery report channel must not increment launcher badge",
            Regex("""internal fun ensureDeliveryReportChannel[\s\S]*?setShowBadge\(false\)""")
                .containsMatchIn(support)
        )
    }

    @Test
    fun statusReceiverPostsNotificationWhenSmsIsDelivered() {
        val receiver = src("sms/SmsStatusReceiver.kt")
        assertTrue(
            "ACTION_SMS_DELIVERED must route through SmsSendTracker.recordDelivered into delivered()",
            Regex("""action == ACTION_SMS_DELIVERED ->\s*\{[\s\S]*?SmsSendTracker\.recordDelivered[\s\S]*?delivered\(repo, context, messageId\)""")
                .containsMatchIn(receiver)
        )
        val deliveredFn = receiver.substringAfter("private suspend fun delivered(")
            .substringBefore("\n    private suspend fun ")
        assertTrue(
            "delivered() must mark status delivered before notifying",
            deliveredFn.contains("markMessageStatusSuspend(messageId, \"delivered\")")
        )
        assertTrue(
            "delivered() must call NotificationHelper.showDelivered",
            deliveredFn.contains("NotificationHelper.showDelivered(context, convo.address, messageId)")
        )
    }

    @Test
    fun deliveredNotificationUsesDedicatedTagAndRespectsPrivacyMode() {
        val support = src("sms/SmsSupport.kt")
        val showDelivered = support.substringAfter("fun showDelivered(")
            .substringBefore("internal const val TAG_DELIVERED")
        assertTrue(
            "showDelivered must check canPost",
            showDelivered.contains("if (!canPost(context)) return")
        )
        assertTrue(
            "showDelivered must respect privacyModeEnabled",
            showDelivered.contains("privacyModeEnabled") &&
                showDelivered.contains("R.string.notif_delivered_private") &&
                showDelivered.contains("R.string.notif_delivered_body")
        )
        assertTrue(
            "showDelivered must use the DELIVERY_REPORT channel",
            showDelivered.contains("NotificationChannels.DELIVERY_REPORT")
        )
        assertFalse(
            "showDelivered must not skip when the thread is open",
            showDelivered.contains("skipForOpenThread")
        )
        assertTrue(
            "showDelivered must post under TAG_DELIVERED with badge number 0",
            showDelivered.contains(".setNumber(0)") &&
                showDelivered.contains(".notify(TAG_DELIVERED, notifId, notif)")
        )
    }
}
