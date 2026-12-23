package com.anindra.messages.data

/**
 * The SMS text one of our devices sends when it reacts, and the parser the
 * receiving device uses to turn it back into a reaction (#188).
 *
 * When reacting to a message, the outgoing SMS uses a clear readable Arabic
 * notice (`تفاعل 😂 مع رسالتك "نص الرسالة"`) so recipients without this app
 * see what happened cleanly, while recipients (and local provider sync) parse
 * both Arabic and English reaction notices back into an emoji badge on the
 * target message without cluttering the chat with extra text bubbles.
 */
object ReactionFallback {

    data class Parsed(val emoji: String, val snippet: String, val added: Boolean)

    private val AR_ADD = Regex("""^تفاعل\s+(?:بـ?\s*)?(\S+)\s+مع رسالتك\s+(.+)$""")
    private val AR_ADD_ALT = Regex("""^تفاعل\s+(?:بـ?\s*)?(\S+)\s+على\s+(.+)$""")
    private val AR_REMOVE = Regex("""^أزال\s+(?:تفاعل\s+)?(\S+)\s+من رسالتك\s+(.+)$""")
    private val EN_ADD = Regex("""^Reacted\s+(\S+)\s+to\s+(.+)$""", RegexOption.IGNORE_CASE)
    private val EN_REMOVE = Regex("""^Removed\s+(\S+)\s+from\s+(.+)$""", RegexOption.IGNORE_CASE)

    fun add(emoji: String, snippet: String): String {
        val clean = cleanOutgoingSnippet(snippet)
        return "تفاعل $emoji مع رسالتك \"$clean\""
    }

    fun remove(emoji: String, snippet: String): String {
        val clean = cleanOutgoingSnippet(snippet)
        return "أزال تفاعل $emoji من رسالتك \"$clean\""
    }

    /** Null when [body] is an ordinary message, not a reaction fallback notice. */
    fun parse(body: String): Parsed? {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        val matchAdd = AR_ADD.find(trimmed) ?: AR_ADD_ALT.find(trimmed) ?: EN_ADD.find(trimmed)
        if (matchAdd != null) {
            val emoji = matchAdd.groupValues[1]
            val snippet = unwrapSnippet(matchAdd.groupValues[2])
            if (looksLikeEmoji(emoji) && snippet.isNotEmpty()) {
                return Parsed(emoji, snippet, added = true)
            }
        }
        val matchRemove = AR_REMOVE.find(trimmed) ?: EN_REMOVE.find(trimmed)
        if (matchRemove != null) {
            val emoji = matchRemove.groupValues[1]
            val snippet = unwrapSnippet(matchRemove.groupValues[2])
            if (looksLikeEmoji(emoji) && snippet.isNotEmpty()) {
                return Parsed(emoji, snippet, added = false)
            }
        }
        return null
    }

    private fun cleanOutgoingSnippet(snippet: String): String =
        snippet.trim().replace('"', '\'').replace('\u201C', '\'').replace('\u201D', '\'')

    private fun unwrapSnippet(raw: String): String {
        var s = raw.trim()
        if ((s.startsWith('"') && s.endsWith('"') && s.length >= 2) ||
            (s.startsWith('\u201C') && s.endsWith('\u201D') && s.length >= 2) ||
            (s.startsWith('\'') && s.endsWith('\'') && s.length >= 2)
        ) {
            s = s.substring(1, s.length - 1).trim()
        }
        return s.removePrefix("\"").removeSuffix("\"").trim()
    }

    /** True only for real emoji/symbol tokens; rejects letters (including Arabic/non-ASCII words) so ordinary messages are never misclassified as reactions. */
    internal fun looksLikeEmoji(token: String): Boolean {
        if (token.isEmpty() || token.length > 16) return false
        var hasEmoji = false
        var i = 0
        while (i < token.length) {
            val cp = token.codePointAt(i)
            i += Character.charCount(cp)
            if (Character.isLetter(cp)) return false
            if (isEmojiCodePoint(cp)) hasEmoji = true
        }
        return hasEmoji
    }

    private fun isEmojiCodePoint(cp: Int): Boolean =
        Character.getType(cp) == Character.OTHER_SYMBOL.toInt() ||
            cp in 0x1F000..0x1FAFF ||
            cp in 0x2600..0x27BF ||
            cp in 0x2300..0x23FF ||
            cp in 0x2B00..0x2BFF ||
            cp == 0x20E3
}
