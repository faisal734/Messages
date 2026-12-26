package com.anindra.messages.data

enum class ConversationListLayout(val key: String, val labelAr: String) {
    CLASSIC("classic", "كلاسيكي مسطح"),
    CARDS("cards", "بطاقات منفصلة"),
    COMPACT("compact", "مضغوط احترافي"),
    GLASS("glass", "زجاجي عائم");

    companion object {
        fun fromKey(key: String?): ConversationListLayout =
            entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}

enum class UnreadHighlightStyle(val key: String, val labelAr: String) {
    BOLD("bold", "خط عريض"),
    COLOR("color", "تلوين البطاقة"),
    DOT("dot", "نقطة جانبية"),
    ACCENT_BAR("accent_bar", "شريط جانبي");

    companion object {
        fun fromKey(key: String?): UnreadHighlightStyle =
            entries.firstOrNull { it.key == key } ?: BOLD
    }
}

enum class ListTimePosition(val key: String, val labelAr: String) {
    TOP_END("top_end", "أعلى الجانب"),
    BOTTOM_END("bottom_end", "أسفل الجانب"),
    INLINE("inline", "بجانب الاسم");

    companion object {
        fun fromKey(key: String?): ListTimePosition =
            entries.firstOrNull { it.key == key } ?: TOP_END
    }
}

/**
 * Extensive visual customization for the Conversations list screen.
 * Any null color defers automatically to the active Material 3 ColorScheme.
 */
data class ListStyle(
    val layout: ConversationListLayout = ConversationListLayout.CLASSIC,
    val cardCornerDp: Int = 16,
    val cardSpacingDp: Int = 4,
    val cardPaddingV: Int = 13,
    val cardElevationDp: Int = 0,
    val borderEnabled: Boolean = false,
    val borderWidthDp: Float = 1f,
    val cardAlphaPercent: Int = 100,
    val showAvatars: Boolean = true,
    val showDividers: Boolean = false,
    val previewLines: Int = 1,
    val timePosition: ListTimePosition = ListTimePosition.TOP_END,
    val unreadHighlight: UnreadHighlightStyle = UnreadHighlightStyle.BOLD,
    val showSimBadge: Boolean = true,
    val showMessageCount: Boolean = true,
    val nameScalePercent: Int = 100,
    val snippetScalePercent: Int = 100,
    val boldNames: Boolean = false,
    val pageBgArgb: Long? = null,
    val pageBgEndArgb: Long? = null,
    val rowBgArgb: Long? = null,
    val unreadRowBgArgb: Long? = null,
    val pinnedRowBgArgb: Long? = null,
    val borderArgb: Long? = null,
    val dividerArgb: Long? = null,
    val titleArgb: Long? = null,
    val snippetArgb: Long? = null,
    val timeArgb: Long? = null,
    val unreadBadgeBgArgb: Long? = null,
    val unreadBadgeTextArgb: Long? = null,
    val headerBgArgb: Long? = null,
    val searchBgArgb: Long? = null,
    val fabBgArgb: Long? = null,
    val fabIconArgb: Long? = null
) {
    val isDefault: Boolean get() = this == DEFAULT

    fun toJson(): String = StyleCodec.encode(
        linkedMapOf(
            "layout" to layout.key,
            "cardCornerDp" to cardCornerDp,
            "cardSpacingDp" to cardSpacingDp,
            "cardPaddingV" to cardPaddingV,
            "cardElevationDp" to cardElevationDp,
            "borderEnabled" to borderEnabled,
            "borderWidthDp" to borderWidthDp,
            "cardAlphaPercent" to cardAlphaPercent,
            "showAvatars" to showAvatars,
            "showDividers" to showDividers,
            "previewLines" to previewLines,
            "timePosition" to timePosition.key,
            "unreadHighlight" to unreadHighlight.key,
            "showSimBadge" to showSimBadge,
            "showMessageCount" to showMessageCount,
            "nameScalePercent" to nameScalePercent,
            "snippetScalePercent" to snippetScalePercent,
            "boldNames" to boldNames,
            "pageBgArgb" to pageBgArgb,
            "pageBgEndArgb" to pageBgEndArgb,
            "rowBgArgb" to rowBgArgb,
            "unreadRowBgArgb" to unreadRowBgArgb,
            "pinnedRowBgArgb" to pinnedRowBgArgb,
            "borderArgb" to borderArgb,
            "dividerArgb" to dividerArgb,
            "titleArgb" to titleArgb,
            "snippetArgb" to snippetArgb,
            "timeArgb" to timeArgb,
            "unreadBadgeBgArgb" to unreadBadgeBgArgb,
            "unreadBadgeTextArgb" to unreadBadgeTextArgb,
            "headerBgArgb" to headerBgArgb,
            "searchBgArgb" to searchBgArgb,
            "fabBgArgb" to fabBgArgb,
            "fabIconArgb" to fabIconArgb
        )
    )

    companion object {
        val DEFAULT = ListStyle()

        fun fromJson(raw: String?): ListStyle {
            val m = StyleCodec.decode(raw)
            if (m.isEmpty()) return DEFAULT
            return ListStyle(
                layout = ConversationListLayout.fromKey(m["layout"]),
                cardCornerDp = (m["cardCornerDp"]?.toIntOrNull() ?: 16).coerceIn(0, 28),
                cardSpacingDp = (m["cardSpacingDp"]?.toIntOrNull() ?: 4).coerceIn(0, 16),
                cardPaddingV = (m["cardPaddingV"]?.toIntOrNull() ?: 13).coerceIn(6, 22),
                cardElevationDp = (m["cardElevationDp"]?.toIntOrNull() ?: 0).coerceIn(0, 8),
                borderEnabled = m["borderEnabled"]?.toBooleanStrictOrNull() ?: false,
                borderWidthDp = (m["borderWidthDp"]?.toFloatOrNull() ?: 1f).coerceIn(0.5f, 3f),
                cardAlphaPercent = (m["cardAlphaPercent"]?.toIntOrNull() ?: 100).coerceIn(35, 100),
                showAvatars = m["showAvatars"]?.toBooleanStrictOrNull() ?: true,
                showDividers = m["showDividers"]?.toBooleanStrictOrNull() ?: false,
                previewLines = (m["previewLines"]?.toIntOrNull() ?: 1).coerceIn(1, 3),
                timePosition = ListTimePosition.fromKey(m["timePosition"]),
                unreadHighlight = UnreadHighlightStyle.fromKey(m["unreadHighlight"]),
                showSimBadge = m["showSimBadge"]?.toBooleanStrictOrNull() ?: true,
                showMessageCount = m["showMessageCount"]?.toBooleanStrictOrNull() ?: true,
                nameScalePercent = (m["nameScalePercent"]?.toIntOrNull() ?: 100).coerceIn(85, 130),
                snippetScalePercent = (m["snippetScalePercent"]?.toIntOrNull() ?: 100).coerceIn(85, 125),
                boldNames = m["boldNames"]?.toBooleanStrictOrNull() ?: false,
                pageBgArgb = m["pageBgArgb"]?.toLongOrNull(),
                pageBgEndArgb = m["pageBgEndArgb"]?.toLongOrNull(),
                rowBgArgb = m["rowBgArgb"]?.toLongOrNull(),
                unreadRowBgArgb = m["unreadRowBgArgb"]?.toLongOrNull(),
                pinnedRowBgArgb = m["pinnedRowBgArgb"]?.toLongOrNull(),
                borderArgb = m["borderArgb"]?.toLongOrNull(),
                dividerArgb = m["dividerArgb"]?.toLongOrNull(),
                titleArgb = m["titleArgb"]?.toLongOrNull(),
                snippetArgb = m["snippetArgb"]?.toLongOrNull(),
                timeArgb = m["timeArgb"]?.toLongOrNull(),
                unreadBadgeBgArgb = m["unreadBadgeBgArgb"]?.toLongOrNull(),
                unreadBadgeTextArgb = m["unreadBadgeTextArgb"]?.toLongOrNull(),
                headerBgArgb = m["headerBgArgb"]?.toLongOrNull(),
                searchBgArgb = m["searchBgArgb"]?.toLongOrNull(),
                fabBgArgb = m["fabBgArgb"]?.toLongOrNull(),
                fabIconArgb = m["fabIconArgb"]?.toLongOrNull()
            )
        }
    }
}

data class ListStylePreset(
    val key: String,
    val nameAr: String,
    val descriptionAr: String,
    val style: ListStyle
)

object ListStylePresets {
    val all: List<ListStylePreset> = listOf(
        ListStylePreset(
            key = "default",
            nameAr = "افتراضي M3",
            descriptionAr = "تصميم نظيف ومتوازن",
            style = ListStyle.DEFAULT
        ),
        ListStylePreset(
            key = "amoled",
            nameAr = "AMOLED ليلي",
            descriptionAr = "أسود نقي مع حدود هادئة",
            style = ListStyle(
                layout = ConversationListLayout.CARDS,
                cardCornerDp = 18,
                cardSpacingDp = 6,
                cardPaddingV = 12,
                borderEnabled = true,
                borderWidthDp = 0.75f,
                pageBgArgb = 0xFF000000L,
                rowBgArgb = 0xFF0E0F12L,
                unreadRowBgArgb = 0xFF151B28L,
                pinnedRowBgArgb = 0xFF14161BL,
                borderArgb = 0xFF262A34L,
                titleArgb = 0xFFF3F4F6L,
                snippetArgb = 0xFF9CA3AFL,
                timeArgb = 0xFF8B95A5L,
                unreadBadgeBgArgb = 0xFF38BDF8L,
                unreadBadgeTextArgb = 0xFF04111CL,
                headerBgArgb = 0xFF000000L,
                searchBgArgb = 0xFF16181FL,
                fabBgArgb = 0xFF38BDF8L,
                fabIconArgb = 0xFF04111CL,
                unreadHighlight = UnreadHighlightStyle.ACCENT_BAR
            )
        ),
        ListStylePreset(
            key = "pastel_cards",
            nameAr = "بطاقات باستيل",
            descriptionAr = "ألوان ناعمة ومريحة للعين",
            style = ListStyle(
                layout = ConversationListLayout.CARDS,
                cardCornerDp = 22,
                cardSpacingDp = 8,
                cardPaddingV = 14,
                cardElevationDp = 1,
                borderEnabled = true,
                borderWidthDp = 0.75f,
                pageBgArgb = 0xFFF6F4FFL,
                pageBgEndArgb = 0xFFFDF2F8L,
                rowBgArgb = 0xFFFFFFFFL,
                unreadRowBgArgb = 0xFFEDE9FEL,
                pinnedRowBgArgb = 0xFFFFF7EDL,
                borderArgb = 0xFFE5DEFFL,
                titleArgb = 0xFF1E1B4BL,
                snippetArgb = 0xFF6B7280L,
                timeArgb = 0xFF7C3AEDL,
                unreadBadgeBgArgb = 0xFF7C3AEDL,
                unreadBadgeTextArgb = 0xFFFFFFFFL,
                searchBgArgb = 0xFFFFFFFFL,
                fabBgArgb = 0xFF7C3AEDL,
                fabIconArgb = 0xFFFFFFFFL,
                previewLines = 2,
                unreadHighlight = UnreadHighlightStyle.COLOR
            )
        ),
        ListStylePreset(
            key = "glass_modern",
            nameAr = "زجاجي حديث",
            descriptionAr = "بطاقات شفافة فوق تدرج",
            style = ListStyle(
                layout = ConversationListLayout.GLASS,
                cardCornerDp = 24,
                cardSpacingDp = 8,
                cardPaddingV = 13,
                borderEnabled = true,
                borderWidthDp = 1f,
                cardAlphaPercent = 76,
                pageBgArgb = 0xFF0F172AL,
                pageBgEndArgb = 0xFF134E4AL,
                rowBgArgb = 0xFF1E293BL,
                unreadRowBgArgb = 0xFF1D4ED8L,
                pinnedRowBgArgb = 0xFF0F766EL,
                borderArgb = 0xFF64748BL,
                titleArgb = 0xFFF8FAFCL,
                snippetArgb = 0xFFCBD5E1L,
                timeArgb = 0xFF94A3B8L,
                unreadBadgeBgArgb = 0xFF2DD4BFL,
                unreadBadgeTextArgb = 0xFF042F2EL,
                headerBgArgb = 0xFF0F172AL,
                searchBgArgb = 0xFF1E293BL,
                fabBgArgb = 0xFF2DD4BFL,
                fabIconArgb = 0xFF042F2EL,
                unreadHighlight = UnreadHighlightStyle.DOT
            )
        ),
        ListStylePreset(
            key = "compact_pro",
            nameAr = "مضغوط احترافي",
            descriptionAr = "كثافة عالية مع فواصل دقيقة",
            style = ListStyle(
                layout = ConversationListLayout.COMPACT,
                cardCornerDp = 8,
                cardSpacingDp = 0,
                cardPaddingV = 8,
                showDividers = true,
                showMessageCount = false,
                nameScalePercent = 95,
                snippetScalePercent = 92,
                boldNames = true,
                timePosition = ListTimePosition.INLINE,
                unreadHighlight = UnreadHighlightStyle.ACCENT_BAR
            )
        )
    )
}
