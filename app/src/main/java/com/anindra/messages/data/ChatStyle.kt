package com.anindra.messages.data

import com.anindra.messages.ui.BubbleCorners
import com.anindra.messages.ui.BubblePosition
import com.anindra.messages.ui.bubbleCorners

/**
 * Per-conversation bubble geometry presets. Corner calculation stays anchored on
 * [BubblePosition] and direction so grouped runs remain visually cohesive.
 */
enum class BubbleShapeStyle(val key: String) {
    ROUNDED("rounded"),
    SOFT("soft"),
    SHARP("sharp"),
    LEAF("leaf"),
    PILL("pill"),
    TAIL("tail"),
    OUTLINE("outline"),
    CUT("cut");

    val isOutlined: Boolean get() = this == OUTLINE
    val isCutCorner: Boolean get() = this == CUT

    fun corners(position: BubblePosition, isMe: Boolean): BubbleCorners = when (this) {
        ROUNDED, OUTLINE -> bubbleCorners(position, isMe)
        SOFT -> {
            val outer = 24f
            val tail = 6f
            val joined = 12f
            when (position) {
                BubblePosition.SINGLE, BubblePosition.FIRST ->
                    if (isMe) BubbleCorners(outer, outer, outer, tail)
                    else BubbleCorners(outer, outer, tail, outer)
                BubblePosition.MIDDLE ->
                    if (isMe) BubbleCorners(outer, joined, outer, joined)
                    else BubbleCorners(joined, outer, joined, outer)
                BubblePosition.LAST ->
                    if (isMe) BubbleCorners(outer, tail, outer, outer)
                    else BubbleCorners(tail, outer, outer, outer)
            }
        }
        SHARP -> {
            val outer = 6f
            val inner = 2f
            when (position) {
                BubblePosition.SINGLE, BubblePosition.FIRST ->
                    if (isMe) BubbleCorners(outer, outer, outer, inner)
                    else BubbleCorners(outer, outer, inner, outer)
                BubblePosition.MIDDLE ->
                    if (isMe) BubbleCorners(outer, inner, outer, inner)
                    else BubbleCorners(inner, outer, inner, outer)
                BubblePosition.LAST ->
                    if (isMe) BubbleCorners(outer, inner, outer, outer)
                    else BubbleCorners(inner, outer, outer, outer)
            }
        }
        LEAF -> {
            val big = 22f
            val cut = 4f
            when (position) {
                BubblePosition.SINGLE ->
                    if (isMe) BubbleCorners(big, cut, big, big)
                    else BubbleCorners(cut, big, big, big)
                BubblePosition.FIRST ->
                    if (isMe) BubbleCorners(big, cut, big, cut)
                    else BubbleCorners(cut, big, cut, big)
                BubblePosition.MIDDLE ->
                    if (isMe) BubbleCorners(big, cut, big, cut)
                    else BubbleCorners(cut, big, cut, big)
                BubblePosition.LAST ->
                    if (isMe) BubbleCorners(big, cut, big, big)
                    else BubbleCorners(cut, big, big, big)
            }
        }
        PILL -> {
            val outer = 28f
            val joined = 10f
            when (position) {
                BubblePosition.SINGLE -> BubbleCorners(outer, outer, outer, outer)
                BubblePosition.FIRST ->
                    if (isMe) BubbleCorners(outer, outer, outer, joined)
                    else BubbleCorners(outer, outer, joined, outer)
                BubblePosition.MIDDLE ->
                    if (isMe) BubbleCorners(outer, joined, outer, joined)
                    else BubbleCorners(joined, outer, joined, outer)
                BubblePosition.LAST ->
                    if (isMe) BubbleCorners(outer, joined, outer, outer)
                    else BubbleCorners(joined, outer, outer, outer)
            }
        }
        TAIL -> {
            val outer = 18f
            val tail = 2f
            val joined = 7f
            when (position) {
                BubblePosition.SINGLE, BubblePosition.LAST ->
                    if (isMe) BubbleCorners(outer, outer, outer, tail)
                    else BubbleCorners(outer, outer, tail, outer)
                BubblePosition.FIRST ->
                    if (isMe) BubbleCorners(outer, outer, outer, joined)
                    else BubbleCorners(outer, outer, joined, outer)
                BubblePosition.MIDDLE ->
                    if (isMe) BubbleCorners(outer, joined, outer, joined)
                    else BubbleCorners(joined, outer, joined, outer)
            }
        }
        CUT -> {
            val outer = 14f
            val inner = 4f
            when (position) {
                BubblePosition.SINGLE, BubblePosition.FIRST ->
                    if (isMe) BubbleCorners(outer, outer, outer, inner)
                    else BubbleCorners(outer, outer, inner, outer)
                BubblePosition.MIDDLE ->
                    if (isMe) BubbleCorners(outer, inner, outer, inner)
                    else BubbleCorners(inner, outer, inner, outer)
                BubblePosition.LAST ->
                    if (isMe) BubbleCorners(outer, inner, outer, outer)
                    else BubbleCorners(inner, outer, outer, outer)
            }
        }
    }

