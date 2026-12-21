package com.anindra.messages.data

/**
 * Ultra-compact SMS reply quote codec designed to minimize character count
 * and preserve SMS credits (especially important for Arabic UCS-2, 70 chars/segment).
 *
 * Wire format: `><short quote>\n<reply>` (only 2 overhead characters: `>` and `\n`).
 * - Readable on any SMS app (Textra, Google Messages, iOS).
 * - Automatically parsed as an interactive quoted card inside this app.
 */
object MessageReplyCodec {
    const val PREFIX = ">"
    const val MAX_QUOTE_CHARS = 18
    const val MAX_EXCERPT_CHARS = 24

    data class ParsedReply(
        val quote: String,
        val replyBody: String
    )

    /** Builds the shortest clean quote snippet for a full message or a selected excerpt. */
    fun makeSnippet(source: String, isExcerpt: Boolean = false): String {
        val unwrapped = parse(source)?.replyBody ?: source
        val singleLine = unwrapped
            .replace('\r', ' ')
            .replace('\n', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
        if (singleLine.isEmpty()) return ""
        val maxLen = if (isExcerpt) MAX_EXCERPT_CHARS else MAX_QUOTE_CHARS
        if (singleLine.length <= maxLen) return singleLine
        val cut = singleLine.take((maxLen - 1).coerceAtLeast(1)).trimEnd()
        // Prefer trimming cleanly at a word boundary if it doesn't shorten too aggressively.
        val lastSpace = cut.lastIndexOf(' ')
        val trimmed = if (lastSpace >= maxLen / 2) cut.substring(0, lastSpace) else cut
        return "$trimmed…"
    }

    /** Encodes a reply with only 2 overhead characters (`>` and `\n`). */
    fun encode(quote: String, replyBody: String): String {
        val cleanQuote = quote
            .replace('\r', ' ')
            .replace('\n', ' ')
            .trim()
        val cleanReply = replyBody.trim()
        if (cleanQuote.isEmpty()) return cleanReply
        if (cleanReply.isEmpty()) return ""
        return "$PREFIX$cleanQuote\n$cleanReply"
    }

    /** Exact number of extra characters added to an SMS by quoting [quote]. */
    fun quoteOverheadChars(quote: String): Int =
        if (quote.isBlank()) 0 else quote.trim().length + 2

    /** Parses a leading `><quote>\n<reply>` SMS body, or returns null for plain messages. */
    fun parse(body: String): ParsedReply? {
        if (!body.startsWith(PREFIX)) return null
        val newlineIdx = body.indexOf('\n')
        if (newlineIdx <= 1) return null
        val quote = body.substring(1, newlineIdx).trim()
        val reply = body.substring(newlineIdx + 1)
        if (quote.isEmpty() || reply.isBlank()) return null
        // Guard against excessively long lines that aren't compact reply quotes.
        if (quote.length > MAX_EXCERPT_CHARS + 16) return null
        return ParsedReply(quote = quote, replyBody = reply)
    }

    /**
     * Finds the closest earlier message in the same conversation whose body matches [quote],
     * so tapping a quoted card scrolls straight to and highlights the original message.
     */
    fun findTargetIndex(messages: List<Message>, beforeIndex: Int, quote: String): Int {
        val needle = quote.trim().trimEnd('…', '.').trim()
        if (needle.isEmpty()) return -1
        val upper = beforeIndex.coerceAtMost(messages.size)
        for (i in upper - 1 downTo 0) {
            val raw = messages[i].body
            val candidate = (parse(raw)?.replyBody ?: raw)
                .replace('\r', ' ')
                .replace('\n', ' ')
                .replace(Regex("\\s+"), " ")
                .trim()
            if (candidate.contains(needle, ignoreCase = true)) {
                return i
            }
        }
        return -1
    }
}
