package com.anindra.messages.ui

import com.anindra.messages.data.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Test

class NumeralFormatTest {

    @Test
    fun englishStyleConvertsArabicAndPersianToWestern() {
        assertEquals(
            "12:30 · 2026/12/21",
            formatNumerals("١٢:٣٠ · ٢٠٢٦/١٢/٢١", SettingsStore.NUMERAL_ENGLISH)
        )
        assertEquals(
            "0987654321",
            formatNumerals("۰۹۸۷۶۵۴۳۲۱", SettingsStore.NUMERAL_ENGLISH)
        )
    }

    @Test
    fun arabicStyleConvertsWesternAndPersianToArabicIndic() {
        assertEquals(
            "١٢:٣٠ · ٢٠٢٦/١٢/٢١",
            formatNumerals("12:30 · 2026/12/21", SettingsStore.NUMERAL_ARABIC)
        )
        assertEquals(
            "٠٩٨٧٦٥٤٣٢١",
            formatNumerals("۰۹۸۷۶۵۴۳۲۱", SettingsStore.NUMERAL_ARABIC)
        )
    }

    @Test
    fun preservesNonDigitCharacters() {
        assertEquals("٢٣/١ · UCS-٢", formatNumerals("23/1 · UCS-2", SettingsStore.NUMERAL_ARABIC))
        assertEquals("23/1 · UCS-2", formatNumerals("٢٣/١ · UCS-٢", SettingsStore.NUMERAL_ENGLISH))
    }
}
