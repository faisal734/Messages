package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

class ChatPreferencesAndFeaturesTest {

    @Test
    fun smsSegmentCounter_gsm7SingleAndMultiSegment() {
        val empty = SmsSegmentCounter.count("")
        assertEquals(0, empty.segments)
        assertEquals(160, empty.remaining)
        assertFalse(empty.isUnicode)

        val single = SmsSegmentCounter.count("a".repeat(160))
        assertEquals(1, single.segments)
        assertEquals(0, single.remaining)
        assertFalse(single.isUnicode)

        val multi = SmsSegmentCounter.count("a".repeat(161))
        assertEquals(2, multi.segments)
        assertEquals(145, multi.remaining)
        assertFalse(multi.isUnicode)

        val extended = SmsSegmentCounter.count("€")
        assertEquals(2, extended.length)
        assertEquals(158, extended.remaining)
        assertFalse(extended.isUnicode)
    }

    @Test
    fun smsSegmentCounter_arabicUcs2SingleAndMultiSegment() {
        val arabic = "مرحبا"
        val res = SmsSegmentCounter.count(arabic)
        assertTrue(res.isUnicode)
        assertEquals(1, res.segments)
        assertEquals(70 - arabic.length, res.remaining)

        val exactlyOne = SmsSegmentCounter.count("م".repeat(70))
        assertTrue(exactlyOne.isUnicode)
        assertEquals(1, exactlyOne.segments)
        assertEquals(0, exactlyOne.remaining)

        val twoSegments = SmsSegmentCounter.count("م".repeat(71))
        assertTrue(twoSegments.isUnicode)
        assertEquals(2, twoSegments.segments)
        assertEquals(63, twoSegments.remaining)
    }

    @Test
    fun muteDuration_isMutedAndUntilCalculation() {
        val now = 1_000_000L
        assertFalse(MuteDuration.isMuted(0L, now))
        assertFalse(MuteDuration.isMuted(now - 1, now))
        assertFalse(MuteDuration.isMuted(now, now))
        assertTrue(MuteDuration.isMuted(MuteDuration.ONE_HOUR.mutedUntil(now), now))
        assertEquals(now + 8 * 60 * 60 * 1000L, MuteDuration.EIGHT_HOURS.mutedUntil(now))
        assertEquals(now + 7L * 24 * 60 * 60 * 1000L, MuteDuration.ONE_WEEK.mutedUntil(now))
        assertTrue(MuteDuration.isMuted(MuteDuration.ALWAYS.mutedUntil(now), now + 999_999_999L))
        assertEquals(0L, MuteDuration.UNMUTE.mutedUntil(now))
    }

    @Test
    fun bubbleMetaAndWallpaperDefaults() {
        assertEquals(BubbleMetaDisplay.TIME_AND_STATUS, BubbleMetaDisplay.fromStorage(null))
        assertEquals(BubbleMetaDisplay.TIME_AND_STATUS, BubbleMetaDisplay.fromStorage("unknown"))
        assertEquals(BubbleMetaDisplay.TIME_ONLY, BubbleMetaDisplay.fromStorage("time_only"))
        assertEquals(
            BubbleMetaDisplay.DATE_TIME_AND_STATUS,
            BubbleMetaDisplay.fromStorage("date_time_and_status")
        )

        assertEquals(ChatWallpaperStyle.PATTERN, ChatWallpaperStyle.fromStorage(null))
        assertEquals(ChatWallpaperStyle.SOLID_TINT, ChatWallpaperStyle.fromStorage("solid_tint"))
        assertEquals(ChatWallpaperStyle.PLAIN, ChatWallpaperStyle.fromStorage("plain"))
    }

    @Test
    fun quickTemplates_roundTripTrimsAndDropsBlanks() {
        val encoded = QuickTemplates.encode(listOf("  On my way ", "", "   ", "Call later"))
        assertEquals(listOf("On my way", "Call later"), QuickTemplates.decode(encoded))
        assertTrue(QuickTemplates.decode(null).isEmpty())
        assertTrue(QuickTemplates.decode("").isEmpty())
    }

    @Test
    fun conversationTextExporter_formatsReadableTranscript() {
        val msgs = listOf(
            Message(
                id = 2L,
                conversationId = 1L,
                body = "Thanks!",
                timestamp = 1_700_000_060_000L,
                isMe = true,
                status = "delivered"
            ),
            Message(
                id = 1L,
                conversationId = 1L,
                body = "Hello there",
                timestamp = 1_700_000_000_000L,
                isMe = false,
                status = "",
                address = "+15550001111"
            )
        )
        val out = ConversationTextExporter.format(
            title = "Ali",
            address = "+15550001111",
            messages = msgs,
            meLabel = "Me",
            locale = Locale.US
        )
        assertTrue(out.contains("Ali (+15550001111)"))
        assertTrue(out.indexOf("Hello there") < out.indexOf("Thanks!"))
        assertTrue(out.contains("Me [delivered]: Thanks!"))
    }

