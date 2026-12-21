package com.anindra.messages.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.anindra.messages.data.SettingsStore

/** Current numeral display style for UI chrome (default: English/Western `0-9`). */
val LocalNumeralStyle = compositionLocalOf { SettingsStore.NUMERAL_ENGLISH }

/**
 * Formats digits inside UI chrome strings (timestamps, dates, counters, badges)
 * according to [style]. Original message body content must NOT pass through this
 * helper so OTP codes and bank messages stay faithful to what was sent.
 */
fun formatNumerals(text: String, style: String): String {
    if (style != SettingsStore.NUMERAL_ARABIC) {
        return toWesternDigits(text)
    }
    return toArabicIndicDigits(text)
}

private fun toArabicIndicDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (c in input) {
        val mapped = when (c) {
            in '0'..'9' -> ('\u0660'.code + (c.code - '0'.code)).toChar()
            in '\u06F0'..'\u06F9' -> ('\u0660'.code + (c.code - '\u06F0'.code)).toChar()
            else -> c
        }
        sb.append(mapped)
    }
    return sb.toString()
}

private fun toWesternDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (c in input) {
        val mapped = when (c) {
            in '\u0660'..'\u0669' -> ('0'.code + (c.code - '\u0660'.code)).toChar()
            in '\u06F0'..'\u06F9' -> ('0'.code + (c.code - '\u06F0'.code)).toChar()
            else -> c
        }
        sb.append(mapped)
    }
    return sb.toString()
}

@Composable
fun String.inAppNumerals(): String = formatNumerals(this, LocalNumeralStyle.current)
