package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageSwipeActionTest {

    @Test
    fun defaultsMatchRequestedDirections() {
        assertEquals(MessageSwipeAction.ACTIONS_MENU, MessageSwipeAction.DEFAULT_LEFT)
        assertEquals(MessageSwipeAction.REPLY, MessageSwipeAction.DEFAULT_RIGHT)
        assertTrue(MessageSwipeAction.DEFAULT_LEFT.isMenu)
        assertFalse(MessageSwipeAction.DEFAULT_RIGHT.isMenu)
    }

    @Test
    fun fromStorageFallsBackSafely() {
        assertEquals(
            MessageSwipeAction.REPLY,
            MessageSwipeAction.fromStorage(MessageSwipeAction.REPLY.storageValue, MessageSwipeAction.OFF)
        )
        assertEquals(
            MessageSwipeAction.DEFAULT_LEFT,
            MessageSwipeAction.fromStorage(999, MessageSwipeAction.DEFAULT_LEFT)
        )
        assertEquals(
            MessageSwipeAction.DEFAULT_RIGHT,
            MessageSwipeAction.fromStorage(-42, MessageSwipeAction.DEFAULT_RIGHT)
        )
    }

    @Test
    fun canRunOnRespectsBodyAndReplyGuards() {
        assertFalse(MessageSwipeAction.OFF.canRunOn(hasBody = true, canReply = true))
        assertFalse(MessageSwipeAction.REPLY.canRunOn(hasBody = true, canReply = false))
        assertTrue(MessageSwipeAction.REPLY.canRunOn(hasBody = true, canReply = true))
        assertFalse(MessageSwipeAction.COPY.canRunOn(hasBody = false, canReply = false))
        assertTrue(MessageSwipeAction.COPY.canRunOn(hasBody = true, canReply = false))
        assertTrue(MessageSwipeAction.ACTIONS_MENU.canRunOn(hasBody = false, canReply = false))
        assertTrue(MessageSwipeAction.TRASH.canRunOn(hasBody = false, canReply = false))
        assertTrue(MessageSwipeAction.DELETE_FOREVER.canRunOn(hasBody = false, canReply = false))
        assertTrue(MessageSwipeAction.ADD_NOTE.canRunOn(hasBody = false, canReply = false))
    }

    @Test
    fun trayNeverAllowsDisablingTheLastRemainingButton() {
        assertEquals(3, MessageSwipeAction.trayCount(true, true, true))
        assertEquals(1, MessageSwipeAction.trayCount(false, true, false))
        assertTrue(MessageSwipeAction.canTurnOffTrayItem(currentlyOn = true, true, true, false))
        assertFalse(MessageSwipeAction.canTurnOffTrayItem(currentlyOn = true, false, true, false))
        assertTrue(MessageSwipeAction.canTurnOffTrayItem(currentlyOn = false, false, true, false))
    }
}
