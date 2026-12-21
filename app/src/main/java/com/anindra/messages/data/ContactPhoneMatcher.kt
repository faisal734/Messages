package com.anindra.messages.data

/**
 * Pure-JVM helpers for normalizing phone numbers (including Arabic-Indic/Persian
 * digits, bidi control characters, and `00` international prefixes) and choosing
 * the best contact display name when duplicates or blank rows exist.
 */
object ContactPhoneMatcher {

    /** Removes Unicode bidi isolates/marks, zero-width chars, and outer whitespace. */
    fun stripBidiAndSpaces(input: String): String {
        val sb = StringBuilder(input.length)
        for (c in input) {
            if (isBidiOrFormatChar(c)) continue
            sb.append(c)
        }
        return sb.toString().trim()
    }

    private fun isBidiOrFormatChar(c: Char): Boolean = when (c) {
        '\u200B', '\u200C', '\u200D', '\u200E', '\u200F',
        '\u061C', '\uFEFF',
        in '\u202A'..'\u202E',
        in '\u2066'..'\u2069' -> true
        else -> false
    }

    /** Converts Arabic-Indic (٠-٩) and Persian/Urdu (۰-۹) digits to ASCII 0-9. */
    fun toAsciiDigit(c: Char): Char = when (c) {
        in '\u0660'..'\u0669' -> ('0'.code + (c.code - '\u0660'.code)).toChar()
        in '\u06F0'..'\u06F9' -> ('0'.code + (c.code - '\u06F0'.code)).toChar()
        else -> c
    }

