package com.anindra.messages.diagnostics

internal enum class DiagTone {
    POSITIVE,
    WARNING,
    NEGATIVE,
    NEUTRAL
}

internal data class DiagEntry(
    val rawKey: String,
    val labelAr: String,
    val value: String,
    val tone: DiagTone = DiagTone.NEUTRAL,
    val isTechnical: Boolean = false
)

internal data class DiagSection(
    val rawTitle: String,
    val titleAr: String,
    val entries: List<DiagEntry>,
    val defaultExpanded: Boolean = false
)

internal data class DiagSummary(
    val appVersion: String = "",
    val reportTime: String = "",
    val defaultSms: Boolean? = null,
    val notificationsEnabled: Boolean? = null,
    val simCountLabel: String = "—",
    val conversationsCount: String = "—",
    val messagesCount: String = "—",
    val crashCount: Int = 0,
    val deniedPermissions: Int = 0
) {
    val hasWarning: Boolean
        get() = defaultSms == false || notificationsEnabled == false || crashCount > 0 || deniedPermissions > 0
}

internal data class ParsedDiagnosticsReport(
    val summary: DiagSummary,
    val sections: List<DiagSection>
)

private val SECTION_HEADER_REGEX = Regex("^---\\s+(.+?)\\s+---$")

internal fun parseDiagnosticsReport(report: String): ParsedDiagnosticsReport {
    val rawLines = report.lines()
    var reportTime = ""
    var appVersion = ""
    var defaultSms: Boolean? = null
    var notificationsEnabled: Boolean? = null
    var conversationsCount = "—"
    var messagesCount = "—"
    var crashCount = 0
    var deniedPermissions = 0
    var simCount = 0
    var sawActiveSubsNone = false

    val grouped = linkedMapOf<String, MutableList<String>>()
    var currentSection = "Overview"

    for (line in rawLines) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) continue
        val headerMatch = SECTION_HEADER_REGEX.matchEntire(trimmed)
        if (headerMatch != null) {
            currentSection = headerMatch.groupValues[1]
            grouped.getOrPut(currentSection) { mutableListOf() }
            continue
        }
        if (currentSection == "Overview") {
            if (trimmed.startsWith("Time:", ignoreCase = true)) {
                reportTime = trimmed.substringAfter(":").trim()
            }
            continue
        }
        grouped.getOrPut(currentSection) { mutableListOf() }.add(line)
    }

    val sections = grouped.mapNotNull { (rawTitle, lines) ->
        if (lines.isEmpty()) return@mapNotNull null
        var inPermissions = false
        val entries = mutableListOf<DiagEntry>()

        for (rawLine in lines) {
            val isIndented = rawLine.startsWith("  ")
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) continue

            if (!isIndented && trimmed == "Permissions:") {
                inPermissions = true
                continue
            }
            if (!isIndented) {
                inPermissions = false
            }

            if (rawTitle == "SIM") {
                if (trimmed.startsWith("Subscription ") && trimmed.endsWith(":")) simCount++
                if (trimmed.equals("Active subscriptions: none", ignoreCase = true)) sawActiveSubsNone = true
            }

            val colonIdx = trimmed.indexOf(':')
            if (colonIdx > 0 && colonIdx < trimmed.length - 1) {
                val rawKey = trimmed.substring(0, colonIdx).trim()
                val rawValue = trimmed.substring(colonIdx + 1).trim()

                if (rawTitle == "App") {
                    when (rawKey) {
                        "Version" -> appVersion = rawValue
                        "Default SMS handler" -> defaultSms = rawValue.equals("true", ignoreCase = true)
                        "Notifications enabled" -> notificationsEnabled = rawValue.equals("true", ignoreCase = true)
                    }
                    if (inPermissions && rawValue.equals("denied", ignoreCase = true)) {
                        deniedPermissions++
                    }
                } else if (rawTitle == "Data") {
                    when (rawKey) {
                        "Conversations" -> conversationsCount = rawValue
                        "Messages" -> messagesCount = rawValue
                        "Pending crash reports" -> crashCount = rawValue.toIntOrNull() ?: 0
                    }
                }

                val (displayValue, tone) = localizeValue(rawKey, rawValue, inPermissions)
                entries += DiagEntry(
                    rawKey = rawKey,
                    labelAr = translateKey(rawKey, inPermissions),
                    value = displayValue,
                    tone = tone,
                    isTechnical = isTechnicalKey(rawKey)
                )
            } else {
                val label = when {
                    trimmed.startsWith("Subscription ") && trimmed.endsWith(":") ->
                        "شريحة رقم " + trimmed.removePrefix("Subscription ").removeSuffix(":")
                    trimmed.equals("MMS carrier config:", ignoreCase = true) ->
                        "إعدادات MMS من الشبكة"
                    trimmed.equals("Supported modes:", ignoreCase = true) ->
                        "أوضاع الشاشة المدعومة"
                    trimmed.equals("Channels:", ignoreCase = true) ->
                        "قنوات الإشعارات"
                    else -> translateStandaloneLine(trimmed)
                }
                entries += DiagEntry(
                    rawKey = "",
                    labelAr = if (isIndented) "• $label" else label,
                    value = "",
                    tone = when {
                        trimmed.contains("FAILED", ignoreCase = true) -> DiagTone.NEGATIVE
                        trimmed.contains("denied", ignoreCase = true) -> DiagTone.WARNING
                        else -> DiagTone.NEUTRAL
                    },
                    isTechnical = rawTitle == "MMS activity" || rawTitle == "Display"
                )
            }
        }

        if (entries.isEmpty()) return@mapNotNull null
        DiagSection(
            rawTitle = rawTitle,
            titleAr = translateSectionTitle(rawTitle),
            entries = entries,
            defaultExpanded = rawTitle in DEFAULT_EXPANDED_SECTIONS
        )
    }

    val simLabel = when {
        simCount > 0 -> simCount.toString()
        sawActiveSubsNone -> "0"
        else -> "—"
    }

    return ParsedDiagnosticsReport(
        summary = DiagSummary(
            appVersion = appVersion,
            reportTime = reportTime,
            defaultSms = defaultSms,
            notificationsEnabled = notificationsEnabled,
            simCountLabel = simLabel,
            conversationsCount = conversationsCount,
            messagesCount = messagesCount,
            crashCount = crashCount,
            deniedPermissions = deniedPermissions
        ),
        sections = sections
    )
}