    companion object {
        fun fromKey(key: String?): BubbleShapeStyle =
            entries.firstOrNull { it.key == key } ?: ROUNDED
    }
}

enum class ChatLayoutMode(val key: String, val labelAr: String) {
    BUBBLES("bubbles", "فقاعات"),
    FLAT("flat", "مسطّح"),
    ACCENT_BAR("accent_bar", "شريط جانبي"),
    GLASS("glass", "زجاجي");

    companion object {
        fun fromKey(key: String?): ChatLayoutMode =
            entries.firstOrNull { it.key == key } ?: BUBBLES
    }
}

enum class ComposerVisualStyle(val key: String, val labelAr: String) {
    FLOATING_PILL("floating_pill", "دائري عائم"),
    COMPACT_BAR("compact_bar", "شريط مدمج"),
    GLASS("glass", "زجاجي"),
    TRANSPARENT("transparent", "شفاف");

    companion object {
        fun fromKey(key: String?): ComposerVisualStyle =
            entries.firstOrNull { it.key == key } ?: FLOATING_PILL
    }
}

enum class DateDividerStyle(val key: String, val labelAr: String) {
    PILL("pill", "كبسولة"),
    LINE("line", "خط رفيع"),
    MINIMAL("minimal", "بسيط");

    companion object {
        fun fromKey(key: String?): DateDividerStyle =
            entries.firstOrNull { it.key == key } ?: PILL
    }
}

enum class BubbleMetaPlacement(val key: String, val labelAr: String) {
    AUTO("auto", "تلقائي"),
    INSIDE("inside", "داخل الفقاعة"),
    BELOW("below", "أسفل الفقاعة"),
    TAP_ONLY("tap_only", "عند الضغط فقط");

    companion object {
        fun fromKey(key: String?): BubbleMetaPlacement =
            entries.firstOrNull { it.key == key } ?: AUTO
    }
}

/** Named swatch for per-conversation bubble or accent colors. */
data class ChatColorPreset(
    val key: String,
    val argb: Long
)

/**
 * Per-conversation appearance override. Empty/default keys and null custom ARGBs
 * defer to the active Material 3 color scheme and standard bubble shape.
 */
