package com.anindra.messages.data

/**
 * Detects phone numbers embedded in SMS message bodies written in Western (`0-9`),
 * Arabic-Indic (`٠-٩`), or Persian (`۰-۹`) digits while avoiding false positives
 * such as dates, times, amounts, or alphanumeric codes.
 */
object MessagePhoneLinks {

    data class PhoneSpan(
        val range: IntRange,
        val raw: String,
        val dialable: String
    )

    private const val DIGIT_CLASS = "0-9\\u0660-\\u0669\\u06F0-\\u06F9"
    private val CANDIDATE_REGEX = Regex(
        """(?<![A-Za-z$DIGIT_CLASS])(?:\+|00|\u0660\u0660|\u06F0\u06F0)?[\(\s]?[$DIGIT_CLASS](?:[$DIGIT_CLASS\s\-().\u00A0]*[$DIGIT_CLASS])(?![A-Za-z$DIGIT_CLASS])"""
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
            // Trim leading/trailing whitespace and unbalanced leading parenthesis.
            var startTrim = match.value.indexOfFirst { !it.isWhitespace() && it != '\u00A0' }
            val endTrim = match.value.indexOfLast { !it.isWhitespace() && it != '\u00A0' }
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
            if (beforeChar == '/' || afterChar == '/' || beforeChar == ':' || afterChar == ':') continue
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

    private fun buildDialable(normalized: String, digits: String): String = when {
        normalized.startsWith("+") -> "+$digits"
        digits.startsWith("00") && digits.length >= 10 -> "+${digits.substring(2)}"
        else -> digits
    }
}
