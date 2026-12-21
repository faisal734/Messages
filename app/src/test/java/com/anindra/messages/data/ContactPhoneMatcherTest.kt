package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactPhoneMatcherTest {

    @Test
    fun normalizesArabicIndicAndPersianDigits() {
        assertEquals("0501234567", ContactPhoneMatcher.asciiDigitsOnly("٠٥٠ ١٢٣ ٤٥٦٧"))
        assertEquals("09123456789", ContactPhoneMatcher.asciiDigitsOnly("۰۹۱۲-۳۴۵-۶۷۸۹"))
        assertEquals("+966 501234567", ContactPhoneMatcher.normalizeDigits("\u202A+٩٦٦ ٥٠١٢٣٤٥٦٧\u202C"))
        assertEquals("966501234567", ContactPhoneMatcher.asciiDigitsOnly("\u202A+٩٦٦ ٥٠١٢٣٤٥٦٧\u202C"))
    }

    @Test
    fun stripsBidiAndInvisibleCharacters() {
        assertEquals("+201001234567", ContactPhoneMatcher.stripBidiAndSpaces("\u200E\u2066+201001234567\u2069\u200F"))
        assertEquals("أحمد", ContactPhoneMatcher.stripBidiAndSpaces("\u200Fأحمد\u200E"))
    }

    @Test
    fun matchesInternationalZeroZeroAndLocalSaudiNumbers() {
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("+966501234567", "00966501234567"))
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("+966501234567", "0501234567"))
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("0501234567", "٠٠٩٦٦٥٠١٢٣٤٥٦٧"))
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("+966 50 123 4567", "٥٠١٢٣٤٥٦٧"))
    }

    @Test
    fun matchesLocalAndInternationalEgyptAndYemenNumbers() {
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("+201001234567", "01001234567"))
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("+967771234567", "771234567"))
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("+967771234567", "0771234567"))
    }

    @Test
    fun rejectsShortCodesAndAlphanumericSenders() {
        assertFalse(ContactPhoneMatcher.samePhoneByTailOrPrefix("+966501231234", "1234"))
        assertFalse(ContactPhoneMatcher.samePhoneByTailOrPrefix("+966501234567", "STC"))
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("198", "198"))
        assertTrue(ContactPhoneMatcher.samePhoneByTailOrPrefix("STC", "stc"))
    }

    @Test
    fun rejectsUnrelatedNumbersWithDifferentDigits() {
        assertFalse(ContactPhoneMatcher.samePhoneByTailOrPrefix("+966501234567", "+966509876543"))
        assertFalse(ContactPhoneMatcher.samePhoneByTailOrPrefix("+15551234567", "+15557654321"))
    }

    @Test
    fun picksRealNameAcrossDuplicateAndBlankEntries() {
        val dupSameName = listOf(
            "1" to "أحمد محمد",
            "2" to "أحمد محمد",
            "3" to null
        )
        assertEquals("أحمد محمد", ContactPhoneMatcher.bestDisplayName(dupSameName, "+966501234567"))

        val phoneLikeAndReal = listOf(
            "1" to "+966 50 123 4567",
            "2" to "سارة علي"
        )
        assertEquals("سارة علي", ContactPhoneMatcher.bestDisplayName(phoneLikeAndReal, "+966501234567"))
    }

    @Test
    fun returnsNullWhenMultipleDifferentRealNamesMatch() {
        val conflicting = listOf(
            "1" to "أحمد",
            "2" to "خالد"
        )
        assertNull(ContactPhoneMatcher.bestDisplayName(conflicting, "+966501234567"))
    }

    @Test
    fun queryCandidatesIncludeCanonicalAndNationalForms() {
        val forms = ContactPhoneMatcher.queryCandidates("٠٠٩٦٦ ٥٠١٢٣٤٥٦٧")
        assertTrue(forms.contains("+966501234567"))
        assertTrue(forms.contains("966501234567"))
        assertTrue(forms.contains("00966501234567"))
    }

    @Test
    fun contactNameCacheExpiresMissesQuickly() {
        var now = 0L
        var calls = 0
        val cache = ContactNameCache(ttlMs = 300_000L, clock = { now })
        assertNull(cache.getOrResolve("+966501234567") { calls++; null })
        assertEquals(1, calls)
        now = 5_000L
        assertNull(cache.getOrResolve("+966501234567") { calls++; "أحمد" })
        assertEquals(1, calls)
        now = ContactNameCache.MISS_TTL_MS + 1_000L
        assertEquals("أحمد", cache.getOrResolve("+966501234567") { calls++; "أحمد" })
        assertEquals(2, calls)
    }
}
