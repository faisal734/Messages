package com.anindra.messages.data

/** Per-conversation auto-delete timer options for new messages. */
enum class ChatAutoDeleteDuration(val storageValue: String, val durationMs: Long) {
    OFF("off", 0L),
    ONE_HOUR("1h", 60L * 60L * 1000L),
    ONE_DAY("24h", 24L * 60L * 60L * 1000L),
    SEVEN_DAYS("7d", 7L * 24L * 60L * 60L * 1000L),
    THIRTY_DAYS("30d", 30L * 24L * 60L * 60L * 1000L),
    NINETY_DAYS("90d", 90L * 24L * 60L * 60L * 1000L);

    companion object {
        fun fromStorage(raw: String?): ChatAutoDeleteDuration =
            entries.firstOrNull { it.storageValue == raw } ?: OFF
    }
}

/** Destination applied when an auto-delete timer expires for a conversation. */
enum class ChatAutoDeleteAction(val storageValue: String) {
    TRASH("trash"),
    PERMANENT("permanent");

    companion object {
        fun fromStorage(raw: String?): ChatAutoDeleteAction =
            entries.firstOrNull { it.storageValue == raw } ?: TRASH
    }
}

/**
 * Per-conversation auto-delete rule. Applies strictly to messages whose timestamp
 * is at or after [enabledAt], leaving older history untouched.
 */
data class ChatAutoDeleteConfig(
    val duration: ChatAutoDeleteDuration = ChatAutoDeleteDuration.OFF,
    val action: ChatAutoDeleteAction = ChatAutoDeleteAction.TRASH,
    val enabledAt: Long = 0L
) {
    val isEnabled: Boolean
        get() = duration != ChatAutoDeleteDuration.OFF && enabledAt > 0L

    /**
     * Upper-bound timestamp (inclusive) of messages eligible for auto-deletion at [now],
     * or `null` when the timer is off or no new message can have expired yet.
     */
    fun maxExpiredTimestamp(now: Long): Long? {
        if (!isEnabled) return null
        val cutoff = now - duration.durationMs
        return if (cutoff >= enabledAt) cutoff else null
    }

    /** Pure check for whether a specific message row should be auto-deleted at [now]. */
    fun isMessageExpired(
        messageTimestamp: Long,
        starred: Boolean,
        locked: Boolean,
        now: Long
    ): Boolean {
        if (starred || locked) return false
        val cutoff = maxExpiredTimestamp(now) ?: return false
        return messageTimestamp in enabledAt..cutoff
    }

    fun encode(): String = "${duration.storageValue}|${action.storageValue}|$enabledAt"

    companion object {
        val DISABLED = ChatAutoDeleteConfig()

        fun decode(raw: String?): ChatAutoDeleteConfig {
            if (raw.isNullOrBlank()) return DISABLED
            val parts = raw.split('|')
            if (parts.size < 3) return DISABLED
            val duration = ChatAutoDeleteDuration.fromStorage(parts[0])
            if (duration == ChatAutoDeleteDuration.OFF) return DISABLED
            val action = ChatAutoDeleteAction.fromStorage(parts[1])
            val enabledAt = parts[2].toLongOrNull() ?: 0L
            return if (enabledAt > 0L) ChatAutoDeleteConfig(duration, action, enabledAt) else DISABLED
        }

        /**
         * Resolves the next config when the user saves from the dialog:
         * - Choosing OFF disables the rule.
         * - Keeping the same duration while changing Trash/Permanent preserves [previous.enabledAt].
         * - Enabling from OFF or changing duration restarts the window at [now] so older messages stay safe.
         */
        fun next(
            previous: ChatAutoDeleteConfig,
            duration: ChatAutoDeleteDuration,
            action: ChatAutoDeleteAction,
            now: Long
        ): ChatAutoDeleteConfig {
            if (duration == ChatAutoDeleteDuration.OFF) return DISABLED
            val effectiveEnabledAt = if (previous.isEnabled && previous.duration == duration) {
                previous.enabledAt
            } else {
                now
            }
            return ChatAutoDeleteConfig(duration, action, effectiveEnabledAt)
        }
    }
}