data class ChatStyle(
    val outgoingKey: String = DEFAULT_KEY,
    val incomingKey: String = DEFAULT_KEY,
    val accentKey: String = DEFAULT_KEY,
    val shape: BubbleShapeStyle = BubbleShapeStyle.ROUNDED,
    val gradientBubbles: Boolean = false,
    val wallpaper: WallpaperConfig = WallpaperConfig(),
    val borderEnabled: Boolean = false,
    val borderKey: String = DEFAULT_KEY,
    val textKey: String = DEFAULT_KEY,
    val notificationIcon: NotificationIconStyle = NotificationIconStyle.DEFAULT,
    // Extended flexible controls (v2)
    val layoutMode: ChatLayoutMode = ChatLayoutMode.BUBBLES,
    val composerStyle: ComposerVisualStyle = ComposerVisualStyle.FLOATING_PILL,
    val dateDividerStyle: DateDividerStyle = DateDividerStyle.PILL,
    val metaPlacement: BubbleMetaPlacement = BubbleMetaPlacement.AUTO,
    val customCornerDp: Int = -1,
    val borderWidthDp: Float = 1.5f,
    val bubbleAlphaPercent: Int = 100,
    val maxBubbleWidthPercent: Int = 80,
    val messageGapDp: Int = 3,
    val bubblePaddingH: Int = 14,
    val bubblePaddingV: Int = 9,
    val fontScalePercent: Int = 100,
    val lineHeightPercent: Int = 100,
    val fontWeightBold: Boolean = false,
    val outgoingCustomArgb: Long? = null,
    val outgoingGradientEndArgb: Long? = null,
    val incomingCustomArgb: Long? = null,
    val incomingGradientEndArgb: Long? = null,
    val outgoingTextCustomArgb: Long? = null,
    val incomingTextCustomArgb: Long? = null,
    val accentCustomArgb: Long? = null,
    val borderCustomArgb: Long? = null,
    val linkCustomArgb: Long? = null,
    val quoteBgCustomArgb: Long? = null,
    val metaCustomArgb: Long? = null,
    val bgColorCustomArgb: Long? = null,
    val bgGradientEndArgb: Long? = null,
    val topBarBgCustomArgb: Long? = null,
    val composerBgCustomArgb: Long? = null,
    val sendButtonBgCustomArgb: Long? = null
) {
    val hasExtendedOverrides: Boolean
        get() = layoutMode != ChatLayoutMode.BUBBLES ||
            composerStyle != ComposerVisualStyle.FLOATING_PILL ||
            dateDividerStyle != DateDividerStyle.PILL ||
            metaPlacement != BubbleMetaPlacement.AUTO ||
            customCornerDp >= 0 ||
            borderWidthDp != 1.5f ||
            bubbleAlphaPercent != 100 ||
            maxBubbleWidthPercent != 80 ||
            messageGapDp != 3 ||
            bubblePaddingH != 14 ||
            bubblePaddingV != 9 ||
            fontScalePercent != 100 ||
            lineHeightPercent != 100 ||
            fontWeightBold ||
            outgoingCustomArgb != null ||
            outgoingGradientEndArgb != null ||
            incomingCustomArgb != null ||
            incomingGradientEndArgb != null ||
            outgoingTextCustomArgb != null ||
            incomingTextCustomArgb != null ||
            accentCustomArgb != null ||
            borderCustomArgb != null ||
            linkCustomArgb != null ||
            quoteBgCustomArgb != null ||
            metaCustomArgb != null ||
            bgColorCustomArgb != null ||
            bgGradientEndArgb != null ||
            topBarBgCustomArgb != null ||
            composerBgCustomArgb != null ||
            sendButtonBgCustomArgb != null

    val isDefault: Boolean
        get() = outgoingKey == DEFAULT_KEY &&
            incomingKey == DEFAULT_KEY &&
            accentKey == DEFAULT_KEY &&
            shape == BubbleShapeStyle.ROUNDED &&
            !gradientBubbles &&
            !wallpaper.hasVisual &&
            !borderEnabled &&
            borderKey == DEFAULT_KEY &&
            textKey == DEFAULT_KEY &&
            notificationIcon == NotificationIconStyle.DEFAULT &&
            !hasExtendedOverrides

    val outgoingArgb: Long?
        get() = outgoingCustomArgb ?: ChatStylePalette.outgoingColor(outgoingKey)

    val incomingArgb: Long?
        get() = incomingCustomArgb ?: ChatStylePalette.incomingColor(incomingKey)

    val accentArgb: Long?
        get() = accentCustomArgb ?: ChatStylePalette.accentColor(accentKey)

    val borderArgb: Long?
        get() = borderCustomArgb ?: ChatStylePalette.borderColor(borderKey)

    val textArgb: Long?
        get() = ChatStylePalette.textColor(textKey)

    fun resolvedOutgoingTextArgb(): Long? = outgoingTextCustomArgb ?: textArgb

    fun resolvedIncomingTextArgb(): Long? = incomingTextCustomArgb ?: textArgb

    fun resolvedCorners(position: BubblePosition, isMe: Boolean): BubbleCorners {
        if (customCornerDp < 0) {
            return if (layoutMode == ChatLayoutMode.FLAT) {
                val outer = 6f
                val inner = 3f
                when (position) {
                    BubblePosition.SINGLE -> BubbleCorners(outer, outer, outer, outer)
                    BubblePosition.FIRST -> if (isMe) BubbleCorners(outer, outer, outer, inner) else BubbleCorners(outer, outer, inner, outer)
                    BubblePosition.MIDDLE -> if (isMe) BubbleCorners(outer, inner, outer, inner) else BubbleCorners(inner, outer, inner, outer)
                    BubblePosition.LAST -> if (isMe) BubbleCorners(outer, inner, outer, outer) else BubbleCorners(inner, outer, outer, outer)
                }
            } else {
                shape.corners(position, isMe)
            }
        }
        val outer = customCornerDp.coerceIn(0, 32).toFloat()
        val joined = (outer * 0.42f).coerceIn(2f, outer)
        val tail = (outer * 0.22f).coerceIn(2f, outer)
        return when (position) {
            BubblePosition.SINGLE -> if (isMe) BubbleCorners(outer, outer, outer, tail) else BubbleCorners(outer, outer, tail, outer)
            BubblePosition.FIRST -> if (isMe) BubbleCorners(outer, outer, outer, joined) else BubbleCorners(outer, outer, joined, outer)
            BubblePosition.MIDDLE -> if (isMe) BubbleCorners(outer, joined, outer, joined) else BubbleCorners(joined, outer, joined, outer)
            BubblePosition.LAST -> if (isMe) BubbleCorners(outer, joined, outer, outer) else BubbleCorners(joined, outer, outer, outer)
        }
    }

    fun toExtendedJson(): String = StyleCodec.encode(
        linkedMapOf(
            "outgoingKey" to outgoingKey,
            "incomingKey" to incomingKey,
            "accentKey" to accentKey,
            "shape" to shape.key,
            "gradientBubbles" to gradientBubbles,
            "borderEnabled" to borderEnabled,
            "borderKey" to borderKey,
            "textKey" to textKey,
            "notificationIcon" to notificationIcon.key,
            "layoutMode" to layoutMode.key,
            "composerStyle" to composerStyle.key,
            "dateDividerStyle" to dateDividerStyle.key,
            "metaPlacement" to metaPlacement.key,
            "customCornerDp" to customCornerDp,
            "borderWidthDp" to borderWidthDp,
            "bubbleAlphaPercent" to bubbleAlphaPercent,
            "maxBubbleWidthPercent" to maxBubbleWidthPercent,
            "messageGapDp" to messageGapDp,
            "bubblePaddingH" to bubblePaddingH,
            "bubblePaddingV" to bubblePaddingV,
            "fontScalePercent" to fontScalePercent,
            "lineHeightPercent" to lineHeightPercent,
            "fontWeightBold" to fontWeightBold,
            "outgoingCustomArgb" to outgoingCustomArgb,
            "outgoingGradientEndArgb" to outgoingGradientEndArgb,
            "incomingCustomArgb" to incomingCustomArgb,
            "incomingGradientEndArgb" to incomingGradientEndArgb,
            "outgoingTextCustomArgb" to outgoingTextCustomArgb,
            "incomingTextCustomArgb" to incomingTextCustomArgb,
            "accentCustomArgb" to accentCustomArgb,
            "borderCustomArgb" to borderCustomArgb,
            "linkCustomArgb" to linkCustomArgb,
            "quoteBgCustomArgb" to quoteBgCustomArgb,
            "metaCustomArgb" to metaCustomArgb,
            "bgColorCustomArgb" to bgColorCustomArgb,
            "bgGradientEndArgb" to bgGradientEndArgb,
            "topBarBgCustomArgb" to topBarBgCustomArgb,
            "composerBgCustomArgb" to composerBgCustomArgb,
            "sendButtonBgCustomArgb" to sendButtonBgCustomArgb
        )
    )

    fun mergeExtendedJson(raw: String?): ChatStyle {
        val m = StyleCodec.decode(raw)
        if (m.isEmpty()) return this
        return copy(
            outgoingKey = m["outgoingKey"] ?: outgoingKey,
            incomingKey = m["incomingKey"] ?: incomingKey,
            accentKey = m["accentKey"] ?: accentKey,
            shape = m["shape"]?.let { BubbleShapeStyle.fromKey(it) } ?: shape,
            gradientBubbles = m["gradientBubbles"]?.toBooleanStrictOrNull() ?: gradientBubbles,
            borderEnabled = m["borderEnabled"]?.toBooleanStrictOrNull() ?: borderEnabled,
            borderKey = m["borderKey"] ?: borderKey,
            textKey = m["textKey"] ?: textKey,
            notificationIcon = m["notificationIcon"]?.let { NotificationIconStyle.fromKey(it) } ?: notificationIcon,
            layoutMode = ChatLayoutMode.fromKey(m["layoutMode"]),
            composerStyle = ComposerVisualStyle.fromKey(m["composerStyle"]),
            dateDividerStyle = DateDividerStyle.fromKey(m["dateDividerStyle"]),
            metaPlacement = BubbleMetaPlacement.fromKey(m["metaPlacement"]),
            customCornerDp = (m["customCornerDp"]?.toIntOrNull() ?: -1).coerceIn(-1, 32),
            borderWidthDp = (m["borderWidthDp"]?.toFloatOrNull() ?: 1.5f).coerceIn(0.5f, 4f),
            bubbleAlphaPercent = (m["bubbleAlphaPercent"]?.toIntOrNull() ?: 100).coerceIn(35, 100),
            maxBubbleWidthPercent = (m["maxBubbleWidthPercent"]?.toIntOrNull() ?: 80).coerceIn(65, 92),
            messageGapDp = (m["messageGapDp"]?.toIntOrNull() ?: 3).coerceIn(1, 12),
            bubblePaddingH = (m["bubblePaddingH"]?.toIntOrNull() ?: 14).coerceIn(8, 22),
            bubblePaddingV = (m["bubblePaddingV"]?.toIntOrNull() ?: 9).coerceIn(5, 16),
            fontScalePercent = (m["fontScalePercent"]?.toIntOrNull() ?: 100).coerceIn(85, 135),
            lineHeightPercent = (m["lineHeightPercent"]?.toIntOrNull() ?: 100).coerceIn(95, 140),
            fontWeightBold = m["fontWeightBold"]?.toBooleanStrictOrNull() ?: false,
            outgoingCustomArgb = m["outgoingCustomArgb"]?.toLongOrNull(),
            outgoingGradientEndArgb = m["outgoingGradientEndArgb"]?.toLongOrNull(),
            incomingCustomArgb = m["incomingCustomArgb"]?.toLongOrNull(),
            incomingGradientEndArgb = m["incomingGradientEndArgb"]?.toLongOrNull(),
            outgoingTextCustomArgb = m["outgoingTextCustomArgb"]?.toLongOrNull(),
            incomingTextCustomArgb = m["incomingTextCustomArgb"]?.toLongOrNull(),
            accentCustomArgb = m["accentCustomArgb"]?.toLongOrNull(),
            borderCustomArgb = m["borderCustomArgb"]?.toLongOrNull(),
            linkCustomArgb = m["linkCustomArgb"]?.toLongOrNull(),
            quoteBgCustomArgb = m["quoteBgCustomArgb"]?.toLongOrNull(),
            metaCustomArgb = m["metaCustomArgb"]?.toLongOrNull(),
            bgColorCustomArgb = m["bgColorCustomArgb"]?.toLongOrNull(),
            bgGradientEndArgb = m["bgGradientEndArgb"]?.toLongOrNull(),
            topBarBgCustomArgb = m["topBarBgCustomArgb"]?.toLongOrNull(),
            composerBgCustomArgb = m["composerBgCustomArgb"]?.toLongOrNull(),
            sendButtonBgCustomArgb = m["sendButtonBgCustomArgb"]?.toLongOrNull()
        )
    }

    companion object {
        const val DEFAULT_KEY = "default"
        val DEFAULT = ChatStyle()

        fun fromJson(raw: String?, keepWallpaper: WallpaperConfig = WallpaperConfig()): ChatStyle {
            val m = StyleCodec.decode(raw)
            if (m.isEmpty()) return DEFAULT.copy(wallpaper = keepWallpaper)
            return ChatStyle(
                outgoingKey = m["outgoingKey"] ?: DEFAULT_KEY,
                incomingKey = m["incomingKey"] ?: DEFAULT_KEY,
                accentKey = m["accentKey"] ?: DEFAULT_KEY,
                shape = BubbleShapeStyle.fromKey(m["shape"]),
                gradientBubbles = m["gradientBubbles"]?.toBooleanStrictOrNull() ?: false,
                wallpaper = keepWallpaper,
                borderEnabled = m["borderEnabled"]?.toBooleanStrictOrNull() ?: false,
                borderKey = m["borderKey"] ?: DEFAULT_KEY,
                textKey = m["textKey"] ?: DEFAULT_KEY,
                notificationIcon = NotificationIconStyle.fromKey(m["notificationIcon"])
            ).mergeExtendedJson(raw)
        }
    }
}

