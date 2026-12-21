package com.anindra.messages.data

/** Local reminder scheduled for a specific message. */
data class MessageReminder(
    val id: Long,
    val conversationId: Long,
    val messageId: Long,
    val address: String,
    val senderName: String,
    val snippet: String,
    val triggerAtMillis: Long
)

/**
 * Pure JVM serializer for [MessageReminder] lists so unit tests can verify
 * round-tripping without Android's `org.json` stubs. Uses ASCII record/unit
 * separators with escaping so arbitrary message text never corrupts fields.
 */
object MessageRemindersCodec {
    private const val RECORD_SEP = '\u001E'
    private const val FIELD_SEP = '\u001F'

    private fun escape(s: String): String = s
        .replace("\\", "\\\\")
        .replace(RECORD_SEP.toString(), "\\r")
        .replace(FIELD_SEP.toString(), "\\f")

    private fun unescape(s: String): String {
        val out = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    '\\' -> { out.append('\\'); i += 2; continue }
                    'r' -> { out.append(RECORD_SEP); i += 2; continue }
                    'f' -> { out.append(FIELD_SEP); i += 2; continue }
                }
            }
            out.append(c)
            i++
        }
        return out.toString()
    }

    fun encode(items: List<MessageReminder>): String = items.joinToString(RECORD_SEP.toString()) { r ->
        listOf(
            r.id.toString(),
            r.conversationId.toString(),
            r.messageId.toString(),
            escape(r.address),
            escape(r.senderName),
            escape(r.snippet.take(200)),
            r.triggerAtMillis.toString()
        ).joinToString(FIELD_SEP.toString())
    }

    fun decode(raw: String?): List<MessageReminder> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(RECORD_SEP).mapNotNull { rec ->
            if (rec.isBlank()) return@mapNotNull null
            val parts = rec.split(FIELD_SEP)
            if (parts.size < 7) return@mapNotNull null
            val id = parts[0].toLongOrNull() ?: return@mapNotNull null
            val convoId = parts[1].toLongOrNull() ?: return@mapNotNull null
            val msgId = parts[2].toLongOrNull() ?: return@mapNotNull null
            val trigger = parts[6].toLongOrNull() ?: return@mapNotNull null
            if (trigger <= 0L) return@mapNotNull null
            MessageReminder(
                id = id,
                conversationId = convoId,
                messageId = msgId,
                address = unescape(parts[3]),
                senderName = unescape(parts[4]),
                snippet = unescape(parts[5]),
                triggerAtMillis = trigger
            )
        }
    }

    /** Preset trigger timestamps relative to [now] (epoch millis). */
    fun tomorrowMorningMillis(now: Long): Long {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = now
            add(java.util.Calendar.DAY_OF_YEAR, 1)
            set(java.util.Calendar.HOUR_OF_DAY, 9)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
