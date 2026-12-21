package com.anindra.messages.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Curated multi-mode color palettes that work across Light, Dark, and AMOLED.
 * [DEFAULT] preserves the exact [LightColors], [DarkColors], and [AmoledColors]
 * instances so existing theme contracts stay intact.
 */
enum class AppColorPalette(
    val key: String,
    val lightSwatch: Color,
    val darkSwatch: Color,
    val lightContainerSwatch: Color,
    val darkContainerSwatch: Color
) {
    DEFAULT(
        key = "blue",
        lightSwatch = Color(0xFF0B57D0),
        darkSwatch = Color(0xFFA8C7FA),
        lightContainerSwatch = Color(0xFFD3E3FD),
        darkContainerSwatch = Color(0xFF0842A0)
    ),
    EMERALD(
        key = "emerald",
        lightSwatch = Color(0xFF0B6E53),
        darkSwatch = Color(0xFF6FE3C1),
        lightContainerSwatch = Color(0xFFD2F7E9),
        darkContainerSwatch = Color(0xFF0A4B38)
    ),
    VIOLET(
        key = "violet",
        lightSwatch = Color(0xFF5D3CE0),
        darkSwatch = Color(0xFFCBBFFF),
        lightContainerSwatch = Color(0xFFE9E2FF),
        darkContainerSwatch = Color(0xFF3E2699)
    ),
    CORAL(
        key = "coral",
        lightSwatch = Color(0xFFB8351C),
        darkSwatch = Color(0xFFFFB49E),
        lightContainerSwatch = Color(0xFFFFDED4),
        darkContainerSwatch = Color(0xFF7D2211)
    ),
    ROSE(
        key = "rose",
        lightSwatch = Color(0xFFB01E5A),
        darkSwatch = Color(0xFFFFB0CA),
        lightContainerSwatch = Color(0xFFFFDCE8),
        darkContainerSwatch = Color(0xFF78123D)
    ),
    TEAL(
        key = "teal",
        lightSwatch = Color(0xFF006773),
        darkSwatch = Color(0xFF72D7E4),
        lightContainerSwatch = Color(0xFFC9F2F7),
        darkContainerSwatch = Color(0xFF004C56)
    ),
    AMBER(
        key = "amber",
        lightSwatch = Color(0xFF964900),
        darkSwatch = Color(0xFFFFBE70),
        lightContainerSwatch = Color(0xFFFFE5C7),
        darkContainerSwatch = Color(0xFF6B3400)
    );

    fun lightScheme(): ColorScheme = when (this) {
        DEFAULT -> LightColors
        EMERALD -> EmeraldLightColors
        VIOLET -> VioletLightColors
        CORAL -> CoralLightColors
        ROSE -> RoseLightColors
        TEAL -> TealLightColors
        AMBER -> AmberLightColors
    }

    fun darkScheme(): ColorScheme = when (this) {
        DEFAULT -> DarkColors
        EMERALD -> EmeraldDarkColors
        VIOLET -> VioletDarkColors
        CORAL -> CoralDarkColors
        ROSE -> RoseDarkColors
        TEAL -> TealDarkColors
        AMBER -> AmberDarkColors
    }

    fun amoledScheme(): ColorScheme = when (this) {
        DEFAULT -> AmoledColors
        EMERALD -> EmeraldAmoledColors
        VIOLET -> VioletAmoledColors
        CORAL -> CoralAmoledColors
        ROSE -> RoseAmoledColors
        TEAL -> TealAmoledColors
        AMBER -> AmberAmoledColors
    }

    companion object {
        fun fromKey(key: String?): AppColorPalette =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

private fun amoledFrom(base: ColorScheme): ColorScheme = base.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF2B2B2E),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0B0B0D),
    surfaceContainer = Color(0xFF121215),
    surfaceContainerHigh = Color(0xFF1A1A1E),
    surfaceContainerHighest = Color(0xFF242429)
)

