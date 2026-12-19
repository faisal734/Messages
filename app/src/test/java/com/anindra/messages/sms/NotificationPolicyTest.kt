package com.anindra.messages.sms

import com.anindra.messages.data.NotificationDisplayMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {

    @Test
    fun suppressOnlyWhenForegroundAndThreadOpen() {
        assertTrue(NotificationPolicy.skipForOpenThread(appInForeground = true, threadOpen = true))
        assertFalse(NotificationPolicy.skipForOpenThread(appInForeground = true, threadOpen = false))
        assertFalse(NotificationPolicy.skipForOpenThread(appInForeground = false, threadOpen = true))
        assertFalse(NotificationPolicy.skipForOpenThread(appInForeground = false, threadOpen = false))
    }

    @Test
    fun openThreadDoesNotCountAsUnread() {
        assertFalse(NotificationPolicy.countsAsUnread(appInForeground = true, threadOpen = true))
    }

    @Test
    fun everyOtherArrivalCountsAsUnread() {
        assertTrue(NotificationPolicy.countsAsUnread(appInForeground = true, threadOpen = false))
        assertTrue(NotificationPolicy.countsAsUnread(appInForeground = false, threadOpen = true))
        assertTrue(NotificationPolicy.countsAsUnread(appInForeground = false, threadOpen = false))
    }

    @Test
    fun resolveDisplayMode_followsGlobalAndOverrides() {
        assertEquals(
            NotificationDisplayMode.SENDER_AND_BODY,
            NotificationPolicy.resolveDisplayMode(
                globalMode = NotificationDisplayMode.SENDER_AND_BODY,
                perConversationMode = null,
                privacyModeEnabled = false,
                isLockedChat = false
            )
        )
        assertEquals(
            NotificationDisplayMode.SENDER_ONLY,
            NotificationPolicy.resolveDisplayMode(
                globalMode = NotificationDisplayMode.SENDER_ONLY,
                perConversationMode = null,
                privacyModeEnabled = false,
                isLockedChat = false
            )
        )
        assertEquals(
            NotificationDisplayMode.HAVE_MESSAGE,
            NotificationPolicy.resolveDisplayMode(
                globalMode = NotificationDisplayMode.SENDER_AND_BODY,
                perConversationMode = null,
                privacyModeEnabled = false,
                isLockedChat = true
            )
        )
        assertEquals(
            NotificationDisplayMode.MUTE_ALL,
            NotificationPolicy.resolveDisplayMode(
                globalMode = NotificationDisplayMode.MUTE_ALL,
                perConversationMode = null,
                privacyModeEnabled = false,
                isLockedChat = true
            )
        )
        assertEquals(
            NotificationDisplayMode.SENDER_ONLY,
            NotificationPolicy.resolveDisplayMode(
                globalMode = NotificationDisplayMode.MUTE_ALL,
                perConversationMode = NotificationDisplayMode.SENDER_ONLY,
                privacyModeEnabled = true,
                isLockedChat = true
            )
        )
    }
}