data class ChatStylePreset(
    val key: String,
    val nameAr: String,
    val style: ChatStyle
)

object ChatStylePresets {
    val all: List<ChatStylePreset> = listOf(
        ChatStylePreset("default", "كلاسيكي M3", ChatStyle.DEFAULT),
        ChatStylePreset(
            key = "dark_elegant",
            nameAr = "داكن أنيق",
            style = ChatStyle(
                shape = BubbleShapeStyle.SOFT,
                layoutMode = ChatLayoutMode.BUBBLES,
                composerStyle = ComposerVisualStyle.GLASS,
                dateDividerStyle = DateDividerStyle.PILL,
                gradientBubbles = true,
                borderEnabled = true,
                borderWidthDp = 0.75f,
                outgoingCustomArgb = 0xFF1D4ED8L,
                outgoingGradientEndArgb = 0xFF0EA5E9L,
                incomingCustomArgb = 0xFF1E293BL,
                outgoingTextCustomArgb = 0xFFFFFFFFL,
                incomingTextCustomArgb = 0xFFE2E8F0L,
                borderCustomArgb = 0xFF334155L,
                accentCustomArgb = 0xFF38BDF8L,
                linkCustomArgb = 0xFF7DD3FCL,
                bgColorCustomArgb = 0xFF090D16L,
                bgGradientEndArgb = 0xFF111827L,
                topBarBgCustomArgb = 0xFF0B1120L,
                composerBgCustomArgb = 0xFF162032L,
                sendButtonBgCustomArgb = 0xFF0EA5E9L
            )
        ),
        ChatStylePreset(
            key = "glass_ocean",
            nameAr = "زجاجي محيطي",
            style = ChatStyle(
                shape = BubbleShapeStyle.PILL,
                layoutMode = ChatLayoutMode.GLASS,
                composerStyle = ComposerVisualStyle.GLASS,
                dateDividerStyle = DateDividerStyle.MINIMAL,
                bubbleAlphaPercent = 78,
                borderEnabled = true,
                borderWidthDp = 1f,
                outgoingCustomArgb = 0xFF0F766EL,
                outgoingGradientEndArgb = 0xFF0D9488L,
                incomingCustomArgb = 0xFF164E63L,
                outgoingTextCustomArgb = 0xFFFFFFFFL,
                incomingTextCustomArgb = 0xFFECFEFFL,
                borderCustomArgb = 0xFF5EEAD4L,
                accentCustomArgb = 0xFF2DD4BFL,
                bgColorCustomArgb = 0xFF042F2EL,
                bgGradientEndArgb = 0xFF0F172AL,
                sendButtonBgCustomArgb = 0xFF2DD4BFL
            )
        ),
        ChatStylePreset(
            key = "pastel_soft",
            nameAr = "باستيل ناعم",
            style = ChatStyle(
                shape = BubbleShapeStyle.SOFT,
                layoutMode = ChatLayoutMode.BUBBLES,
                composerStyle = ComposerVisualStyle.FLOATING_PILL,
                dateDividerStyle = DateDividerStyle.PILL,
                customCornerDp = 24,
                outgoingCustomArgb = 0xFFDDD6FEL,
                outgoingGradientEndArgb = 0xFFFBCFE8L,
                incomingCustomArgb = 0xFFFFFFFFL,
                outgoingTextCustomArgb = 0xFF1E1B4BL,
                incomingTextCustomArgb = 0xFF1F2937L,
                borderEnabled = true,
                borderWidthDp = 0.75f,
                borderCustomArgb = 0xFFE5DEFFL,
                accentCustomArgb = 0xFF7C3AEDL,
                linkCustomArgb = 0xFF6D28D9L,
                bgColorCustomArgb = 0xFFF5F3FFL,
                bgGradientEndArgb = 0xFFFDF2F8L,
                composerBgCustomArgb = 0xFFFFFFFFL,
                sendButtonBgCustomArgb = 0xFF7C3AEDL
            )
        ),
        ChatStylePreset(
            key = "neon_calm",
            nameAr = "شريط جانبي",
            style = ChatStyle(
                shape = BubbleShapeStyle.SHARP,
                layoutMode = ChatLayoutMode.ACCENT_BAR,
                composerStyle = ComposerVisualStyle.COMPACT_BAR,
                dateDividerStyle = DateDividerStyle.LINE,
                outgoingCustomArgb = 0xFF0F172AL,
                incomingCustomArgb = 0xFF111827L,
                outgoingTextCustomArgb = 0xFFF8FAFCL,
                incomingTextCustomArgb = 0xFFE5E7EBL,
                accentCustomArgb = 0xFF22D3EEL,
                borderCustomArgb = 0xFF22D3EEL,
                linkCustomArgb = 0xFF67E8F9L,
                bgColorCustomArgb = 0xFF020617L,
                composerBgCustomArgb = 0xFF0F172AL,
                sendButtonBgCustomArgb = 0xFF06B6D4L,
                messageGapDp = 6
            )
        )
    )
}

