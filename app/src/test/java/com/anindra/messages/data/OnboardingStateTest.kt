package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingStateTest {

    @Test
    fun shouldShowOnlyOnFreshNormalLaunch() {
        assertTrue(OnboardingState.shouldShow(completed = false, isBubbleLaunch = false, hasDirectTarget = false))
        assertFalse(OnboardingState.shouldShow(completed = true, isBubbleLaunch = false, hasDirectTarget = false))
        assertFalse(OnboardingState.shouldShow(completed = false, isBubbleLaunch = true, hasDirectTarget = false))
        assertFalse(OnboardingState.shouldShow(completed = false, isBubbleLaunch = false, hasDirectTarget = true))
    }

    @Test
    fun snapshotComputesProgressAndReadiness() {
        val empty = OnboardingState.SetupSnapshot(
            isDefaultSms = false,
            hasSmsPermissions = false,
            hasContactsPermission = false,
            hasNotificationsPermission = false
        )
        assertEquals(0, empty.completedCount)
        assertEquals(0f, empty.progress, 0.001f)
        assertFalse(empty.allReady)

        val partial = empty.copy(isDefaultSms = true, hasSmsPermissions = true)
        assertEquals(2, partial.completedCount)
        assertEquals(0.5f, partial.progress, 0.001f)
        assertFalse(partial.allReady)

        val ready = OnboardingState.SetupSnapshot(
            isDefaultSms = true,
            hasSmsPermissions = true,
            hasContactsPermission = true,
            hasNotificationsPermission = true
        )
        assertEquals(4, ready.completedCount)
        assertEquals(1f, ready.progress, 0.001f)
        assertTrue(ready.allReady)
    }
}
