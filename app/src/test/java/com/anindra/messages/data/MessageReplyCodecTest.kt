package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageReplyCodecTest {

    @Test
    fun makeSnippetCapsLengthForFullAndExcerpt() {
        val longMsg = "هذه رسالة طويلة جداً لاختبار تقليل عدد الأحرف في الاقتباس لتوفير رصيد الرسائل"
        val fullSnippet = MessageReplyCodec.makeSnippet(longMsg, isExcerpt = false)
        val excerptSnippet = MessageReplyCodec.makeSnippet(longMsg, isExcerpt = true)

        assertTrue(fullSnippet.length <= MessageReplyCodec.MAX_QUOTE_CHARS)
        assertTrue(fullSnippet.endsWith("…"))
        assertTrue(excerptSnippet.length <= MessageReplyCodec.MAX_EXCERPT_CHARS)
        assertTrue(excerptSnippet.endsWith("…"))
    }

    @Test
    fun makeSnippetUnwrapsNestedQuote() {
        val nested = ">اقتباس قديم\nالرد الحالي هنا"
        assertEquals("الرد الحالي هنا", MessageReplyCodec.makeSnippet(nested))
    }

    @Test
    fun makeSnippetCollapsesNewlinesAndSpaces() {
        val multiline = "  سطر أول\r\n   سطر   ثاني  "
        assertEquals("سطر أول سطر ثاني", MessageReplyCodec.makeSnippet(multiline))
    }

    @Test
    fun encodeAddsExactlyTwoOverheadChars() {
        val quote = "موعدنا غدا"
        val reply = "تم"
        val encoded = MessageReplyCodec.encode(quote, reply)

        assertEquals(">$quote\n$reply", encoded)
        assertEquals(quote.length + 2, MessageReplyCodec.quoteOverheadChars(quote))
        assertEquals(encoded.length - reply.length, MessageReplyCodec.quoteOverheadChars(quote))
    }

    @Test
    fun parseRoundTripsAndRejectsPlainMessages() {
        val encoded = MessageReplyCodec.encode("الساعة 5", "موافق")
        val parsed = MessageReplyCodec.parse(encoded)
        assertNotNull(parsed)
        assertEquals("الساعة 5", parsed!!.quote)
        assertEquals("موافق", parsed.replyBody)

        assertNull(MessageReplyCodec.parse("رسالة عادية بدون اقتباس"))
        assertNull(MessageReplyCodec.parse(">بدون سطر جديد"))
        assertNull(MessageReplyCodec.parse(">\nرد فارغ الاقتباس"))
        assertNull(MessageReplyCodec.parse(">اقتباس\n   "))
    }

    @Test
    fun findTargetIndexLocatesClosestMatchingMessage() {
        val msgs = listOf(
            Message(1, 1, "موعد الاجتماع الساعة 3", 1L, false, "received"),
            Message(2, 1, "تمام", 2L, true, "sent"),
            Message(3, 1, "موعد الاجتماع الساعة 5 مساءً", 3L, false, "received"),
            Message(4, 1, ">موعد الاجتماع الساعة…\nحاضر", 4L, true, "sent")
        )
        assertEquals(2, MessageReplyCodec.findTargetIndex(msgs, beforeIndex = 3, quote = "موعد الاجتماع الساعة…"))
        assertEquals(0, MessageReplyCodec.findTargetIndex(msgs, beforeIndex = 3, quote = "الساعة 3"))
        assertEquals(-1, MessageReplyCodec.findTargetIndex(msgs, beforeIndex = 3, quote = "غير موجود"))
    }
}
