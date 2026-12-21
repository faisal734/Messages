package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PowerFeaturesTest {

    @Test
    fun delayedSendProgressClampsAndHandlesZeroTotal() {
        val zero = DelayedSendItem(1L, "hi", -1, totalSeconds = 0, remainingSeconds = 0)
        assertEquals(0f, zero.progress, 0.0001f)

        val mid = DelayedSendItem(1L, "hi", -1, totalSeconds = 10, remainingSeconds = 5)
        assertEquals(0.5f, mid.progress, 0.0001f)

        val over = DelayedSendItem(1L, "hi", -1, totalSeconds = 5, remainingSeconds = 9)
        assertEquals(1f, over.progress, 0.0001f)

        val negative = DelayedSendItem(1L, "hi", -1, totalSeconds = 5, remainingSeconds = -2)
        assertEquals(0f, negative.progress, 0.0001f)
    }

    @Test
    fun messageRemindersCodecRoundTripsAndEscapesSeparators() {
        val items = listOf(
            MessageReminder(
                id = 1L,
                conversationId = 10L,
                messageId = 100L,
                address = "+966500001111",
                senderName = "Ahmad\\ Ali",
                snippet = "Check\u001Efield\u001Fnow\\ok",
                triggerAtMillis = 1_790_000_000_000L
            ),
            MessageReminder(
                id = 2L,
                conversationId = 20L,
                messageId = 200L,
                address = "BANK",
                senderName = "البنك",
                snippet = "فاتورة الكهرباء غداً",
                triggerAtMillis = 1_790_003_600_000L
            )
        )
        val encoded = MessageRemindersCodec.encode(items)
        val decoded = MessageRemindersCodec.decode(encoded)
        assertEquals(items, decoded)
    }

    @Test
    fun messageRemindersCodecSkipsMalformedEntries() {
        assertTrue(MessageRemindersCodec.decode(null).isEmpty())
        assertTrue(MessageRemindersCodec.decode("").isEmpty())
        assertTrue(MessageRemindersCodec.decode("broken\u001Fdata").isEmpty())
        val zeroTrigger = "1\u001F2\u001F3\u001F+1\u001FA\u001Fhi\u001F0"
        assertTrue(MessageRemindersCodec.decode(zeroTrigger).isEmpty())
    }

    @Test
    fun tomorrowMorningMillisTargetsNextDayNineAm() {
        val base = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 20, 22, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val next = MessageRemindersCodec.tomorrowMorningMillis(base)
        assertTrue(next > base)
        val cal = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(21, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
    }

    @Test
    fun customCategoriesCodecRoundTripsAndEscapesSeparators() {
        val items = listOf(
            CustomCategory(
                id = "cat-1",
                name = "Work\\HQ",
                iconKey = "work",
                keywords = listOf("invoice\u001Dpdf", "deploy\u001Fnow"),
                senders = listOf("HR\u001Eteam", "+15551234567"),
                convoIds = setOf(1L, 42L)
            )
        )
        val decoded = CustomCategoriesCodec.decode(CustomCategoriesCodec.encode(items))
        assertEquals(items, decoded)
    }

    @Test
    fun customCategoryParseListHandlesEnglishAndArabicCommas() {
        val parsed = CustomCategory.parseList("فاتورة، bank, deploy\n  bank , ")
        assertEquals(listOf("فاتورة", "bank", "deploy"), parsed)
    }

    @Test
    fun customCategoryMatchesManualSenderPhoneAndKeyword() {
        val cat = CustomCategory(
            id = "c1",
            name = "Finance",
            keywords = listOf("فاتورة", "invoice"),
            senders = listOf("MYBANK", "+966501234567"),
            convoIds = setOf(99L)
        )

        assertTrue(cat.matches(convo(id = 99L, address = "other", name = "Other", snippet = "hi")))
        assertTrue(cat.matches(convo(id = 2L, address = "mybank", name = "Bank", snippet = "hi")))
        assertTrue(cat.matches(convo(id = 3L, address = "0501234567", name = "050", snippet = "hi")))
        assertTrue(cat.matches(convo(id = 4L, address = "+1555", name = "Shop", snippet = "Your INVOICE is ready")))
        assertTrue(cat.matches(convo(id = 5L, address = "+1555", name = "Shop", snippet = "صدرت فاتورة جديدة")))
        assertFalse(cat.matches(convo(id = 6L, address = "+1555999", name = "Friend", snippet = "see you at 5")))
    }

    @Test
    fun searchFiltersParsesAndBuildsNewOperators() {
        val parsed = SearchFilters.parse("from:\"Priya Raman\" has:link has:attachment is:sent after:2026/12/1 meeting")
        assertEquals("Priya Raman", parsed.filters.from)
        assertTrue(parsed.filters.hasLink)
        assertTrue(parsed.filters.hasAttachment)
        assertEquals(SearchFilters.Direction.SENT, parsed.filters.direction)
        assertEquals(CalendarDayInput(2026, 12, 1), parsed.filters.after)
        assertEquals("meeting", parsed.filters.plainText)
        assertTrue(parsed.filters.hasMessageFilters)

        val withoutLink = parsed.without(SearchFilters.FilterKind.LINK)
        assertFalse(withoutLink.contains("has:link"))
        assertTrue(withoutLink.contains("is:sent"))
        assertTrue(withoutLink.contains("meeting"))

        val received = SearchFilters.parse("is:received hello")
        assertEquals(SearchFilters.Direction.RECEIVED, received.filters.direction)
        assertEquals("hello", received.filters.plainText)

        val built = SearchFilters.buildQuery(
            plainText = "meeting",
            from = "Priya Raman",
            hasAttachment = true,
            hasLink = true,
            direction = SearchFilters.Direction.SENT,
            after = CalendarDayInput(2026, 12, 1),
            before = CalendarDayInput(2026, 12, 20)
        )
        assertEquals(
            "from:\"Priya Raman\" has:attachment has:link is:sent after:2026/12/1 before:2026/12/20 meeting",
            built
        )
        val reparsed = SearchFilters.parse(built)
        assertEquals("Priya Raman", reparsed.filters.from)
        assertTrue(reparsed.filters.hasAttachment)
        assertTrue(reparsed.filters.hasLink)
        assertEquals(SearchFilters.Direction.SENT, reparsed.filters.direction)
        assertNull(reparsed.filters.direction?.takeIf { it == SearchFilters.Direction.RECEIVED })
    }

    private fun convo(id: Long, address: String, name: String, snippet: String) = Conversation(
        id = id,
        address = address,
        name = name,
        snippet = snippet,
        timestamp = 1_790_000_000_000L,
        unreadCount = 0,
        isMe = false
    )
}
