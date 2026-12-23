package com.anindra.messages.data

import com.anindra.messages.ui.MessageReactions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The reaction notice one device sends as text (#188). Recipients running this
 * app parse both Arabic and English notices into emoji badges on the target
 * message, while anyone without the app reads a clear Arabic notice.
 */
class ReactionFallbackTest {

    @Test
    fun addFormatsInReadableQuotedArabic() {
        assertEquals(
            "تفاعل 👍 مع رسالتك \"hello world\"",
            ReactionFallback.add("👍", "hello world")
        )
    }

    @Test
    fun removeFormatsInReadableQuotedArabic() {
        assertEquals(
            "أزال تفاعل ❤️ من رسالتك \"hi\"",
            ReactionFallback.remove("❤️", "hi")
        )
    }

    @Test
    fun parseHandlesArabicAndEnglishQuotedOrUnquotedNotices() {
        assertEquals(
            ReactionFallback.Parsed("😂", "حفاظات احمد", added = true),
            ReactionFallback.parse("تفاعل 😂 مع رسالتك \"حفاظات احمد\"")
        )
        assertEquals(
            ReactionFallback.Parsed("👍", "الؤؤو", added = true),
            ReactionFallback.parse("Reacted 👍 to الؤؤو")
        )
        assertEquals(
            ReactionFallback.Parsed("❤️", "hi", added = false),
            ReactionFallback.parse("أزال تفاعل ❤️ من رسالتك \"hi\"")
        )
        assertEquals(
            ReactionFallback.Parsed("❤️", "hi", added = false),
            ReactionFallback.parse("Removed ❤️ from hi")
        )
        assertEquals(null, ReactionFallback.parse("Removed you from the group"))
        assertEquals(null, ReactionFallback.parse("تفاعل سريع اليوم"))
        assertEquals(null, ReactionFallback.parse("تفاعل محمد مع رسالتك مرحبا"))
        assertEquals(null, ReactionFallback.parse("تفاعل جميل على الصورة"))
        assertEquals(null, ReactionFallback.parse("أزال أحمد من رسالتك كذا"))
    }

    @Test
    fun everyOfferedEmojiRoundTripsThroughFormatAndParse() {
        for (emoji in MessageReactions.EMOJI) {
            val body = ReactionFallback.add(emoji, "hello world")
            assertTrue("unexpected prefix in '$body'", body.startsWith("تفاعل $emoji مع رسالتك "))
            val parsed = ReactionFallback.parse(body)
            assertEquals(ReactionFallback.Parsed(emoji, "hello world", added = true), parsed)
        }
    }

    @Test
    fun aNoticeStaysSingleLineAndSanitizesInnerQuotes() {
        val snippet = MessageReactions.quote("  hello\n\t\"world\"   again  ")
        val body = ReactionFallback.add("😂", snippet)
        assertEquals(1, body.lines().size)
        assertFalse("a newline would split the notice", body.contains('\n'))
        val parsed = ReactionFallback.parse(body)
        assertTrue(parsed != null && parsed.emoji == "😂" && parsed.added)
    }

    @Test
    fun theSnippetIsCappedSoTheNoticeCannotOverflowASms() {
        assertTrue(MessageReactions.quote("x".repeat(500)).length <= 60)
    }
}