/**
 * Curated per-conversation color options stored by key so themes can evolve
 * without breaking persisted preferences.
 */
object ChatStylePalette {
    val outgoingPresets: List<ChatColorPreset> = listOf(
        ChatColorPreset("blue", 0xFFD3E3FDL),
        ChatColorPreset("ocean", 0xFF0B57D0L),
        ChatColorPreset("teal", 0xFF00695CL),
        ChatColorPreset("emerald", 0xFF2E7D32L),
        ChatColorPreset("purple", 0xFF6A1B9AL),
        ChatColorPreset("berry", 0xFFAD1457L),
        ChatColorPreset("coral", 0xFFD84315L),
        ChatColorPreset("amber", 0xFFF59E0BL),
        ChatColorPreset("slate", 0xFF37474FL),
        ChatColorPreset("mint", 0xFFB2DFDBL),
        ChatColorPreset("lavender", 0xFFE1BEE7L),
        ChatColorPreset("rose", 0xFFF8BBD0L)
    )

    val incomingPresets: List<ChatColorPreset> = listOf(
        ChatColorPreset("soft_gray", 0xFFECEFF1L),
        ChatColorPreset("cool_blue", 0xFFE3F2FDL),
        ChatColorPreset("soft_mint", 0xFFE0F2F1L),
        ChatColorPreset("sage", 0xFFE8F5E9L),
        ChatColorPreset("lilac", 0xFFF3E5F5L),
        ChatColorPreset("blush", 0xFFFCE4ECL),
        ChatColorPreset("sand", 0xFFFFF3E0L),
        ChatColorPreset("charcoal", 0xFF263238L),
        ChatColorPreset("deep_navy", 0xFF1A237EL),
        ChatColorPreset("deep_plum", 0xFF4A148CL),
        ChatColorPreset("dark_pine", 0xFF1B5E20L),
        ChatColorPreset("espresso", 0xFF3E2723L)
    )

