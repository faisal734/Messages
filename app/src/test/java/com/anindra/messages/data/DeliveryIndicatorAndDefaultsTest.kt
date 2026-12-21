package com.anindra.messages.data

import com.anindra.messages.ui.MessageDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DeliveryIndicatorAndDefaultsTest {

    @Test
    fun deliveryIndicatorRoundTripsAndDefaultsToText() {
        assertEquals(DeliveryIndicatorStyle.TEXT, DeliveryIndicatorStyle.fromStorage(null))
        assertEquals(DeliveryIndicatorStyle.TEXT, DeliveryIndicatorStyle.fromStorage("unknown"))
        DeliveryIndicatorStyle.entries.forEach { style ->
            assertEquals(style, DeliveryIndicatorStyle.fromStorage(style.storageValue))
        }
    }

    @Test
    fun statusFromProviderMapsStandardAndroidSmsConstants() {
        // MESSAGE_TYPE_INBOX = 1
        assertEquals("received", MessageDetails.statusFromProvider(type = 1, providerStatus = -1))
        assertEquals("received", MessageDetails.statusFromProvider(type = 1, providerStatus = 0))
        // MESSAGE_TYPE_FAILED = 5 -> always "failed"; MESSAGE_TYPE_SENT = 2 stays "sent"
        // even if providerStatus carries STATUS_FAILED (64) or STATUS_PENDING (32) from an
        // unconfirmed/unsupported delivery report.
        assertEquals("failed", MessageDetails.statusFromProvider(type = 5, providerStatus = -1))
        assertEquals("sent", MessageDetails.statusFromProvider(type = 2, providerStatus = 64))
        // STATUS_COMPLETE = 0
        assertEquals("delivered", MessageDetails.statusFromProvider(type = 2, providerStatus = 0))
        // MESSAGE_TYPE_OUTBOX = 4 and MESSAGE_TYPE_QUEUED = 6
        assertEquals("sending", MessageDetails.statusFromProvider(type = 4, providerStatus = -1))
        assertEquals("sending", MessageDetails.statusFromProvider(type = 6, providerStatus = -1))
        // STATUS_PENDING = 32 on MESSAGE_TYPE_SENT = 2 stays "sent"
        assertEquals("sent", MessageDetails.statusFromProvider(type = 2, providerStatus = 32))
        // STATUS_NONE = -1 on MESSAGE_TYPE_SENT = 2
        assertEquals("sent", MessageDetails.statusFromProvider(type = 2, providerStatus = -1))
        // Unknown provider types must never guess "sent"
        assertEquals("sending", MessageDetails.statusFromProvider(type = 99, providerStatus = -1))
    }

    @Test
    fun sentTimestampUsesProviderSentAtOrOutgoingTimestamp() {
        val incomingWithSent = Message(
            id = 1, conversationId = 1, body = "hi",
            timestamp = 2000L, sentAt = 1500L, isMe = false, status = "received"
        )
        assertEquals(1500L, MessageDetails.sentTimestamp(incomingWithSent))

        val incomingWithoutSent = Message(
            id = 2, conversationId = 1, body = "hi",
            timestamp = 2000L, sentAt = 0L, isMe = false, status = "received"
        )
        assertNull(MessageDetails.sentTimestamp(incomingWithoutSent))

        val outgoingWithoutSent = Message(
            id = 3, conversationId = 1, body = "hi",
            timestamp = 2000L, sentAt = 0L, isMe = true, status = "sent"
        )
        assertEquals(2000L, MessageDetails.sentTimestamp(outgoingWithoutSent))
    }

    @Test
    fun settingsStoreUsesRequestedDefaults() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .firstOrNull { File(it, "app/src/main").isDirectory }
            ?: error("app/src/main not found")
        val src = File(root, "app/src/main/java/com/anindra/messages/data/SettingsStore.kt").readText()

        assertTrue("Delivery reports must default ON", src.contains("const val DEFAULTS_DELIVERY = true"))
        assertTrue("Calendar must default to Gregorian", src.contains("prefs.getString(KEY_CALENDAR, CalendarSystem.GREGORIAN.storageValue)"))
        assertTrue("Swipe actions must default OFF", src.contains("prefs.getBoolean(KEY_SWIPE_ACTIONS_ENABLED, false)"))
        assertTrue("Auto-delete retention must default OFF", src.contains("prefs.getBoolean(KEY_RETENTION_ENABLED, false)"))
        assertTrue("Permanent delete must default OFF", src.contains("prefs.getBoolean(KEY_PERMANENT_DELETE, false)"))
        assertTrue("Delivery indicator must default to TEXT", src.contains("DeliveryIndicatorStyle.TEXT.storageValue"))
    }
}
