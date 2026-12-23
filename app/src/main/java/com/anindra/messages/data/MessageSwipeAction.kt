package com.anindra.messages.data

/**
 * Configurable swipe action for a message bubble inside a conversation.
 * Defaults keep the user's preferred behavior:
 * - Physical left swipe -> [ACTIONS_MENU] (Note, Move to Trash, Permanent Delete).
 * - Physical right swipe -> [REPLY].
 */
enum class MessageSwipeAction(val storageValue: Int) {
    OFF(0),
    ACTIONS_MENU(1),
    REPLY(2),
    TRASH(3),
    DELETE_FOREVER(4),
    ADD_NOTE(5),
    STAR(6),
    COPY(7),
    FORWARD(8);

    val isMenu: Boolean get() = this == ACTIONS_MENU
    val isEnabled: Boolean get() = this != OFF

    /** Whether this action makes sense for a specific message bubble state. */
    fun canRunOn(hasBody: Boolean, canReply: Boolean): Boolean = when (this) {
        OFF -> false
        REPLY -> canReply
        COPY -> hasBody
        ACTIONS_MENU, TRASH, DELETE_FOREVER, ADD_NOTE, STAR, FORWARD -> true
    }

    companion object {
        val DEFAULT_LEFT: MessageSwipeAction = ACTIONS_MENU
        val DEFAULT_RIGHT: MessageSwipeAction = REPLY

        fun fromStorage(value: Int, fallback: MessageSwipeAction): MessageSwipeAction =
            entries.firstOrNull { it.storageValue == value } ?: fallback

        /** Ensures at least one tray action stays visible when toggling items off. */
        fun trayCount(showNote: Boolean, showTrash: Boolean, showDeleteForever: Boolean): Int =
            (if (showNote) 1 else 0) +
                (if (showTrash) 1 else 0) +
                (if (showDeleteForever) 1 else 0)

        fun canTurnOffTrayItem(
            currentlyOn: Boolean,
            showNote: Boolean,
            showTrash: Boolean,
            showDeleteForever: Boolean
        ): Boolean = !currentlyOn || trayCount(showNote, showTrash, showDeleteForever) > 1
    }
}