private val DEFAULT_EXPANDED_SECTIONS = setOf("App", "System", "Data", "SIM")

private fun translateSectionTitle(rawTitle: String): String = when (rawTitle) {
    "App" -> "التطبيق والإعدادات"
    "Device" -> "الجهاز والنظام"
    "System" -> "الذاكرة والتخزين والبطارية"
    "Data" -> "قاعدة البيانات والرسائل"
    "Transfers" -> "الاستيراد والتصدير"
    "Backup" -> "النسخ الاحتياطي التلقائي"
    "SIM" -> "الشرائح والشبكة"
    "MMS" -> "رسائل الوسائط (MMS)"
    "MMS downloads" -> "تنزيلات MMS"
    "MMS activity" -> "سجل نشاط MMS"
    "Display" -> "الشاشة ومعدل التحديث"
    else -> rawTitle
}

private fun translateKey(rawKey: String, isPermission: Boolean): String {
    if (isPermission) {
        return when (rawKey) {
            "SEND_SMS" -> "إرسال الرسائل (SEND_SMS)"
            "RECEIVE_SMS" -> "استقبال الرسائل (RECEIVE_SMS)"
            "READ_SMS" -> "قراءة الرسائل (READ_SMS)"
            "READ_CONTACTS" -> "جهات الاتصال (READ_CONTACTS)"
            "READ_PHONE_STATE" -> "حالة الهاتف والشريحة"
            "POST_NOTIFICATIONS" -> "عرض الإشعارات"
            else -> rawKey
        }
    }
    return when (rawKey) {
        "Version" -> "الإصدار"
        "Package" -> "اسم الحزمة"
        "Target SDK" -> "إصدار SDK المستهدف"
        "First install" -> "تاريخ أول تثبيت"
        "Last update" -> "آخر تحديث"
        "Default SMS handler" -> "تطبيق الرسائل الافتراضي"
        "Locale" -> "اللغة المحلية"
        "Time zone" -> "المنطقة الزمنية"
        "Theme mode" -> "وضع المظهر"
        "Calendar" -> "التقويم"
        "Calendar sample" -> "نموذج التاريخ"
        "Resolved page colour" -> "لون الخلفية الفعلي"
        "Resolved start-chat page" -> "خلفية بدء المحادثة"
        "Resolved Start chat colours" -> "ألوان زر بدء المحادثة"
        "Back-to-top entry" -> "حركة زر العودة للأعلى"
        "Avatar ink" -> "لون أيقونة الصورة"
        "Font" -> "الخط المستخدم"
        "Accessibility mode" -> "وضع تسهيل الاستخدام"
        "Font scale" -> "حجم الخط"
        "Bold text" -> "نص عريض"
        "High contrast" -> "تباين عالٍ"
        "Reduce motion" -> "تقليل الحركة"
        "Larger touch targets" -> "أهداف لمس أكبر"
        "Notifications enabled" -> "الإشعارات"
        "Full-screen intent" -> "تنبيه ملء الشاشة"
        "Voice note" -> "الرسائل الصوتية"
        "Last voice note" -> "آخر رسالة صوتية"
        "Channel importance" -> "أهمية القناة الرئيسية"
        "Bubbles enabled" -> "الفقاعات العائمة"
        "Bubbles" -> "قنوات الفقاعات"
        "Bubble shortcuts" -> "اختصارات الفقاعات"
        "Bubble icons" -> "أيقونات الفقاعات"
        "Keyguard locked" -> "الشاشة مقفلة حالياً"
        "Wake screen for new messages" -> "إيقاظ الشاشة للرسائل"
        "Send sound" -> "صوت الإرسال"
        "Receive sound" -> "صوت الاستقبال"
        "Privacy mode" -> "وضع الخصوصية"
        "App lock" -> "قفل التطبيق"
        "Drafts" -> "المسودات"
        "Blocked keywords" -> "الكلمات المحظورة"
        "Android" -> "إصدار أندرويد"
        "Incremental" -> "الإصدار الفرعي"
        "Security patch" -> "التصحيح الأمني"
        "Base OS" -> "النظام الأساسي"
        "Model" -> "الطراز"
        "Device" -> "الرمز التعريفي للجهاز"
        "Product" -> "المنتج"
        "Hardware" -> "العتاد"
        "Board" -> "اللوحة"
        "Bootloader" -> "محمل الإقلاع"
        "Build ID" -> "معرّف البناء"
        "Build display" -> "اسم البناء"
        "Build type" -> "نوع البناء"
        "Build tags" -> "وسوم البناء"
        "Build host" -> "خادم البناء"
        "Build user" -> "مستخدم البناء"
        "ABIs" -> "المعماريات المدعومة"
        "ABIs 32" -> "معماريات 32-بت"
        "ABIs 64" -> "معماريات 64-بت"
        "Build time" -> "وقت البناء"
        "Emulator" -> "يعمل على محاكي"
        "Kernel" -> "النواة (Kernel)"
        "Java VM" -> "آلة جافا الافتراضية"
        "CPU cores" -> "عدد أنوية المعالج"
        "Fingerprint" -> "بصمة النظام"
        "Memory" -> "الذاكرة العشوائية (RAM)"
        "Low memory" -> "ضغط ذاكرة منخفض"
        "App heap" -> "ذاكرة التطبيق"
        "Storage" -> "مساحة التخزين"
        "Battery" -> "البطارية"
        "Conversations" -> "عدد المحادثات"
        "Messages" -> "عدد الرسائل"
        "Database size" -> "حجم قاعدة البيانات"
        "Pending crash reports" -> "تقارير أعطال معلقة"
        "Recorded runs" -> "العمليات المسجلة"
        "Periodic backup" -> "النسخ الاحتياطي الدوري"
        "Last automatic backup" -> "آخر نسخ تلقائي"
        "detail" -> "التفاصيل"
        "Retry pending" -> "إعادة المحاولة معلقة"
        "READ_PHONE_STATE granted" -> "صلاحية قراءة حالة الشريحة"
        "Multi-SIM" -> "شرائح متعددة"
        "Selected subscriptionId" -> "الشريحة المختارة"
        "Active subscriptions" -> "الشرائح النشطة"
        "slotIndex" -> "رقم المنفذ"
        "carrierName" -> "اسم المشغل"
        "displayName" -> "الاسم الظاهر"
        "mccMnc" -> "رمز الشبكة (MCC/MNC)"
        "countryIso" -> "رمز الدولة"
        "embedded" -> "شريحة مدمجة (eSIM)"
        "Imported" -> "المستوردة محلياً"
        "Provider MMS" -> "MMS في مزود النظام"
        "Groups" -> "المجموعات"
        "Current mode" -> "الوضع الحالي"
        "Density" -> "كثافة الشاشة"
        "Preferred display mode id" -> "معرّف الوضع المفضل"
        else -> rawKey
    }
}

