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

/** Named swatch for per-conversation bubble or accent colors. */
data class ChatColorPreset(
    val key: String,
    val argb: Long
)

/**
 * Per-conversation appearance override. Empty/default keys defer to the active
 * Material 3 color scheme and standard bubble shape.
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
    val notificationIcon: NotificationIconStyle = NotificationIconStyle.DEFAULT
) {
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
            notificationIcon == NotificationIconStyle.DEFAULT

    val outgoingArgb: Long?
        get() = ChatStylePalette.outgoingColor(outgoingKey)

    val incomingArgb: Long?
        get() = ChatStylePalette.incomingColor(incomingKey)

    val accentArgb: Long?
        get() = ChatStylePalette.accentColor(accentKey)

    val borderArgb: Long?
        get() = ChatStylePalette.borderColor(borderKey)

    val textArgb: Long?
        get() = ChatStylePalette.textColor(textKey)

    companion object {
        const val DEFAULT_KEY = "default"
        val DEFAULT = ChatStyle()
    }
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
        // White has luminance 1.0, black has 0.0.
        val contrastWhite = 1.05 / (luminance + 0.05)
        val contrastBlack = (luminance + 0.05) / 0.05
        return if (contrastWhite >= contrastBlack) 0xFFFFFFFFL else 0xFF111111L
    }

    private fun srgbToLinear(channel: Double): Double =
        if (channel <= 0.04045) channel / 12.92
        else Math.pow((channel + 0.055) / 1.055, 2.4)
}