// ────────────────────────── Emerald Mint ──────────────────────────
private val EmeraldLightColors = lightColorScheme(
    primary = Color(0xFF0B6E53),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD2F7E9),
    onPrimaryContainer = Color(0xFF002117),
    inversePrimary = Color(0xFF6FE3C1),
    secondary = Color(0xFF476359),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3ECE2),
    onSecondaryContainer = Color(0xFF082018),
    tertiary = Color(0xFF196584),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDEEFF),
    onTertiaryContainer = Color(0xFF001E2B),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF6FBF8),
    onBackground = Color(0xFF171D1A),
    surface = Color(0xFFF6FBF8),
    onSurface = Color(0xFF171D1A),
    surfaceVariant = Color(0xFFDCE5DF),
    onSurfaceVariant = Color(0xFF3E4944),
    outline = Color(0xFF6E7A74),
    outlineVariant = Color(0xFFBEC9C2),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2B322E),
    inverseOnSurface = Color(0xFFECF2EE),
    surfaceDim = Color(0xFFD5DCD8),
    surfaceBright = Color(0xFFFAFEFC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEDF6F1),
    surfaceContainer = Color(0xFFE7F2EC),
    surfaceContainerHigh = Color(0xFFDFECE5),
    surfaceContainerHighest = Color(0xFFD7E5DD)
)

private val EmeraldDarkColors = darkColorScheme(
    primary = Color(0xFF6FE3C1),
    onPrimary = Color(0xFF003829),
    primaryContainer = Color(0xFF0A4B38),
    onPrimaryContainer = Color(0xFFD2F7E9),
    inversePrimary = Color(0xFF0B6E53),
    secondary = Color(0xFFB3CCC1),
    onSecondary = Color(0xFF1E352D),
    secondaryContainer = Color(0xFF344B42),
    onSecondaryContainer = Color(0xFFD3ECE2),
    tertiary = Color(0xFF93CFF0),
    onTertiary = Color(0xFF00344A),
    tertiaryContainer = Color(0xFF0D4C68),
    onTertiaryContainer = Color(0xFFCDEEFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFDEE4E0),
    surface = Color(0xFF0F1512),
    onSurface = Color(0xFFDEE4E0),
    surfaceVariant = Color(0xFF3E4944),
    onSurfaceVariant = Color(0xFFBEC9C2),
    outline = Color(0xFF88948D),
    outlineVariant = Color(0xFF3E4944),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFDEE4E0),
    inverseOnSurface = Color(0xFF2B322E),
    surfaceDim = Color(0xFF0F1512),
    surfaceBright = Color(0xFF353B38),
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF171D1A),
    surfaceContainer = Color(0xFF1B221E),
    surfaceContainerHigh = Color(0xFF252D29),
    surfaceContainerHighest = Color(0xFF303833)
)

// ────────────────────────── Royal Violet ──────────────────────────
private val VioletLightColors = lightColorScheme(
    primary = Color(0xFF5D3CE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9E2FF),
    onPrimaryContainer = Color(0xFF1B0361),
    inversePrimary = Color(0xFFCBBFFF),
    secondary = Color(0xFF5D5972),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5DFFA),
    onSecondaryContainer = Color(0xFF19162B),
    tertiary = Color(0xFF8F3E6E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8EC),
    onTertiaryContainer = Color(0xFF390526),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF9F7FE),
    onBackground = Color(0xFF1B1A23),
    surface = Color(0xFFF9F7FE),
    onSurface = Color(0xFF1B1A23),
    surfaceVariant = Color(0xFFE4E0EF),
    onSurfaceVariant = Color(0xFF464453),
    outline = Color(0xFF777485),
    outlineVariant = Color(0xFFC7C3D4),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF302E38),
    inverseOnSurface = Color(0xFFF3EFFB),
    surfaceDim = Color(0xFFDAD6E5),
    surfaceBright = Color(0xFFFCF9FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3EFFC),
    surfaceContainer = Color(0xFFEDE8F8),
    surfaceContainerHigh = Color(0xFFE5E0F1),
    surfaceContainerHighest = Color(0xFFDDD8EA)
)

