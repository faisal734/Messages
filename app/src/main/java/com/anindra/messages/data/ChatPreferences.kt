package com.anindra.messages.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Controls what metadata appears inside each chat bubble beside the delivery indicator. */
enum class BubbleMetaDisplay(val storageValue: String) {
    TIME_ONLY("time_only"),
    TIME_AND_STATUS("time_and_status"),
    DATE_TIME_AND_STATUS("date_time_and_status");

    companion object {
        fun fromStorage(value: String?): BubbleMetaDisplay =
            entries.firstOrNull { it.storageValue == value } ?: TIME_AND_STATUS
    }
}

/** Global wallpaper style for the chat conversation background. */
enum class ChatWallpaperStyle(val storageValue: String) {
    PATTERN("pattern"),
    SOLID_TINT("solid_tint"),
    PLAIN("plain");

    companion object {
        fun fromStorage(value: String?): ChatWallpaperStyle =
            entries.firstOrNull { it.storageValue == value } ?: PATTERN
    }
}

/** Duration choices for muting a single conversation. */
enum class MuteDuration(val millis: Long?) {
    UNMUTE(0L),
    ONE_HOUR(60L * 60L * 1000L),
    EIGHT_HOURS(8L * 60L * 60L * 1000L),
    ONE_WEEK(7L * 24L * 60L * 60L * 1000L),
    ALWAYS(Long.MAX_VALUE);

    fun mutedUntil(now: Long = System.currentTimeMillis()): Long = when (this) {
        UNMUTE -> 0L
        ALWAYS -> Long.MAX_VALUE
        else -> now + (millis ?: 0L)
    }

    companion object {
        fun isMuted(mutedUntil: Long, now: Long = System.currentTimeMillis()): Boolean =
            mutedUntil == Long.MAX_VALUE || mutedUntil > now
    }
}

/**
 * Pure-JVM SMS length & segment calculator matching GSM-7 (160 / 153 chars)
 * and UCS-2 (70 / 67 chars, e.g. Arabic or emoji) rules.
 */
object SmsSegmentCounter {
    data class Result(
        val length: Int,
        val remaining: Int,
        val segments: Int,
        val isUnicode: Boolean
    )

    private const val GSM_BASIC =
        "@£\$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞ\u001bÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà"
    private const val GSM_EXTENDED = "^{}\\[~]|€"

    fun count(text: String): Result {
        if (text.isEmpty()) {
            return Result(length = 0, remaining = 160, segments = 0, isUnicode = false)
        }
        var isUnicode = false
        var gsmLength = 0
        for (ch in text) {
            if (GSM_BASIC.indexOf(ch) >= 0) {
                gsmLength += 1
            } else if (GSM_EXTENDED.indexOf(ch) >= 0) {
                gsmLength += 2
            } else {
                isUnicode = true
                break
            }
        }
        if (isUnicode) {
            val units = text.length
            return if (units <= 70) {
                Result(units, 70 - units, 1, isUnicode = true)
            } else {
                val segs = (units + 66) / 67
                val remaining = segs * 67 - units
                Result(units, remaining, segs, isUnicode = true)
            }
        }
        return if (gsmLength <= 160) {
            Result(gsmLength, 160 - gsmLength, 1, isUnicode = false)
        } else {
            val segs = (gsmLength + 152) / 153
            val remaining = segs * 153 - gsmLength
            Result(gsmLength, remaining, segs, isUnicode = false)
        }
    }
}

/** Formats a single conversation transcript into readable UTF-8 plain text. */
object ConversationTextExporter {
    fun format(
        title: String,
        address: String,
        messages: List<Message>,
        meLabel: String,
        locale: Locale = Locale.getDefault()
    ): String {
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", locale)
        val sb = StringBuilder()
        sb.append(title.ifBlank { address })
        if (title.isNotBlank() && title != address && address.isNotBlank()) {
            sb.append(" (").append(address).append(")")
        }
        sb.append('\n')
        sb.append("────────────────────────\n\n")
        for (msg in messages.sortedBy { it.timestamp }) {
            val time = if (msg.timestamp > 0L) df.format(Date(msg.timestamp)) else ""
            val sender = if (msg.isMe) meLabel else title.ifBlank { msg.address.ifBlank { address } }
            val statusSuffix = if (msg.isMe && msg.status.isNotBlank()) " [${msg.status}]" else ""
            sb.append('[').append(time).append("] ").append(sender).append(statusSuffix).append(": ")
            sb.append(msg.body)
            sb.append('\n')
        }
        return sb.toString()
    }
}

/** Lightweight serialization for user-editable quick-reply templates. */
object QuickTemplates {
    const val DEFAULT_SEPARATOR = "\u001E"

    fun encode(items: List<String>): String =
        items.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(DEFAULT_SEPARATOR)

    fun decode(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(DEFAULT_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }
    }
}