    val accentPresets: List<ChatColorPreset> = listOf(
        ChatColorPreset("blue", 0xFF0B57D0L),
        ChatColorPreset("teal", 0xFF00796BL),
        ChatColorPreset("emerald", 0xFF2E7D32L),
        ChatColorPreset("indigo", 0xFF3949ABL),
        ChatColorPreset("purple", 0xFF7B1FA2L),
        ChatColorPreset("berry", 0xFFC2185BL),
        ChatColorPreset("coral", 0xFFE64A19L),
        ChatColorPreset("amber", 0xFFEF6C00L),
        ChatColorPreset("slate", 0xFF455A64L)
    )

    val borderPresets: List<ChatColorPreset> = listOf(
        ChatColorPreset("blue", 0xFF0B57D0L),
        ChatColorPreset("sky", 0xFF38BDF8L),
        ChatColorPreset("teal", 0xFF00796BL),
        ChatColorPreset("emerald", 0xFF2E7D32L),
        ChatColorPreset("purple", 0xFF7B1FA2L),
        ChatColorPreset("berry", 0xFFC2185BL),
        ChatColorPreset("crimson", 0xFFD32F2FL),
        ChatColorPreset("coral", 0xFFE64A19L),
        ChatColorPreset("amber", 0xFFF59E0BL),
        ChatColorPreset("gold", 0xFFD4AF37L),
        ChatColorPreset("slate", 0xFF546E7AL),
        ChatColorPreset("white", 0xFFFFFFFFL)
    )