private val VioletDarkColors = darkColorScheme(
    primary = Color(0xFFCBBFFF),
    onPrimary = Color(0xFF2B107D),
    primaryContainer = Color(0xFF3E2699),
    onPrimaryContainer = Color(0xFFE9E2FF),
    inversePrimary = Color(0xFF5D3CE0),
    secondary = Color(0xFFC7C2DC),
    onSecondary = Color(0xFF2E2A42),
    secondaryContainer = Color(0xFF444059),
    onSecondaryContainer = Color(0xFFE5DFFA),
    tertiary = Color(0xFFF7B1D7),
    onTertiary = Color(0xFF51123B),
    tertiaryContainer = Color(0xFF6B2852),
    onTertiaryContainer = Color(0xFFFFD8EC),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF13121A),
    onBackground = Color(0xFFE5E1EE),
    surface = Color(0xFF13121A),
    onSurface = Color(0xFFE5E1EE),
    surfaceVariant = Color(0xFF464453),
    onSurfaceVariant = Color(0xFFC7C3D4),
    outline = Color(0xFF918E9E),
    outlineVariant = Color(0xFF464453),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE5E1EE),
    inverseOnSurface = Color(0xFF302E38),
    surfaceDim = Color(0xFF13121A),
    surfaceBright = Color(0xFF393742),
    surfaceContainerLowest = Color(0xFF0D0C14),
    surfaceContainerLow = Color(0xFF1B1A23),
    surfaceContainer = Color(0xFF201F29),
    surfaceContainerHigh = Color(0xFF2A2934),
    surfaceContainerHighest = Color(0xFF353440)
)

// ────────────────────────── Warm Coral ──────────────────────────
private val CoralLightColors = lightColorScheme(
    primary = Color(0xFFB8351C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDED4),
    onPrimaryContainer = Color(0xFF3D0900),
    inversePrimary = Color(0xFFFFB49E),
    secondary = Color(0xFF75574E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDDD4),
    onSecondaryContainer = Color(0xFF2B1610),
    tertiary = Color(0xFF78590C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE096),
    onTertiaryContainer = Color(0xFF261900),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F6),
    onBackground = Color(0xFF231917),
    surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF231917),
    surfaceVariant = Color(0xFFF3DDD7),
    onSurfaceVariant = Color(0xFF52433E),
    outline = Color(0xFF85736E),
    outlineVariant = Color(0xFFD6C2BC),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF382E2B),
    inverseOnSurface = Color(0xFFFFEDE8),
    surfaceDim = Color(0xFFE8D6D1),
    surfaceBright = Color(0xFFFFFBFA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF0EC),
    surfaceContainer = Color(0xFFFAEAE5),
    surfaceContainerHigh = Color(0xFFF3E2DC),
    surfaceContainerHighest = Color(0xFFECDAD4)
)

private val CoralDarkColors = darkColorScheme(
    primary = Color(0xFFFFB49E),
    onPrimary = Color(0xFF5F1506),
    primaryContainer = Color(0xFF7D2211),
    onPrimaryContainer = Color(0xFFFFDED4),
    inversePrimary = Color(0xFFB8351C),
    secondary = Color(0xFFE4BEB3),
    onSecondary = Color(0xFF422A23),
    secondaryContainer = Color(0xFF5B3F37),
    onSecondaryContainer = Color(0xFFFFDDD4),
    tertiary = Color(0xFFE6C16A),
    onTertiary = Color(0xFF3E2D00),
    tertiaryContainer = Color(0xFF594200),
    onTertiaryContainer = Color(0xFFFFE096),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1210),
    onBackground = Color(0xFFEFDFDA),
    surface = Color(0xFF1A1210),
    onSurface = Color(0xFFEFDFDA),
    surfaceVariant = Color(0xFF52433E),
    onSurfaceVariant = Color(0xFFD6C2BC),
    outline = Color(0xFF9E8C87),
    outlineVariant = Color(0xFF52433E),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFEFDFDA),
    inverseOnSurface = Color(0xFF382E2B),
    surfaceDim = Color(0xFF1A1210),
    surfaceBright = Color(0xFF413734),
    surfaceContainerLowest = Color(0xFF130C0A),
    surfaceContainerLow = Color(0xFF231917),
    surfaceContainer = Color(0xFF281E1B),
    surfaceContainerHigh = Color(0xFF332825),
    surfaceContainerHighest = Color(0xFF3E332F)
)