private fun localizeValue(rawKey: String, rawValue: String, isPermission: Boolean): Pair<String, DiagTone> {
    val lower = rawValue.lowercase()
    if (isPermission || rawKey == "Full-screen intent") {
        return when (lower) {
            "granted" -> "مسموح" to DiagTone.POSITIVE
            "denied" -> "مرفوض" to DiagTone.NEGATIVE
            else -> rawValue to DiagTone.NEUTRAL
        }
    }
    if (rawKey == "Pending crash reports") {
        val count = rawValue.toIntOrNull() ?: 0
        return rawValue to if (count > 0) DiagTone.WARNING else DiagTone.POSITIVE
    }
    if (rawKey == "Default SMS handler" || rawKey == "Notifications enabled" || rawKey == "READ_PHONE_STATE granted") {
        return when (lower) {
            "true" -> "مفعّل" to DiagTone.POSITIVE
            "false" -> "غير مفعّل" to DiagTone.NEGATIVE
            else -> rawValue to DiagTone.NEUTRAL
        }
    }
    if (rawKey == "Low memory") {
        return when (lower) {
            "true" -> "نعم (تنبيه)" to DiagTone.WARNING
            "false" -> "لا (طبيعي)" to DiagTone.POSITIVE
            else -> rawValue to DiagTone.NEUTRAL
        }
    }
    return when (lower) {
        "true" -> "نعم" to DiagTone.POSITIVE
        "false" -> "لا" to DiagTone.NEUTRAL
        "yes" -> "نعم" to DiagTone.POSITIVE
        "no" -> "لا" to DiagTone.NEUTRAL
        "off" -> "متوقف" to DiagTone.NEUTRAL
        "none" -> "لا يوجد" to DiagTone.NEUTRAL
        "none created yet" -> "لم تُنشأ بعد" to DiagTone.NEUTRAL
        "none published" -> "لا يوجد" to DiagTone.NEUTRAL
        "no channel allows them" -> "لا توجد قناة تسمح بها" to DiagTone.NEUTRAL
        "unknown" -> "غير معروف" to DiagTone.NEUTRAL
        "will wake" -> "سيوقظ الشاشة" to DiagTone.POSITIVE
        "headsup only" -> "تنبيه علوي فقط" to DiagTone.NEUTRAL
        "unavailable" -> "غير متوفر" to DiagTone.WARNING
        else -> {
            val tone = when {
                rawValue.contains("FAILED", ignoreCase = true) -> DiagTone.NEGATIVE
                rawValue.endsWith(" ok", ignoreCase = true) -> DiagTone.POSITIVE
                else -> DiagTone.NEUTRAL
            }
            rawValue to tone
        }
    }
}

