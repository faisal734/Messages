package com.anindra.messages.diagnostics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticsReportParserTest {

    @Test
    fun parsesSummaryAndArabicSectionsFromHealthyReport() {
        val report = """
            Messages diagnostics report
            Time: 2026-12-26 21:30:00

            --- App ---
            Version: 1.0.36 (39)
            Default SMS handler: true
            Notifications enabled: true
            Permissions:
              SEND_SMS: granted
              READ_SMS: granted

            --- Data ---
            Conversations: 14
            Messages: 1506
            Pending crash reports: 0

            --- SIM ---
            Multi-SIM: true, phoneCount: 2
            Subscription 1:
              slotIndex: 0
              carrierName: CarrierA
            Subscription 2:
              slotIndex: 1
              carrierName: CarrierB
        """.trimIndent()

        val parsed = parseDiagnosticsReport(report)

        assertEquals("1.0.36 (39)", parsed.summary.appVersion)
        assertEquals("2026-12-26 21:30:00", parsed.summary.reportTime)
        assertEquals(true, parsed.summary.defaultSms)
        assertEquals(true, parsed.summary.notificationsEnabled)
        assertEquals("2", parsed.summary.simCountLabel)
        assertEquals("14", parsed.summary.conversationsCount)
        assertEquals("1506", parsed.summary.messagesCount)
        assertEquals(0, parsed.summary.crashCount)
        assertEquals(0, parsed.summary.deniedPermissions)
        assertFalse(parsed.summary.hasWarning)

        val appSection = parsed.sections.first { it.rawTitle == "App" }
        assertEquals("التطبيق والإعدادات", appSection.titleAr)
        assertTrue(appSection.defaultExpanded)
        val defaultSmsEntry = appSection.entries.first { it.rawKey == "Default SMS handler" }
        assertEquals("تطبيق الرسائل الافتراضي", defaultSmsEntry.labelAr)
        assertEquals("مفعّل", defaultSmsEntry.value)
        assertEquals(DiagTone.POSITIVE, defaultSmsEntry.tone)
    }

    @Test
    fun flagsWarningWhenDefaultSmsOrPermissionsOrCrashesFail() {
        val report = """
            Messages diagnostics report
            Time: 2026-12-26 21:35:00

            --- App ---
            Default SMS handler: false
            Notifications enabled: true
            Permissions:
              POST_NOTIFICATIONS: denied

            --- Data ---
            Pending crash reports: 2

            --- SIM ---
            Active subscriptions: none
        """.trimIndent()

        val parsed = parseDiagnosticsReport(report)

        assertTrue(parsed.summary.hasWarning)
        assertEquals(false, parsed.summary.defaultSms)
        assertEquals(1, parsed.summary.deniedPermissions)
        assertEquals(2, parsed.summary.crashCount)
        assertEquals("0", parsed.summary.simCountLabel)
    }
}
