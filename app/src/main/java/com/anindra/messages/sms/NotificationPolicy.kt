package com.anindra.messages.sms

import com.anindra.messages.data.NotificationDisplayMode

/** Decides whether an incoming-message notification is suppressed because the
 *  user is currently reading that exact thread. */
object NotificationPolicy {
    fun skipForOpenThread(appInForeground: Boolean, threadOpen: Boolean): Boolean =
        appInForeground && threadOpen

    /** Whether an arriving message must bump its conversation's unread count. A
     *  message that lands in the thread the user is reading is already on screen,
     *  so counting it pushed the badge up for a chat that had no unread content. */
    fun countsAsUnread(appInForeground: Boolean, threadOpen: Boolean): Boolean =
        !skipForOpenThread(appInForeground, threadOpen)

    /** Resolves which notification presentation mode applies to an arriving message. */
    fun resolveDisplayMode(
        globalMode: NotificationDisplayMode,
        perConversationMode: NotificationDisplayMode?,
        privacyModeEnabled: Boolean,
        isLockedChat: Boolean
    ): NotificationDisplayMode {
        if (perConversationMode != null) return perConversationMode
        if (globalMode == NotificationDisplayMode.MUTE_ALL) return NotificationDisplayMode.MUTE_ALL
        if (privacyModeEnabled || isLockedChat) {
            return when (globalMode) {
                NotificationDisplayMode.MUTE_ALL -> NotificationDisplayMode.MUTE_ALL
                else -> NotificationDisplayMode.HAVE_MESSAGE
            }
        }
        return globalMode
    }
}