private fun translateStandaloneLine(line: String): String = when (line) {
    "No imports or exports recorded" -> "لا توجد عمليات استيراد أو تصدير مسجلة"
    "Nothing is waiting to be downloaded." -> "لا توجد رسائل MMS بانتظار التنزيل."
    "No MMS events recorded this session." -> "لا توجد أحداث MMS مسجلة خلال هذه الجلسة."
    "A denied full-screen intent means no app can wake this screen for a message." ->
        "صلاحية ملء الشاشة مرفوضة، لذلك لا يمكن للتطبيق إيقاظ الشاشة عند وصول رسالة."
    "Check Settings > Notifications for a full-screen/full app access toggle." ->
        "راجع الإعدادات > الإشعارات لتفعيل تنبيهات ملء الشاشة."
    "Waking is also gated by the channel importance and Do Not Disturb above." ->
        "يعتمد إيقاظ الشاشة أيضاً على أهمية قناة الإشعار ووضع عدم الإزعاج."
    else -> line
}

private fun isTechnicalKey(rawKey: String): Boolean = rawKey in setOf(
    "Package", "Fingerprint", "Build ID", "Build display", "Kernel", "Java VM",
    "Resolved page colour", "Resolved start-chat page", "Resolved Start chat colours",
    "Avatar ink", "Current mode", "Density", "ABIs", "ABIs 32", "ABIs 64",
    "Memory", "App heap", "Storage", "Version", "First install", "Last update",
    "Build time", "mccMnc", "Selected subscriptionId", "Last voice note"
)