    val textPresets: List<ChatColorPreset> = listOf(
        ChatColorPreset("black", 0xFF111111L),
        ChatColorPreset("white", 0xFFFFFFFFL),
        ChatColorPreset("navy", 0xFF0D2B52L),
        ChatColorPreset("blue", 0xFF0B57D0L),
        ChatColorPreset("teal", 0xFF004D40L),
        ChatColorPreset("emerald", 0xFF1B5E20L),
        ChatColorPreset("purple", 0xFF4A148CL),
        ChatColorPreset("berry", 0xFF880E4FL),
        ChatColorPreset("crimson", 0xFFB71C1CL),
        ChatColorPreset("amber", 0xFFE65100L),
        ChatColorPreset("cream", 0xFFFFF8E1L),
        ChatColorPreset("slate", 0xFF37474FL)
    )

    fun outgoingColor(key: String?): Long? =
        if (key.isNullOrBlank() || key == ChatStyle.DEFAULT_KEY) null
        else outgoingPresets.firstOrNull { it.key == key }?.argb

    fun incomingColor(key: String?): Long? =
        if (key.isNullOrBlank() || key == ChatStyle.DEFAULT_KEY) null
        else incomingPresets.firstOrNull { it.key == key }?.argb

    fun accentColor(key: String?): Long? =
        if (key.isNullOrBlank() || key == ChatStyle.DEFAULT_KEY) null
        else accentPresets.firstOrNull { it.key == key }?.argb