    @Test
    fun calendarSystem_onlyGregorianAndHijri() {
        assertEquals(
            listOf(CalendarSystem.GREGORIAN, CalendarSystem.HIJRI_UMALQURA),
            CalendarSystem.entries
        )
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.fromStorage("auto"))
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.fromStorage("persian"))
        assertEquals(CalendarSystem.HIJRI_UMALQURA, CalendarSystem.fromStorage("hijri_umalqura"))
        assertEquals(CalendarSystem.HIJRI_UMALQURA, CalendarSystem.forLanguage(Locale.forLanguageTag("ar")))
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.forLanguage(Locale.ENGLISH))
    }

    @Test
    fun delayedSending_isRestoredAcrossStoreChatAndSettings() {
        val main = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/src/main/java/com/anindra/messages") }
            .firstOrNull { it.isDirectory }
            ?: error("app/src/main not found")
        val store = File(main, "data/SettingsStore.kt").readText()
        val chat = File(main, "ui/ChatScreen.kt").readText()
        val inbox = File(main, "ui/InboxSettingsScreen.kt").readText()
        val search = File(main, "ui/SettingsSearch.kt").readText()
        val advanced = File(main, "ui/AdvancedSettingsScreen.kt").readText()
        val settings = File(main, "ui/SettingsScreen.kt").readText()

        assertTrue(store.contains("prefs.getBoolean(KEY_DELAYED_SENDING_ENABLED, false)"))
        assertTrue(store.contains("prefs.edit().putBoolean(KEY_DELAYED_SENDING_ENABLED, v).apply()"))
        assertTrue(chat.contains("vm.settings.delayedSendingEnabled"))
        assertTrue(chat.contains("sendCountdown = vm.settings.delaySeconds"))
        assertTrue(inbox.contains("R.string.settings_delayed_title"))
        assertTrue(inbox.contains("R.string.settings_delay_secs_title"))
        assertTrue(search.substringAfter("NEW_OPTIONS").contains("R.string.settings_delayed_title"))
        assertTrue(search.substringAfter("NEW_OPTIONS").contains("R.string.settings_delay_secs_title"))
        assertTrue(advanced.contains("R.string.settings_delay_secs_title"))
        assertTrue(settings.contains("fun SettingsSectionHeader("))
        assertTrue(settings.contains("SettingsSectionHeader("))
        assertTrue(inbox.contains("SettingsSectionHeader("))
        assertTrue(advanced.contains("SettingsSectionHeader("))
    }

    @Test
    fun favoritesAndStarredMessages_wiringAndCategoryTabs() {
        assertEquals(
            listOf(
                InboxCategory.FAVORITES,
                InboxCategory.TRANSACTIONS,
                InboxCategory.SPAM
            ),
            InboxCategory.INBOX_TABS
        )
        assertFalse(InboxCategory.PERSONAL in InboxCategory.INBOX_TABS)
        assertFalse(InboxCategory.OTP in InboxCategory.INBOX_TABS)
        assertTrue(InboxCategory.TRANSACTIONS.matchesStoredKey("otp"))
        assertTrue(InboxCategory.TRANSACTIONS.matchesStoredKey("transactions"))
        assertEquals(
            listOf(InboxCategory.TRANSACTIONS, InboxCategory.SPAM),
            InboxCategory.RULE_CATEGORIES
        )
        assertEquals(InboxCategory.FAVORITES, InboxCategory.fromKey("favorites"))
        assertEquals(InboxCategory.PERSONAL, InboxCategory.fromKey("personal"))

        val convo = Conversation(1L, "+1", "A", "", 0L, 0, false)
        assertFalse(convo.isFavorite)
        val starred = StarredMessage(1L, 1L, "hi", 0L, false, "A", "+1", false)
        assertFalse(starred.conversationLocked)

        val main = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/src/main/java/com/anindra/messages") }
            .firstOrNull { it.isDirectory }
            ?: error("app/src/main not found")
        val repo = File(main, "data/Repository.kt").readText()
        val activity = File(main, "MainActivity.kt").readText()
        val chat = File(main, "ui/ChatScreen.kt").readText()
        val details = File(main, "ui/ContactDetailsScreen.kt").readText()
        val settings = File(main, "ui/SettingsScreen.kt").readText()
        val convos = File(main, "ui/ConversationsScreen.kt").readText()

        val version = Regex("""DB_VERSION\s*=\s*(\d+)""").find(repo)!!.groupValues[1].toInt()
        assertTrue("expected DB_VERSION >= 38, was $version", version >= 38)
        assertTrue(repo.contains("is_favorite INTEGER NOT NULL DEFAULT 0"))
        assertTrue(repo.contains("ALTER TABLE conversations ADD COLUMN is_favorite INTEGER NOT NULL DEFAULT 0"))
        assertTrue(repo.contains("fun setConversationFavorite("))
        assertTrue(activity.contains("\"starred\" to 1"))
        assertTrue(activity.contains("focusMessageId = chatFocusMessageId"))
        assertTrue(chat.contains("StarredMessagesSheet("))
        assertTrue(chat.contains("focusMessageId: Long? = null"))
        assertTrue(details.contains("StarredMessagesSheet("))
        assertTrue(settings.contains("R.string.starred_messages_title"))
        assertTrue(convos.contains("InboxCategory.INBOX_TABS"))
        assertTrue(convos.contains("favoriteWithUndo("))
    }
}
