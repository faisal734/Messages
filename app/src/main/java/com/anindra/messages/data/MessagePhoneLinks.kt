package com.anindra.messages.data

/**
 * Detects phone numbers embedded in SMS message bodies written in Western (`0-9`),
 * Arabic-Indic (`٠-٩`), or Persian (`۰-۹`) digits—including numbers attached directly
 * to Arabic or Latin words (e.g. `رقم0501234567`, `call+966501234567`, `tel:0501234567`)—
 * while avoiding false positives such as dates, times, hex codes, or alphanumeric tokens.
 */
object MessagePhoneLinks {

    data class PhoneSpan(
        val range: IntRange,
        val raw: String,
        val dialable: String
    )

    private const val DIGIT_CLASS = "0-9\\u0660-\\u0669\\u06F0-\\u06F9"
    private const val BIDI_MARKS = "\u200E\u200F\u202A-\u202E\u2066-\u2069"

    // Allow attaching directly to words (e.g. "رقم0501234567", "call0501234567", "0501234567رقم"),
    // while still avoiding splitting an adjacent digit sequence and supporting (+966) or +(966).
    private val CANDIDATE_REGEX = Regex(
        """(?<![$DIGIT_CLASS])[\(\s]*(?:\+|00|\u0660\u0660|\u06F0\u06F0)?[\(\s$BIDI_MARKS]*[$DIGIT_CLASS](?:[$DIGIT_CLASS\s\-().\u00A0\u2011$BIDI_MARKS]*[$DIGIT_CLASS])(?![$DIGIT_CLASS])"""
    )
    private val DATE_LIKE_REGEX = Regex("""^[$DIGIT_CLASS]{1,4}[/\-.][$DIGIT_CLASS]{1,2}[/\-.][$DIGIT_CLASS]{1,4}$""")
    private val TIME_LIKE_REGEX = Regex("""^[$DIGIT_CLASS]{1,2}:[$DIGIT_CLASS]{2}(?::[$DIGIT_CLASS]{2})?$""")
    private val DECIMAL_AMOUNT_REGEX = Regex("""^[$DIGIT_CLASS]+\.[$DIGIT_CLASS]{1,3}$""")

    /** Finds all clickable phone-number spans inside [text], excluding [excludedRanges] (e.g. URLs). */
    fun findSpans(text: String, excludedRanges: List<IntRange> = emptyList()): List<PhoneSpan> {
        if (text.length < 7) return emptyList()
        val results = ArrayList<PhoneSpan>()
        for (match in CANDIDATE_REGEX.findAll(text)) {
            val range = match.range
            if (excludedRanges.any { ex -> range.first <= ex.last && range.last >= ex.first }) continue
            // Trim leading/trailing whitespace, invisible bidi marks, and unbalanced leading parenthesis.
            var startTrim = match.value.indexOfFirst { !it.isWhitespace() && it != '\u00A0' && !isBidiControl(it) }
            val endTrim = match.value.indexOfLast { !it.isWhitespace() && it != '\u00A0' && !isBidiControl(it) }
            if (startTrim < 0 || endTrim < startTrim) continue
            if (match.value[startTrim] == '(' && !match.value.substring(startTrim, endTrim + 1).contains(')')) {
                startTrim++
            }
            if (startTrim > endTrim) continue
            val spanRange = (range.first + startTrim)..(range.first + endTrim)
            val raw = text.substring(spanRange.first, spanRange.last + 1)
            if (raw.isEmpty()) continue
            val normalized = ContactPhoneMatcher.normalizeDigits(raw)
            // Reject dates, times, decimal prices, and slash-separated numbers.
            if (DATE_LIKE_REGEX.matches(normalized) || TIME_LIKE_REGEX.matches(normalized) || DECIMAL_AMOUNT_REGEX.matches(normalized)) {
                continue
            }
            val beforeChar = text.getOrNull(spanRange.first - 1)
            val afterChar = text.getOrNull(spanRange.last + 1)
            if (beforeChar == '/' || afterChar == '/') continue
            // Reject ':' only when adjacent to another digit (timestamps like 12:30:45), NOT labels like "tel:0501234567" or "رقم:0501234567".
            if (beforeChar == ':' && isDigitChar(text.getOrNull(spanRange.first - 2))) continue
            if (afterChar == ':' && isDigitChar(text.getOrNull(spanRange.last + 2))) continue
            // Reject hex literals like 0x12345678.
            if ((beforeChar == 'x' || beforeChar == 'X') && text.getOrNull(spanRange.first - 2) == '0') continue
            // Reject pure dot-separated numbers like 1000.5000
            if (raw.count { it == '.' } == 1 && !raw.startsWith("+") && !raw.contains(' ') && !raw.contains('-')) {
                continue
            }
            val digits = ContactPhoneMatcher.asciiDigitsOnly(normalized)
            if (digits.length !in 7..15) continue
            val dialable = buildDialable(normalized, digits)
            results += PhoneSpan(
                range = spanRange,
                raw = raw,
                dialable = dialable
            )
        }
        return results
    }

    private fun isBidiControl(ch: Char): Boolean =
        ch == '\u200E' || ch == '\u200F' || ch in '\u202A'..'\u202E' || ch in '\u2066'..'\u2069'

    private fun isDigitChar(ch: Char?): Boolean =
        ch != null && (ch in '0'..'9' || ch in '\u0660'..'\u0669' || ch in '\u06F0'..'\u06F9')

    private fun buildDialable(normalized: String, digits: String): String = when {
        normalized.startsWith("+") -> "+$digits"
        digits.startsWith("00") && digits.length >= 10 -> "+${digits.substring(2)}"
        else -> digits
    }
}