    fun borderColor(key: String?): Long? =
        if (key.isNullOrBlank() || key == ChatStyle.DEFAULT_KEY) null
        else borderPresets.firstOrNull { it.key == key }?.argb

    fun textColor(key: String?): Long? =
        if (key.isNullOrBlank() || key == ChatStyle.DEFAULT_KEY) null
        else textPresets.firstOrNull { it.key == key }?.argb

    /**
     * Picks black or white text maximizing WCAG relative contrast against [argb].
     * Pure JVM math so unit tests verify legibility without Android framework.
     */
    fun contrastTextArgb(argb: Long): Long {
        val r = srgbToLinear(((argb shr 16) and 0xFF) / 255.0)
        val g = srgbToLinear(((argb shr 8) and 0xFF) / 255.0)
        val b = srgbToLinear((argb and 0xFF) / 255.0)
        val luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b
        val contrastWhite = 1.05 / (luminance + 0.05)
        val contrastBlack = (luminance + 0.05) / 0.05
        return if (contrastWhite >= contrastBlack) 0xFFFFFFFFL else 0xFF111111L
    }

    private fun srgbToLinear(channel: Double): Double =
        if (channel <= 0.04045) channel / 12.92
        else Math.pow((channel + 0.055) / 1.055, 2.4)
}
