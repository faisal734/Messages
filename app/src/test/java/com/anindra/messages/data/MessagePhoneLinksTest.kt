package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessagePhoneLinksTest {

    @Test
    fun detectsWesternAndInternationalPhoneNumbers() {
        val text = "Call 0501234567 or +966 55 123 4567 or 00966509876543"
        val spans = MessagePhoneLinks.findSpans(text)
        assertEquals(listOf("0501234567", "+966551234567", "+966509876543"), spans.map { it.dialable })
    }

    @Test
    fun detectsArabicIndicAndPersianPhoneNumbers() {
        val text = "اتصل على ٠٥٠١٢٣٤٥٦٧ أو ۰۰۹۶۶۵۵۱۲۳۴۵۶۷"
        val spans = MessagePhoneLinks.findSpans(text)
        assertEquals(listOf("0501234567", "+966551234567"), spans.map { it.dialable })
    }

    @Test
    fun stripsUnbalancedLeadingParenAndKeepsPlusPrefix() {
        val text = "رقمي (+966501234567)"
        val spans = MessagePhoneLinks.findSpans(text)
        assertEquals(1, spans.size)
        assertEquals("+966501234567", spans[0].dialable)
        assertEquals("+966501234567", spans[0].raw)
    }

    @Test
    fun ignoresDatesTimesDecimalsShortCodesAndUrls() {
        val text = "Date 2026/12/21 time 12:30:45 price 1250.750 code 123456"
        assertTrue(MessagePhoneLinks.findSpans(text).isEmpty())

        val withUrl = "Visit https://example.com/1234567890 now"
        val urlStart = withUrl.indexOf("https://")
        val urlEnd = withUrl.indexOf(" now") - 1
        assertTrue(MessagePhoneLinks.findSpans(withUrl, listOf(urlStart..urlEnd)).isEmpty())
    }
}
