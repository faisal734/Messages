package com.anindra.messages.data

/** In-flight delayed outgoing message owned by [com.anindra.messages.AppViewModel]
 *  so navigating away from the chat never cancels the send. */
data class DelayedSendItem(
    val conversationId: Long,
    val body: String,
    val subId: Int,
    val totalSeconds: Int,
    val remainingSeconds: Int
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds).coerceIn(0f, 1f)
}