    /** Strips bidi controls and maps any Arabic-Indic/Persian digits to ASCII 0-9. */
    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (c in input) {
            if (isBidiOrFormatChar(c)) continue
            sb.append(toAsciiDigit(c))
        }
        return sb.toString().trim()
    }

    /** Extracts only ASCII digits `0..9`, converting Arabic-Indic/Persian digits first. */
    fun asciiDigitsOnly(input: String): String {
        val sb = StringBuilder(input.length)
        for (c in input) {
            val d = toAsciiDigit(c)
            if (d in '0'..'9') sb.append(d)
        }
        return sb.toString()
    }

    /** True when [address] carries letters (an alphanumeric sender ID, never a phone number). */
    fun isAlphanumericSender(address: String): Boolean =
        stripBidiAndSpaces(address).any { it.isLetter() }

    /** Strips a leading `00` international dialing prefix when long enough to be one. */
    fun stripInternationalPrefix(digits: String): String =
        if (digits.startsWith("00") && digits.length >= 10) digits.substring(2) else digits

    /**
     * Phone-number spellings worth passing to `ContactsContract.PhoneLookup`,
     * ordered from most canonical to broadest.
     */
    fun queryCandidates(raw: String): List<String> {
        val cleaned = normalizeDigits(raw)
        if (cleaned.isEmpty()) return emptyList()
        val out = linkedSetOf<String>()
        out += cleaned
        val compact = cleaned.filter { it in '0'..'9' || it == '+' }
        if (compact.isNotEmpty()) out += compact
        val digits = asciiDigitsOnly(cleaned)
        if (digits.isNotEmpty()) {
            if (digits.startsWith("00") && digits.length >= 10) {
                val noZeroZero = digits.substring(2)
                out += "+$noZeroZero"
                out += noZeroZero
            }
            out += digits
            // Also try leading-0 national form omitted (e.g. "0501234567" -> "501234567")
            if (digits.startsWith("0") && digits.length >= 8 && !digits.startsWith("00")) {
                out += digits.drop(1)
            }
        }
        return out.toList()
    }

    /**
     * True when [name] is empty or just repeats the phone number itself, so it
     * should not hide a real contact name stored on a duplicate row.
     */
    fun isPhoneLikeName(name: String?, address: String): Boolean {
        val trimmed = name?.let(::stripBidiAndSpaces) ?: return true
        if (trimmed.isEmpty()) return true
        if (trimmed.any { it.isLetter() }) return false
        val nameDigits = asciiDigitsOnly(trimmed)
        val addrDigits = asciiDigitsOnly(address)
        if (nameDigits.isEmpty()) return true
        return addrDigits.isNotEmpty() && (nameDigits == addrDigits || nameDigits.endsWith(addrDigits) || addrDigits.endsWith(nameDigits))
    }

    /**
     * Selects the display name from matching contact rows `(contactId, displayName)`.
     *
     * Handles the common Android case where Google, WhatsApp, and SIM each keep
     * a separate contact ID for the same person: if they share one real name
     * (or only one copy carries a real name while others are blank or number-only),
     * return that name instead of treating it as ambiguous.
     */
    fun bestDisplayName(candidates: List<Pair<String, String?>>, address: String): String? {
        if (candidates.isEmpty()) return null
        val realNamed = candidates.mapNotNull { (id, rawName) ->
            val name = rawName?.let(::stripBidiAndSpaces)?.takeIf { !isPhoneLikeName(it, address) }
                ?: return@mapNotNull null
            id to name
        }
        if (realNamed.isEmpty()) return null

        val distinctById = realNamed.distinctBy { it.first }
        if (distinctById.size == 1) return distinctById.first().second

        val distinctNames = realNamed.map { it.second }.distinctBy { it.lowercase() }
        if (distinctNames.size == 1) {
            // Prefer the copy with richer casing / longer normalized representation if equal ignoring case
            return distinctNames.first()
        }
        // Multiple genuinely different names own this exact number; let PhoneLookup break the tie.
        return null
    }

    /**
     * Compares two phone spellings robustly across Arabic/Persian digits,
     * formatting, `00` international prefix, trunk `0`, and missing country code
     * when the device SIM/locale region cannot resolve one of the numbers.
     *
     * Short codes (`< 7` digits) only match when their digit runs are identical.
     */
    fun samePhoneByTailOrPrefix(
        storedNumber: String,
        queryNumber: String,
        regionMatch: (String, String) -> Boolean = { _, _ -> false }
    ): Boolean {
        if (isAlphanumericSender(storedNumber) || isAlphanumericSender(queryNumber)) {
            return stripBidiAndSpaces(storedNumber)
                .equals(stripBidiAndSpaces(queryNumber), ignoreCase = true)
        }
        val aRaw = asciiDigitsOnly(storedNumber)
        val bRaw = asciiDigitsOnly(queryNumber)
        if (aRaw.isEmpty() || bRaw.isEmpty()) return false
        if (aRaw == bRaw) return true

        val a = stripInternationalPrefix(aRaw)
        val b = stripInternationalPrefix(bRaw)
        if (a == b) return true

        // Short codes must match verbatim; never equate them to a longer contact.
        if (a.length < MIN_SUBSCRIBER_DIGITS || b.length < MIN_SUBSCRIBER_DIGITS) {
            return false
        }

        // First defer to libphonenumber / regional comparison when available.
        if (regionMatch(normalizeDigits(storedNumber), normalizeDigits(queryNumber))) {
            return true
        }

        // Compare national subscriber bodies with single trunk '0' stripped.
        val aNoTrunk = if (a.startsWith("0")) a.drop(1) else a
        val bNoTrunk = if (b.startsWith("0")) b.drop(1) else b
        if (aNoTrunk == bNoTrunk) return true

        val longer = if (aNoTrunk.length >= bNoTrunk.length) aNoTrunk else bNoTrunk
        val shorter = if (aNoTrunk.length >= bNoTrunk.length) bNoTrunk else aNoTrunk
        val diff = longer.length - shorter.length
        // Only allow a country-code prefix gap of 1..4 digits (e.g. "+966" + "501234567" vs "0501234567")
        // AND require the shorter national subscriber run to be at least 8 digits so unrelated
        // local numbers from other regions cannot collide on a short 7-digit tail.
        if (shorter.length >= 8 && diff in 1..4 && longer.endsWith(shorter)) {
            return true
        }
        // Handle 8-digit subscriber countries with trunk 0 already stripped on both sides (diff 1..3)
        if (shorter.length == 7 && diff in 1..3 && longer.endsWith(shorter)) {
            val aHadPlus = normalizeDigits(storedNumber).startsWith("+")
            val bHadPlus = normalizeDigits(queryNumber).startsWith("+")
            // Only match 7-digit suffix when one side is local (no '+') and the other is international ('+')
            if (aHadPlus != bHadPlus) return true
        }
        return false
    }

    const val MIN_SUBSCRIBER_DIGITS = 7
}
