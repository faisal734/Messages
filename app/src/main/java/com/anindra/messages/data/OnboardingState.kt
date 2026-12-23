package com.anindra.messages.data

/**
 * Pure decision logic for the first-launch onboarding/setup wizard.
 * Kept separate from Android/Compose so it can be unit tested cleanly.
 */
object OnboardingState {

    /**
     * Show the setup wizard only on normal app launches before the user completes
     * or skips it. Bubble launches and direct share/intent launches jump straight
     * to their target so the user is never interrupted.
     */
    fun shouldShow(
        completed: Boolean,
        isBubbleLaunch: Boolean,
        hasDirectTarget: Boolean
    ): Boolean = !completed && !isBubbleLaunch && !hasDirectTarget

    /** Snapshot of the four setup items shown on the onboarding checklist. */
    data class SetupSnapshot(
        val isDefaultSms: Boolean,
        val hasSmsPermissions: Boolean,
        val hasContactsPermission: Boolean,
        val hasNotificationsPermission: Boolean
    ) {
        val completedCount: Int
            get() = (if (isDefaultSms) 1 else 0) +
                (if (hasSmsPermissions) 1 else 0) +
                (if (hasContactsPermission) 1 else 0) +
                (if (hasNotificationsPermission) 1 else 0)

        val totalCount: Int get() = 4

        val progress: Float get() = completedCount.toFloat() / totalCount.toFloat()

        val allReady: Boolean get() = completedCount == totalCount
    }
}
