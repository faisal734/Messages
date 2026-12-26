package com.anindra.messages.data

import com.anindra.messages.ui.BubblePosition
import com.anindra.messages.ui.argbToHsv
import com.anindra.messages.ui.contrastRatio
import com.anindra.messages.ui.formatHex6
import com.anindra.messages.ui.hsvToArgb
import com.anindra.messages.ui.parseHexArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StyleCustomizationTest {

    @Test
    fun styleCodecRoundTripsFlatMapAndTemplates() {
        val map = linkedMapOf(
            "name" to "قالب \"ليلي\"\nهادئ",
            "color" to "4278190080",
            "flag" to "true"
        )
        val encoded = StyleCodec.encode(map)
        val decoded = StyleCodec.decode(encoded)
        assertEquals(map["name"], decoded["name"])
        assertEquals(map["color"], decoded["color"])
        assertEquals(map["flag"], decoded["flag"])

        val templates = listOf(
            SavedStyleTemplate("1", "الأول", """{"a":"1"}"""),
            SavedStyleTemplate("2", "الثاني", """{"b":"2"}""")
        )
        val encodedList = StyleCodec.encodeList(templates)
        val decodedList = StyleCodec.decodeList(encodedList)
        assertEquals(templates, decodedList)
    }

    @Test
    fun styleCodecHandlesInvalidOrEmptyInput() {
        assertTrue(StyleCodec.decode(null).isEmpty())
        assertTrue(StyleCodec.decode("").isEmpty())
        assertTrue(StyleCodec.decode("not json").isEmpty())
        assertTrue(StyleCodec.decodeList("invalid").isEmpty())
    }

    @Test
    fun listStyleRoundTripsAllPresets() {
        assertEquals(5, ListStylePresets.all.size)
        val keys = ListStylePresets.all.map { it.key }.toSet()
        assertEquals(ListStylePresets.all.size, keys.size)
        ListStylePresets.all.forEach { preset ->
            assertTrue(preset.nameAr.isNotBlank())
            val json = preset.style.toJson()
            val restored = ListStyle.fromJson(json)
            assertEquals(preset.style, restored)
        }
    }

    @Test
    fun chatStyleExtendedRoundTripsAllPresets() {
        assertEquals(5, ChatStylePresets.all.size)
        val keys = ChatStylePresets.all.map { it.key }.toSet()
        assertEquals(ChatStylePresets.all.size, keys.size)
        ChatStylePresets.all.forEach { preset ->
            assertTrue(preset.nameAr.isNotBlank())
            val json = preset.style.toExtendedJson()
            val restored = ChatStyle.DEFAULT.mergeExtendedJson(json)
            assertEquals(preset.style.layoutMode, restored.layoutMode)
            assertEquals(preset.style.composerStyle, restored.composerStyle)
            assertEquals(preset.style.dateDividerStyle, restored.dateDividerStyle)
            assertEquals(preset.style.metaPlacement, restored.metaPlacement)
            assertEquals(preset.style.outgoingCustomArgb, restored.outgoingCustomArgb)
            assertEquals(preset.style.incomingCustomArgb, restored.incomingCustomArgb)
            assertEquals(preset.style.outgoingTextCustomArgb, restored.outgoingTextCustomArgb)
            assertEquals(preset.style.incomingTextCustomArgb, restored.incomingTextCustomArgb)
            assertEquals(preset.style.bgColorCustomArgb, restored.bgColorCustomArgb)
            assertEquals(preset.style.bgGradientEndArgb, restored.bgGradientEndArgb)
            assertEquals(preset.style.topBarBgCustomArgb, restored.topBarBgCustomArgb)
            assertEquals(preset.style.composerBgCustomArgb, restored.composerBgCustomArgb)
            assertEquals(preset.style.sendButtonBgCustomArgb, restored.sendButtonBgCustomArgb)
            assertEquals(preset.style.customCornerDp, restored.customCornerDp)
            assertEquals(preset.style.messageGapDp, restored.messageGapDp)
        }
    }

    @Test
    fun chatStyleDefaultHasNoExtendedOverrides() {
        assertFalse(ChatStyle.DEFAULT.hasExtendedOverrides)
        assertTrue(ChatStylePresets.all.first { it.key == "dark_elegant" }.style.hasExtendedOverrides)
    }

    @Test
    fun chatStyleResolvedTextAndCornersFollowPrecedence() {
        val style = ChatStyle(
            outgoingCustomArgb = 0xFF000000L,
            incomingCustomArgb = 0xFFFFFFFFL,
            outgoingTextCustomArgb = 0xFF38BDF8L,
            textKey = "navy",
            customCornerDp = 24
        )
        assertEquals(0xFF38BDF8L, style.resolvedOutgoingTextArgb())
        assertEquals(ChatStylePalette.textColor("navy"), style.resolvedIncomingTextArgb())

        val single = style.resolvedCorners(BubblePosition.SINGLE, isMe = true)
        assertEquals(24f, single.topStart, 0.01f)
        assertEquals(24f * 0.22f, single.bottomEnd, 0.01f)

        val defaultCorners = style.copy(customCornerDp = -1).resolvedCorners(BubblePosition.SINGLE, isMe = true)
        assertEquals(style.shape.corners(BubblePosition.SINGLE, isMe = true), defaultCorners)
    }

    @Test
    fun flatLayoutUsesCrispCornersWhenCustomCornerUnset() {
        val style = ChatStyle(
            layoutMode = ChatLayoutMode.FLAT,
            shape = BubbleShapeStyle.PILL,
            customCornerDp = -1
        )
        val single = style.resolvedCorners(BubblePosition.SINGLE, isMe = true)
        assertEquals(6f, single.topStart, 0.01f)
        assertEquals(6f, single.topEnd, 0.01f)
        assertEquals(6f, single.bottomStart, 0.01f)
        assertEquals(6f, single.bottomEnd, 0.01f)

        val firstMe = style.resolvedCorners(BubblePosition.FIRST, isMe = true)
        assertEquals(6f, firstMe.topStart, 0.01f)
        assertEquals(3f, firstMe.bottomEnd, 0.01f)

        val middleOther = style.resolvedCorners(BubblePosition.MIDDLE, isMe = false)
        assertEquals(3f, middleOther.topStart, 0.01f)
        assertEquals(6f, middleOther.topEnd, 0.01f)
        assertEquals(3f, middleOther.bottomStart, 0.01f)
        assertEquals(6f, middleOther.bottomEnd, 0.01f)

        val lastMe = style.resolvedCorners(BubblePosition.LAST, isMe = true)
        assertEquals(3f, lastMe.topEnd, 0.01f)
        assertEquals(6f, lastMe.bottomEnd, 0.01f)
    }

    @Test
    fun mergeExtendedJsonPreservesBaseKeys() {
        val source = ChatStyle(
            outgoingKey = "emerald",
            incomingKey = "slate",
            accentKey = "teal",
            shape = BubbleShapeStyle.LEAF,
            gradientBubbles = true,
            borderEnabled = true,
            borderKey = "ocean",
            textKey = "navy",
            notificationIcon = NotificationIconStyle.entries.last(),
            layoutMode = ChatLayoutMode.ACCENT_BAR
        )
        val restored = ChatStyle.DEFAULT.mergeExtendedJson(source.toExtendedJson())
        assertEquals(source.outgoingKey, restored.outgoingKey)
        assertEquals(source.incomingKey, restored.incomingKey)
        assertEquals(source.accentKey, restored.accentKey)
        assertEquals(source.shape, restored.shape)
        assertEquals(source.gradientBubbles, restored.gradientBubbles)
        assertEquals(source.borderEnabled, restored.borderEnabled)
        assertEquals(source.borderKey, restored.borderKey)
        assertEquals(source.textKey, restored.textKey)
        assertEquals(source.notificationIcon, restored.notificationIcon)
        assertEquals(source.layoutMode, restored.layoutMode)

        val kept = source.mergeExtendedJson("""{"layoutMode":"glass"}""")
        assertEquals(source.outgoingKey, kept.outgoingKey)
        assertEquals(source.shape, kept.shape)
        assertEquals(source.notificationIcon, kept.notificationIcon)
        assertEquals(ChatLayoutMode.GLASS, kept.layoutMode)
    }

    @Test
    fun colorPickerHexHsvAndContrastMath() {
        assertEquals("#1D4ED8", formatHex6(0xFF1D4ED8L))
        assertEquals(0xFF1D4ED8L, parseHexArgb("#1D4ED8"))
        assertEquals(0xFF1D4ED8L, parseHexArgb("1d4ed8"))
        assertEquals(0xFFFF0000L, parseHexArgb("#F00"))
        assertNull(parseHexArgb("xyz"))

        val sample = 0xFF0EA5E9L
        val hsv = argbToHsv(sample)
        val back = hsvToArgb(hsv[0], hsv[1], hsv[2])
        assertNotNull(back)
        val rDiff = kotlin.math.abs(((sample shr 16) and 0xFF) - ((back shr 16) and 0xFF))
        val gDiff = kotlin.math.abs(((sample shr 8) and 0xFF) - ((back shr 8) and 0xFF))
        val bDiff = kotlin.math.abs((sample and 0xFF) - (back and 0xFF))
        assertTrue(rDiff <= 2 && gDiff <= 2 && bDiff <= 2)

        assertTrue(contrastRatio(0xFF000000L, 0xFFFFFFFFL) > 20.0)
        assertEquals(1.0, contrastRatio(0xFF334155L, 0xFF334155L), 0.01)
    }
}
