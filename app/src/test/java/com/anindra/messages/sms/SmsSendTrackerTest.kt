package com.anindra.messages.sms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsSendTrackerTest {

    @Test
    fun singlePartOkMarksAllOk() {
        val (outcome, nextRemaining) = SmsSendTracker.evaluatePart(
            remaining = 1,
            alreadyFailed = false,
            ok = true
        )
        assertEquals(SmsSendTracker.Outcome.ALL_OK, outcome)
        assertEquals(0, nextRemaining)
    }

    @Test
    fun singlePartFailureMarksFailed() {
        val (outcome, nextRemaining) = SmsSendTracker.evaluatePart(
            remaining = 1,
            alreadyFailed = false,
            ok = false
        )
        assertEquals(SmsSendTracker.Outcome.FAILED, outcome)
        assertEquals(0, nextRemaining)
    }

    @Test
    fun multipartAllOkWaitsUntilLastPart() {
        val (out1, rem1) = SmsSendTracker.evaluatePart(remaining = 3, alreadyFailed = false, ok = true)
        assertEquals(SmsSendTracker.Outcome.PENDING, out1)
        assertEquals(2, rem1)

        val (out2, rem2) = SmsSendTracker.evaluatePart(remaining = rem1, alreadyFailed = false, ok = true)
        assertEquals(SmsSendTracker.Outcome.PENDING, out2)
        assertEquals(1, rem2)

        val (out3, rem3) = SmsSendTracker.evaluatePart(remaining = rem2, alreadyFailed = false, ok = true)
        assertEquals(SmsSendTracker.Outcome.ALL_OK, out3)
        assertEquals(0, rem3)
    }

    @Test
    fun failureLatchesSoLateOkCannotOverwriteFailed() {
        val (failOut, failRem) = SmsSendTracker.evaluatePart(remaining = 3, alreadyFailed = false, ok = false)
        assertEquals(SmsSendTracker.Outcome.FAILED, failOut)
        assertEquals(0, failRem)

        val (lateOkOut, _) = SmsSendTracker.evaluatePart(remaining = failRem, alreadyFailed = true, ok = true)
        assertEquals(SmsSendTracker.Outcome.ALREADY_FAILED, lateOkOut)

        val (secondFailOut, _) = SmsSendTracker.evaluatePart(remaining = failRem, alreadyFailed = true, ok = false)
        assertEquals(SmsSendTracker.Outcome.ALREADY_FAILED, secondFailOut)
    }

    @Test
    fun shouldTimeoutOnlyWhenUnconfirmedMatchingToken() {
        assertTrue(SmsSendTracker.shouldTimeout(remaining = 2, alreadyFailed = false, storedToken = 10L, expectedToken = 10L))
        assertFalse(SmsSendTracker.shouldTimeout(remaining = 0, alreadyFailed = false, storedToken = 10L, expectedToken = 10L))
        assertFalse(SmsSendTracker.shouldTimeout(remaining = 2, alreadyFailed = true, storedToken = 10L, expectedToken = 10L))
        assertFalse(SmsSendTracker.shouldTimeout(remaining = 2, alreadyFailed = false, storedToken = 11L, expectedToken = 10L))
    }

    @Test
    fun failureReasonsMapExactAndroidSmsErrorCodes() {
        assertEquals(SendFailureReason.GENERIC, SendFailureReason.fromSmsResultCode(1))
        assertEquals(SendFailureReason.RADIO_OFF, SendFailureReason.fromSmsResultCode(2))
        assertEquals(SendFailureReason.NULL_PDU, SendFailureReason.fromSmsResultCode(3))
        assertEquals(SendFailureReason.NO_SERVICE, SendFailureReason.fromSmsResultCode(4))
        assertEquals(SendFailureReason.LIMIT_EXCEEDED, SendFailureReason.fromSmsResultCode(5))
        assertEquals(SendFailureReason.FDN_BLOCKED, SendFailureReason.fromSmsResultCode(6))
        assertEquals(SendFailureReason.SHORT_CODE_BLOCKED, SendFailureReason.fromSmsResultCode(7))
        assertEquals(SendFailureReason.SHORT_CODE_BLOCKED, SendFailureReason.fromSmsResultCode(8))
        assertEquals(SendFailureReason.PERMISSION_DENIED, SendFailureReason.fromException(SecurityException("denied")))
        assertEquals(SendFailureReason.INVALID_ADDRESS, SendFailureReason.fromException(IllegalArgumentException("bad")))
        SendFailureReason.entries.forEach { reason ->
            assertEquals(reason, SendFailureReason.fromKey(reason.key))
        }
    }

    @Test
    fun untrackedHistoricalSystemRowsAreNeverExpiredAsFailed() {
        assertFalse(SmsSendTracker.shouldExpireUntrackedRow(sysId = 123L, hasTrackedStart = false))
        assertTrue(SmsSendTracker.shouldExpireUntrackedRow(sysId = 123L, hasTrackedStart = true))
        assertTrue(SmsSendTracker.shouldExpireUntrackedRow(sysId = 0L, hasTrackedStart = false))
        assertTrue(SmsSendTracker.shouldExpireUntrackedRow(sysId = -1L, hasTrackedStart = true))
    }
}
