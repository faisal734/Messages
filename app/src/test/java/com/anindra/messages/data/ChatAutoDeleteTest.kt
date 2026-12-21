package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatAutoDeleteTest {

    private val baseNow = 1_790_000_000_000L
    private val oneHour = 3_600_000L
    private val oneDay = 86_400_000L

    @Test
    fun disabledByDefaultAndEncodesDecodesRoundTrip() {
        val disabled = ChatAutoDeleteConfig.DISABLED
        assertFalse(disabled.isEnabled)
        assertNull(disabled.maxExpiredTimestamp(baseNow))
        assertEquals(disabled, ChatAutoDeleteConfig.decode(null))
        assertEquals(disabled, ChatAutoDeleteConfig.decode(""))
        assertEquals(disabled, ChatAutoDeleteConfig.decode("off|trash|0"))
        assertEquals(disabled, ChatAutoDeleteConfig.decode("invalid"))

        val active = ChatAutoDeleteConfig(
            duration = ChatAutoDeleteDuration.SEVEN_DAYS,
            action = ChatAutoDeleteAction.PERMANENT,
            enabledAt = baseNow
        )
        assertTrue(active.isEnabled)
        assertEquals(active, ChatAutoDeleteConfig.decode(active.encode()))
    }

    @Test
    fun decodeRejectsActiveDurationWithoutPositiveEnabledAt() {
        assertEquals(ChatAutoDeleteConfig.DISABLED, ChatAutoDeleteConfig.decode("24h|trash|0"))
        assertEquals(ChatAutoDeleteConfig.DISABLED, ChatAutoDeleteConfig.decode("24h|permanent|-5"))
        assertEquals(ChatAutoDeleteConfig.DISABLED, ChatAutoDeleteConfig.decode("24h|trash|notanumber"))
    }

    @Test
    fun decodeDefaultsUnknownActionToTrash() {
        val decoded = ChatAutoDeleteConfig.decode("1h|unknown_action|$baseNow")
        assertTrue(decoded.isEnabled)
        assertEquals(ChatAutoDeleteDuration.ONE_HOUR, decoded.duration)
        assertEquals(ChatAutoDeleteAction.TRASH, decoded.action)
        assertEquals(baseNow, decoded.enabledAt)
    }

    @Test
    fun nextPreservesEnabledAtOnlyWhenDurationIsUnchanged() {
        val initial = ChatAutoDeleteConfig.next(
            previous = ChatAutoDeleteConfig.DISABLED,
            duration = ChatAutoDeleteDuration.ONE_DAY,
            action = ChatAutoDeleteAction.TRASH,
            now = baseNow
        )
        assertEquals(baseNow, initial.enabledAt)
        assertEquals(ChatAutoDeleteAction.TRASH, initial.action)

        val switchedAction = ChatAutoDeleteConfig.next(
            previous = initial,
            duration = ChatAutoDeleteDuration.ONE_DAY,
            action = ChatAutoDeleteAction.PERMANENT,
            now = baseNow + 5 * oneHour
        )
        assertEquals(baseNow, switchedAction.enabledAt)
        assertEquals(ChatAutoDeleteAction.PERMANENT, switchedAction.action)

        val changedDuration = ChatAutoDeleteConfig.next(
            previous = switchedAction,
            duration = ChatAutoDeleteDuration.SEVEN_DAYS,
            action = ChatAutoDeleteAction.PERMANENT,
            now = baseNow + 10 * oneHour
        )
        assertEquals(baseNow + 10 * oneHour, changedDuration.enabledAt)

        val turnedOff = ChatAutoDeleteConfig.next(
            previous = changedDuration,
            duration = ChatAutoDeleteDuration.OFF,
            action = ChatAutoDeleteAction.PERMANENT,
            now = baseNow + 12 * oneHour
        )
        assertEquals(ChatAutoDeleteConfig.DISABLED, turnedOff)
    }

    @Test
    fun expiresOnlyNewUnstarredUnlockedMessagesAfterDuration() {
        val config = ChatAutoDeleteConfig(
            duration = ChatAutoDeleteDuration.ONE_DAY,
            action = ChatAutoDeleteAction.TRASH,
            enabledAt = baseNow
        )
        val afterTwoDays = baseNow + 2 * oneDay

        assertFalse(
            "Message before enabledAt must never expire",
            config.isMessageExpired(baseNow - 1, starred = false, locked = false, now = afterTwoDays)
        )
        assertTrue(
            "Message at enabledAt expires once duration has elapsed",
            config.isMessageExpired(baseNow, starred = false, locked = false, now = afterTwoDays)
        )
        assertTrue(
            "Message at exact cutoff expires",
            config.isMessageExpired(baseNow + oneDay, starred = false, locked = false, now = afterTwoDays)
        )
        assertFalse(
            "Message newer than cutoff stays",
            config.isMessageExpired(baseNow + oneDay + 1, starred = false, locked = false, now = afterTwoDays)
        )
        assertFalse(
            "Starred message stays",
            config.isMessageExpired(baseNow, starred = true, locked = false, now = afterTwoDays)
        )
        assertFalse(
            "Locked message stays",
            config.isMessageExpired(baseNow, starred = false, locked = true, now = afterTwoDays)
        )
        assertNull(
            "Nothing can expire before enabledAt + duration",
            config.maxExpiredTimestamp(baseNow + oneDay - 1)
        )
    }
}
