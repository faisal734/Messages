package com.anindra.messages.data

import com.anindra.messages.ui.BubblePosition
import com.anindra.messages.ui.bubbleCorners
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatStyleTest {

    @Test
    fun defaultStyleHasNoOverrides() {
        assertTrue(ChatStyle.DEFAULT.isDefault)
        assertNull(ChatStyle.DEFAULT.outgoingArgb)
        assertNull(ChatStyle.DEFAULT.incomingArgb)
        assertNull(ChatStyle.DEFAULT.accentArgb)
        assertEquals(BubbleShapeStyle.ROUNDED, ChatStyle.DEFAULT.shape)
    }

    @Test
    fun customKeysResolveToPresetColors() {
        val style = ChatStyle(
            outgoingKey = "teal",
            incomingKey = "cool_blue",
            accentKey = "indigo",
            shape = BubbleShapeStyle.LEAF
        )
        assertFalse(style.isDefault)
        assertNotNull(style.outgoingArgb)
        assertNotNull(style.incomingArgb)
        assertNotNull(style.accentArgb)
        assertNull(ChatStylePalette.outgoingColor("unknown_key"))
        assertNull(ChatStylePalette.incomingColor("default"))
        assertNull(ChatStylePalette.accentColor(null))
    }

    @Test
    fun bubbleShapeFromKeyFallsBackToRounded() {
        assertEquals(BubbleShapeStyle.ROUNDED, BubbleShapeStyle.fromKey(null))
        assertEquals(BubbleShapeStyle.ROUNDED, BubbleShapeStyle.fromKey("invalid"))
        assertEquals(BubbleShapeStyle.SOFT, BubbleShapeStyle.fromKey("soft"))
        assertEquals(BubbleShapeStyle.SHARP, BubbleShapeStyle.fromKey("sharp"))
        assertEquals(BubbleShapeStyle.LEAF, BubbleShapeStyle.fromKey("leaf"))
    }

    @Test
    fun roundedShapeMatchesExistingBubbleCorners() {
        for (pos in BubblePosition.entries) {
            for (isMe in listOf(true, false)) {
                assertEquals(
                    bubbleCorners(pos, isMe),
                    BubbleShapeStyle.ROUNDED.corners(pos, isMe)
                )
            }
        }
    }

    @Test
    fun contrastTextPicksReadableInkForLightAndDarkPresets() {
        assertEquals(0xFF111111L, ChatStylePalette.contrastTextArgb(0xFFFFFFFFL))
        assertEquals(0xFFFFFFFFL, ChatStylePalette.contrastTextArgb(0xFF000000L))
        assertEquals(0xFF111111L, ChatStylePalette.contrastTextArgb(0xFFD3E3FDL))
        assertEquals(0xFFFFFFFFL, ChatStylePalette.contrastTextArgb(0xFF0B57D0L))
        assertEquals(0xFFFFFFFFL, ChatStylePalette.contrastTextArgb(0xFF263238L))
    }

    @Test
    fun leafCornersMirrorAcrossDirection() {
        val mine = BubbleShapeStyle.LEAF.corners(BubblePosition.SINGLE, isMe = true)
        val theirs = BubbleShapeStyle.LEAF.corners(BubblePosition.SINGLE, isMe = false)
        assertEquals(mine.topStart, theirs.topEnd)
        assertEquals(mine.topEnd, theirs.topStart)
        assertTrue(mine.topEnd < mine.topStart)
    }

    @Test
    fun allEightBubbleShapesRoundTripAndExposeGeometryFlags() {
        assertEquals(8, BubbleShapeStyle.entries.size)
        for (shape in BubbleShapeStyle.entries) {
            assertEquals(shape, BubbleShapeStyle.fromKey(shape.key))
        }
        assertTrue(BubbleShapeStyle.OUTLINE.isOutlined)
        assertFalse(BubbleShapeStyle.ROUNDED.isOutlined)
        assertTrue(BubbleShapeStyle.CUT.isCutCorner)
        assertFalse(BubbleShapeStyle.PILL.isCutCorner)
        val pill = BubbleShapeStyle.PILL.corners(BubblePosition.SINGLE, isMe = true)
        assertEquals(pill.topStart, pill.bottomEnd)
        assertTrue(pill.topStart >= 24f)
        val tail = BubbleShapeStyle.TAIL.corners(BubblePosition.SINGLE, isMe = true)
        assertTrue(tail.bottomEnd < tail.topStart)
    }

    @Test
    fun borderAndTextColorOverridesAffectIsDefaultAndResolvePresets() {
        assertNull(ChatStyle.DEFAULT.borderArgb)
        assertNull(ChatStyle.DEFAULT.textArgb)
        assertFalse(ChatStyle.DEFAULT.borderEnabled)

        val bordered = ChatStyle(borderEnabled = true)
        assertFalse(bordered.isDefault)

        val borderColored = ChatStyle(borderEnabled = true, borderKey = "gold")
        assertNotNull(borderColored.borderArgb)
        assertNull(ChatStylePalette.borderColor("nonexistent"))

        val textColored = ChatStyle(textKey = "navy")
        assertFalse(textColored.isDefault)
        assertNotNull(textColored.textArgb)
        assertNull(ChatStylePalette.textColor("nonexistent"))
    }

    @Test
    fun notificationIconOverrideAffectsIsDefault() {
        assertEquals(NotificationIconStyle.DEFAULT, ChatStyle.DEFAULT.notificationIcon)
        val withHeart = ChatStyle(notificationIcon = NotificationIconStyle.HEART)
        assertFalse(withHeart.isDefault)
    }
}
