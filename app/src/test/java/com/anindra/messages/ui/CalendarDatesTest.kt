package com.anindra.messages.ui

import com.anindra.messages.data.CalendarSystem
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The calendar choice, simplified to Gregorian and Hijri (Umm al-Qura).
 */
class CalendarDatesTest {

    private val ar = Locale.forLanguageTag("ar-EG")
    private val en = Locale.ENGLISH
    private val TS = 1_793_016_000_000L // 2026-10-26T12:00Z

    @Test
    fun storedValuesRoundTrip() {
        for (system in CalendarSystem.entries) {
            assertEquals(system, CalendarSystem.fromStorage(system.storageValue))
        }
    }

    @Test
    fun unknownOrRetiredStorageFallsBackToGregorian() {
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.fromStorage(null))
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.fromStorage(""))
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.fromStorage("auto"))
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.fromStorage("persian"))
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.fromStorage("julian"))
    }

    @Test
    fun storageValuesAreStable() {
        assertEquals(
            listOf("gregorian", "hijri_umalqura"),
            CalendarSystem.entries.map { it.storageValue }
        )
    }

    @Test
    fun arabicPhonesDefaultToHijri() {
        assertEquals(CalendarSystem.HIJRI_UMALQURA, CalendarSystem.forLanguage(ar))
    }

    @Test
    fun otherLanguagesDefaultToGregorian() {
        for (tag in listOf("en-US", "de-DE", "fa-IR", "ja-JP", "tr-TR", "hi-IN", "pt-BR")) {
            assertEquals(tag, CalendarSystem.GREGORIAN, CalendarSystem.forLanguage(Locale.forLanguageTag(tag)))
        }
    }

    @Test
    fun anExplicitChoiceBeatsTheLanguage() {
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.resolve("gregorian", ar))
        assertEquals(CalendarSystem.HIJRI_UMALQURA, CalendarSystem.resolve("hijri_umalqura", en))
        assertEquals(CalendarSystem.GREGORIAN, CalendarSystem.resolve(null, ar))
    }

    @Test
    fun everyNonGregorianCalendarNamesItsIcuKeyword() {
        assertNull(CalendarSystem.GREGORIAN.icuKeyword)
        for (system in CalendarSystem.entries - CalendarSystem.GREGORIAN) {
            assertTrue("${system.name} has no ICU keyword", !system.icuKeyword.isNullOrBlank())
        }
    }

    @Test
    fun formattingPassesTheCalendarToTheRenderer() {
        val seen = mutableListOf<CalendarSystem>()
        val recorder = DateRenderer { _, calendar, _, _, _ -> seen += calendar; "" }
        formatDate(0L, DateStyle.Day, CalendarSystem.HIJRI_UMALQURA, en, ZoneId.of("UTC"), recorder)
        formatDate(0L, DateStyle.Day, CalendarSystem.GREGORIAN, ar, ZoneId.of("UTC"), recorder)
        assertEquals(
            listOf(CalendarSystem.HIJRI_UMALQURA, CalendarSystem.GREGORIAN),
            seen
        )
    }

    @Test
    fun formattingHandsTheSkeletonAndZoneThrough() {
        var style: DateStyle? = null
        var zone: ZoneId? = null
        val recorder = DateRenderer { s, _, _, _, z -> style = s; zone = z; "" }
        val riyadh = ZoneId.of("Asia/Riyadh")
        formatDate(0L, DateStyle.DayWithFullWeekdayAndYear, CalendarSystem.HIJRI_UMALQURA, en, riyadh, recorder)
        assertEquals(DateStyle.DayWithFullWeekdayAndYear, style)
        assertEquals(riyadh, zone)
    }

    @Test
    fun theEraSuffixIsStrippedFromResolvedPatterns() {
        assertEquals("MMM d, y", stripEra("MMM d, y G"))
        assertEquals("d MMMM y", stripEra("d MMMM y G"))
        assertEquals("EEEE, d MMMM y", stripEra("EEEE, d MMMM y G"))
        assertEquals("MMM d", stripEra("MMM d"))
        assertEquals("d MMM y", stripEra("d MMM y"))
    }

    @Test
    fun quotedTextIsNotMistakenForAnEra() {
        assertEquals("MMM d 'G'", stripEra("MMM d 'G'"))
        assertEquals("MMM d, y", stripEra("MMM d, y G"))
    }

    @Test
    fun theGregorianEchoIsSkippedForGregorianAndEmptySelections() {
        assertNull(pickedDateInGregorian(null, CalendarSystem.HIJRI_UMALQURA))
        assertNull(pickedDateInGregorian(0L, CalendarSystem.GREGORIAN))
    }

    @Test
    fun theGregorianEchoIsFormattedInUtcAndInGregorian() {
        var zone: ZoneId? = null
        var style: DateStyle? = null
        var seen: CalendarSystem? = null
        var ts: Long? = null
        val recorder = DateRenderer { s, calendar, millis, _, z ->
            style = s
            seen = calendar
            ts = millis
            zone = z
            "converted"
        }
        val picked = 1_793_059_200_000L // 2026-10-30T00:00Z
        assertEquals(
            "converted",
            pickedDateInGregorian(picked, CalendarSystem.HIJRI_UMALQURA, Locale.ENGLISH, recorder)
        )
        assertEquals(DateStyle.DayWithYear, style)
        assertEquals(CalendarSystem.GREGORIAN, seen)
        assertEquals(ZoneOffset.UTC, zone)
        assertEquals(picked, ts)
    }

    private val companionRenderer = DateRenderer { _, _, ts, locale, zone ->
        java.time.format.DateTimeFormatter.ofPattern("MMM d, y", locale)
            .withZone(zone)
            .format(java.time.Instant.ofEpochMilli(ts))
    }

    @Test
    fun gregorianCompanionIsSkippedWhenDatesAlreadyRenderGregorian() {
        assertNull(gregorianCompanion(TS, CalendarSystem.GREGORIAN, en, ZoneOffset.UTC, companionRenderer))
    }

    @Test
    fun gregorianCompanionAppearsForHijri() {
        val text = gregorianCompanion(TS, CalendarSystem.HIJRI_UMALQURA, en, ZoneOffset.UTC, companionRenderer)
        assertNotNull(text)
        assertEquals("Oct 26, 2026", text)
        assertFalse(text!!.contains(":"))
    }

    @Test
    fun thePickerListsGregorianAndHijri() {
        val labels = mapOf(
            CalendarSystem.GREGORIAN to "Gregorian",
            CalendarSystem.HIJRI_UMALQURA to "Islamic (Umm al-Qura)"
        )
        assertEquals(
            listOf(CalendarSystem.GREGORIAN, CalendarSystem.HIJRI_UMALQURA),
            calendarOptions(Locale.ENGLISH) { labels.getValue(it) }
        )
    }
}
