package com.anindra.messages.ui.theme

import androidx.compose.ui.graphics.Color
import com.anindra.messages.ui.gradientPartner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPaletteTest {

    @Test
    fun defaultPalettePreservesOriginalColorSchemeSingletons() {
        assertEquals(LightColors, AppColorPalette.DEFAULT.lightScheme())
        assertEquals(DarkColors, AppColorPalette.DEFAULT.darkScheme())
        assertEquals(AmoledColors, AppColorPalette.DEFAULT.amoledScheme())
    }

    @Test
    fun schemeForDelegatesToCorrectPalette() {
        val a11y = A11yOptions.DISABLED
        assertEquals(LightColors, schemeFor("light", a11y, darkTheme = false, accentPalette = AppColorPalette.DEFAULT))
        assertEquals(DarkColors, schemeFor("dark", a11y, darkTheme = true, accentPalette = AppColorPalette.DEFAULT))
        assertEquals(AmoledColors, schemeFor("amoled", a11y, darkTheme = true, accentPalette = AppColorPalette.DEFAULT))

        val emeraldLight = AppColorPalette.EMERALD.lightScheme()
        val emeraldDark = AppColorPalette.EMERALD.darkScheme()
        val emeraldAmoled = AppColorPalette.EMERALD.amoledScheme()

        assertEquals(emeraldLight, schemeFor("light", a11y, darkTheme = false, accentPalette = AppColorPalette.EMERALD))
        assertEquals(emeraldDark, schemeFor("dark", a11y, darkTheme = true, accentPalette = AppColorPalette.EMERALD))
        assertEquals(emeraldAmoled, schemeFor("amoled", a11y, darkTheme = true, accentPalette = AppColorPalette.EMERALD))
    }

    @Test
    fun amoledSchemesAlwaysKeepPureBlackBackgroundAndSurface() {
        val pureBlack = Color(0xFF000000)
        for (palette in AppColorPalette.entries) {
            val scheme = palette.amoledScheme()
            assertEquals("${palette.name} amoled background must be pure black", pureBlack, scheme.background)
            assertEquals("${palette.name} amoled surface must be pure black", pureBlack, scheme.surface)
            assertEquals("${palette.name} amoled surfaceContainerLowest must be pure black", pureBlack, scheme.surfaceContainerLowest)
        }
    }

    @Test
    fun fromKeyResolvesKnownPalettesAndDefaultsGracefully() {
        assertEquals(AppColorPalette.DEFAULT, AppColorPalette.fromKey("blue"))
        assertEquals(AppColorPalette.EMERALD, AppColorPalette.fromKey("emerald"))
        assertEquals(AppColorPalette.VIOLET, AppColorPalette.fromKey("violet"))
        assertEquals(AppColorPalette.CORAL, AppColorPalette.fromKey("coral"))
        assertEquals(AppColorPalette.ROSE, AppColorPalette.fromKey("rose"))
        assertEquals(AppColorPalette.TEAL, AppColorPalette.fromKey("teal"))
        assertEquals(AppColorPalette.AMBER, AppColorPalette.fromKey("amber"))

        // Graceful fallbacks
        assertEquals(AppColorPalette.DEFAULT, AppColorPalette.fromKey(null))
        assertEquals(AppColorPalette.DEFAULT, AppColorPalette.fromKey("unknown"))
        assertEquals(AppColorPalette.DEFAULT, AppColorPalette.fromKey(""))
    }

    @Test
    fun allPalettesProvideDistinctSwatches() {
        for (palette in AppColorPalette.entries) {
            assertNotNull(palette.lightSwatch)
            assertNotNull(palette.darkSwatch)
            assertNotNull(palette.lightContainerSwatch)
            assertNotNull(palette.darkContainerSwatch)
            assertNotEquals(palette.lightSwatch, palette.darkSwatch)
        }
    }

    @Test
    fun gradientPartnerProducesVisuallyDistinctEndingColor() {
        val base = Color(0xFF0B57D0)
        val partner = base.gradientPartner()
        assertNotEquals("Gradient partner must differ from base color", base, partner)
        assertTrue("Gradient partner must maintain full alpha", partner.alpha >= 0.99f)
    }
}