// ────────────────────────── Berry Rose ──────────────────────────
private val RoseLightColors = lightColorScheme(
    primary = Color(0xFFB01E5A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCE8),
    onPrimaryContainer = Color(0xFF3E001A),
    inversePrimary = Color(0xFFFFB0CA),
    secondary = Color(0xFF725760),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCD9E4),
    onSecondaryContainer = Color(0xFF29151D),
    tertiary = Color(0xFF7C543A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBC5),
    onTertiaryContainer = Color(0xFF2E1403),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF22191C),
    surface = Color(0xFFFFF8F9),
    onSurface = Color(0xFF22191C),
    surfaceVariant = Color(0xFFF2DDE2),
    onSurfaceVariant = Color(0xFF514347),
    outline = Color(0xFF837377),
    outlineVariant = Color(0xFFD5C2C7),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF372E31),
    inverseOnSurface = Color(0xFFFDECEF),
    surfaceDim = Color(0xFFE7D6DA),
    surfaceBright = Color(0xFFFFFBFC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF0F4),
    surfaceContainer = Color(0xFFFAEAEF),
    surfaceContainerHigh = Color(0xFFF3E2E7),
    surfaceContainerHighest = Color(0xFFECDBE0)
)

private val RoseDarkColors = darkColorScheme(
    primary = Color(0xFFFFB0CA),
    onPrimary = Color(0xFF5F082D),
    primaryContainer = Color(0xFF78123D),
    onPrimaryContainer = Color(0xFFFFDCE8),
    inversePrimary = Color(0xFFB01E5A),
    secondary = Color(0xFFE0BEC9),
    onSecondary = Color(0xFF412A32),
    secondaryContainer = Color(0xFF594048),
    onSecondaryContainer = Color(0xFFFCD9E4),
    tertiary = Color(0xFFEEBB9B),
    onTertiary = Color(0xFF472711),
    tertiaryContainer = Color(0xFF613D25),
    onTertiaryContainer = Color(0xFFFFDBC5),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF191114),
    onBackground = Color(0xFFEFDFE3),
    surface = Color(0xFF191114),
    onSurface = Color(0xFFEFDFE3),
    surfaceVariant = Color(0xFF514347),
    onSurfaceVariant = Color(0xFFD5C2C7),
    outline = Color(0xFF9D8C91),
    outlineVariant = Color(0xFF514347),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFEFDFE3),
    inverseOnSurface = Color(0xFF372E31),
    surfaceDim = Color(0xFF191114),
    surfaceBright = Color(0xFF403639),
    surfaceContainerLowest = Color(0xFF120C0E),
    surfaceContainerLow = Color(0xFF22191C),
    surfaceContainer = Color(0xFF271D20),
    surfaceContainerHigh = Color(0xFF32282B),
    surfaceContainerHighest = Color(0xFF3D3236)
)

// ────────────────────────── Ocean Teal ──────────────────────────
private val TealLightColors = lightColorScheme(
    primary = Color(0xFF006773),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC9F2F7),
    onPrimaryContainer = Color(0xFF001F24),
    inversePrimary = Color(0xFF72D7E4),
    secondary = Color(0xFF486266),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE7EB),
    onSecondaryContainer = Color(0xFF051F23),
    tertiary = Color(0xFF415E91),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8E3FF),
    onTertiaryContainer = Color(0xFF001A41),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF4FAFB),
    onBackground = Color(0xFF161D1E),
    surface = Color(0xFFF4FAFB),
    onSurface = Color(0xFF161D1E),
    surfaceVariant = Color(0xFFDBE4E6),
    onSurfaceVariant = Color(0xFF3E484A),
    outline = Color(0xFF6E797B),
    outlineVariant = Color(0xFFBFC8CA),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2B3133),
    inverseOnSurface = Color(0xFFECF2F3),
    surfaceDim = Color(0xFFD4DBDC),
    surfaceBright = Color(0xFFF9FEFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF6F8),
    surfaceContainer = Color(0xFFE5F1F3),
    surfaceContainerHigh = Color(0xFFDEEAEC),
    surfaceContainerHighest = Color(0xFFD6E3E5)
)

