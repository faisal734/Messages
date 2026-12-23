package com.anindra.messages.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceOptionsTest {

    @Test
    fun enumFromKeyRoundTripsAndFallsBackSafely() {
        AvatarShapeStyle.entries.forEach { assertEquals(it, AvatarShapeStyle.fromKey(it.key)) }
        assertEquals(AvatarShapeStyle.CIRCLE, AvatarShapeStyle.fromKey("unknown"))
        assertEquals(AvatarShapeStyle.CIRCLE, AvatarShapeStyle.fromKey(null))

        ListDensity.entries.forEach { assertEquals(it, ListDensity.fromKey(it.key)) }
        assertEquals(ListDensity.DEFAULT, ListDensity.fromKey("unknown"))

        UnreadBadgeStyle.entries.forEach { assertEquals(it, UnreadBadgeStyle.fromKey(it.key)) }
        assertEquals(UnreadBadgeStyle.CIRCLE, UnreadBadgeStyle.fromKey("unknown"))

        WallpaperPattern.entries.forEach { assertEquals(it, WallpaperPattern.fromKey(it.key)) }
        assertEquals(WallpaperPattern.NONE, WallpaperPattern.fromKey("unknown"))

        assertEquals(11, AppIconStyle.entries.size)
        assertEquals(AppIconStyle.entries.size, AppIconStyle.entries.map { it.key }.toSet().size)
        assertEquals(AppIconStyle.entries.size, AppIconStyle.entries.map { it.aliasClass }.toSet().size)
        AppIconStyle.entries.forEach { assertEquals(it, AppIconStyle.fromKey(it.key)) }
        assertEquals(AppIconStyle.DEFAULT, AppIconStyle.fromKey("unknown"))

        assertEquals(20, NotificationIconStyle.entries.size)
        assertEquals(NotificationIconStyle.entries.size, NotificationIconStyle.entries.map { it.key }.toSet().size)
        NotificationIconStyle.entries.forEach { assertEquals(it, NotificationIconStyle.fromKey(it.key)) }
        assertEquals(NotificationIconStyle.DEFAULT, NotificationIconStyle.fromKey("unknown"))
        assertEquals(NotificationIconStyle.DEFAULT, NotificationIconStyle.fromKey(null))
    }

    @Test
    fun listDensityScalesStrictlyFromCompactToCozy() {
        assertTrue(ListDensity.COMPACT.verticalPaddingDp < ListDensity.DEFAULT.verticalPaddingDp)
        assertTrue(ListDensity.DEFAULT.verticalPaddingDp < ListDensity.COZY.verticalPaddingDp)
        assertTrue(ListDensity.COMPACT.avatarSizeDp < ListDensity.DEFAULT.avatarSizeDp)
        assertTrue(ListDensity.DEFAULT.avatarSizeDp < ListDensity.COZY.avatarSizeDp)
    }

    @Test
    fun wallpaperConfigHasVisualDetectsPhotoOrPattern() {
        assertFalse(WallpaperConfig().hasVisual)
        assertTrue(WallpaperConfig(imagePath = "/data/wp.img").hasVisual)
        assertTrue(WallpaperConfig(pattern = WallpaperPattern.DOTS).hasVisual)
        assertTrue(WallpaperConfig(imagePath = "", pattern = WallpaperPattern.DIAMONDS).hasVisual)
    }

    @Test
    fun gradientEndArgbPreservesAlphaAndProducesDistinctPartnerColor() {
        val lightBase = 0xFFD3E3FDL
        val lightPartner = WallpaperStore.gradientEndArgb(lightBase)
        assertEquals(0xFFL, (lightPartner ushr 24) and 0xFFL)
        assertNotEquals(lightBase, lightPartner)

        val darkBase = 0xFF1A4B8CL
        val darkPartner = WallpaperStore.gradientEndArgb(darkBase)
        assertEquals(0xFFL, (darkPartner ushr 24) and 0xFFL)
        assertNotEquals(darkBase, darkPartner)
    }

    @Test
    fun newWallpaperPatternsHaveVisualAndDefaultFullOpacity() {
        assertEquals(11, WallpaperPattern.entries.size)
        assertEquals(100, WallpaperConfig().patternOpacityPercent)
        listOf(
            WallpaperPattern.AURORA,
            WallpaperPattern.WAVES,
            WallpaperPattern.SPARKLES,
            WallpaperPattern.BLOBS,
            WallpaperPattern.GEOMETRIC,
            WallpaperPattern.GRAIN
        ).forEach { pattern ->
            assertTrue(WallpaperConfig(pattern = pattern, patternOpacityPercent = 65).hasVisual)
        }
    }
}