private val TealDarkColors = darkColorScheme(
    primary = Color(0xFF72D7E4),
    onPrimary = Color(0xFF00363D),
    primaryContainer = Color(0xFF004C56),
    onPrimaryContainer = Color(0xFFC9F2F7),
    inversePrimary = Color(0xFF006773),
    secondary = Color(0xFFB1CBCE),
    onSecondary = Color(0xFF1B3438),
    secondaryContainer = Color(0xFF324B4F),
    onSecondaryContainer = Color(0xFFCCE7EB),
    tertiary = Color(0xFFACC7FF),
    onTertiary = Color(0xFF0A2F5F),
    tertiaryContainer = Color(0xFF284677),
    onTertiaryContainer = Color(0xFFD8E3FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1416),
    onBackground = Color(0xFFDDE4E5),
    surface = Color(0xFF0E1416),
    onSurface = Color(0xFFDDE4E5),
    surfaceVariant = Color(0xFF3E484A),
    onSurfaceVariant = Color(0xFFBFC8CA),
    outline = Color(0xFF899294),
    outlineVariant = Color(0xFF3E484A),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFDDE4E5),
    inverseOnSurface = Color(0xFF2B3133),
    surfaceDim = Color(0xFF0E1416),
    surfaceBright = Color(0xFF343A3C),
    surfaceContainerLowest = Color(0xFF090F10),
    surfaceContainerLow = Color(0xFF161D1E),
    surfaceContainer = Color(0xFF1B2223),
    surfaceContainerHigh = Color(0xFF252C2E),
    surfaceContainerHighest = Color(0xFF303739)
)

// ────────────────────────── Golden Amber ──────────────────────────
private val AmberLightColors = lightColorScheme(
    primary = Color(0xFF964900),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE5C7),
    onPrimaryContainer = Color(0xFF321300),
    inversePrimary = Color(0xFFFFBE70),
    secondary = Color(0xFF725B42),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFDE0C1),
    onSecondaryContainer = Color(0xFF291806),
    tertiary = Color(0xFF4B662B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDECA4),
    onTertiaryContainer = Color(0xFF102000),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF9F3),
    onBackground = Color(0xFF211A13),
    surface = Color(0xFFFFF9F3),
    onSurface = Color(0xFF211A13),
    surfaceVariant = Color(0xFFF1E0CE),
    onSurfaceVariant = Color(0xFF504538),
    outline = Color(0xFF837566),
    outlineVariant = Color(0xFFD4C4B3),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF372F27),
    inverseOnSurface = Color(0xFFFDF0E2),
    surfaceDim = Color(0xFFE6D8CA),
    surfaceBright = Color(0xFFFFFCF8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF3E7),
    surfaceContainer = Color(0xFFFAECDD),
    surfaceContainerHigh = Color(0xFFF3E4D5),
    surfaceContainerHighest = Color(0xFFECDDCD)
)

private val AmberDarkColors = darkColorScheme(
    primary = Color(0xFFFFBE70),
    onPrimary = Color(0xFF502400),
    primaryContainer = Color(0xFF6B3400),
    onPrimaryContainer = Color(0xFFFFE5C7),
    inversePrimary = Color(0xFF964900),
    secondary = Color(0xFFE1C4A6),
    onSecondary = Color(0xFF402D18),
    secondaryContainer = Color(0xFF58432C),
    onSecondaryContainer = Color(0xFFFDE0C1),
    tertiary = Color(0xFFB1CF8A),
    onTertiary = Color(0xFF213602),
    tertiaryContainer = Color(0xFF344E15),
    onTertiaryContainer = Color(0xFFCDECA4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF18120C),
    onBackground = Color(0xFFEEE1D5),
    surface = Color(0xFF18120C),
    onSurface = Color(0xFFEEE1D5),
    surfaceVariant = Color(0xFF504538),
    onSurfaceVariant = Color(0xFFD4C4B3),
    outline = Color(0xFF9C8E7F),
    outlineVariant = Color(0xFF504538),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFEEE1D5),
    inverseOnSurface = Color(0xFF372F27),
    surfaceDim = Color(0xFF18120C),
    surfaceBright = Color(0xFF3F3830),
    surfaceContainerLowest = Color(0xFF120D08),
    surfaceContainerLow = Color(0xFF211A13),
    surfaceContainer = Color(0xFF251F17),
    surfaceContainerHigh = Color(0xFF302921),
    surfaceContainerHighest = Color(0xFF3C342B)
)

private val EmeraldAmoledColors = amoledFrom(EmeraldDarkColors)
private val VioletAmoledColors = amoledFrom(VioletDarkColors)
private val CoralAmoledColors = amoledFrom(CoralDarkColors)
private val RoseAmoledColors = amoledFrom(RoseDarkColors)
private val TealAmoledColors = amoledFrom(TealDarkColors)
private val AmberAmoledColors = amoledFrom(AmberDarkColors)

