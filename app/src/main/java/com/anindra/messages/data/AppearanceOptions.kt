package com.anindra.messages.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

enum class AvatarShapeStyle(val key: String) {
    CIRCLE("circle"),
    SQUIRCLE("squircle"),
    ROUNDED("rounded"),
    HEXAGON("hexagon");

    companion object {
        fun fromKey(key: String?): AvatarShapeStyle =
            entries.firstOrNull { it.key == key } ?: CIRCLE
    }
}

enum class ListDensity(val key: String, val verticalPaddingDp: Int, val avatarSizeDp: Int, val rowGapDp: Int) {
    COMPACT("compact", 8, 42, 2),
    DEFAULT("default", 13, 48, 3),
    COZY("cozy", 18, 54, 5);

    companion object {
        fun fromKey(key: String?): ListDensity =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

enum class UnreadBadgeStyle(val key: String) {
    PILL("pill"),
    CIRCLE("circle"),
    DOT("dot"),
    OUTLINED("outlined");

    companion object {
        fun fromKey(key: String?): UnreadBadgeStyle =
            entries.firstOrNull { it.key == key } ?: CIRCLE
    }
}

enum class WallpaperPattern(val key: String) {
    NONE("none"),
    DOTS("dots"),
    GRID("grid"),
    DIAGONAL("diagonal"),
    DIAMONDS("diamonds"),
    AURORA("aurora"),
    WAVES("waves"),
    SPARKLES("sparkles"),
    BLOBS("blobs"),
    GEOMETRIC("geometric"),
    GRAIN("grain");

    companion object {
        fun fromKey(key: String?): WallpaperPattern =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class AppIconStyle(val key: String, val aliasClass: String) {
    DEFAULT("default", "com.anindra.messages.LauncherDefault"),
    AMOLED("amoled", "com.anindra.messages.LauncherAmoled"),
    PASTEL("pastel", "com.anindra.messages.LauncherPastel"),
    MONO("mono", "com.anindra.messages.LauncherMono"),
    GLOSSY("glossy", "com.anindra.messages.LauncherGlossy"),
    EMERALD("emerald", "com.anindra.messages.LauncherEmerald"),
    VIOLET("violet", "com.anindra.messages.LauncherViolet"),
    CORAL("coral", "com.anindra.messages.LauncherCoral"),
    TEAL("teal", "com.anindra.messages.LauncherTeal"),
    GOLD("gold", "com.anindra.messages.LauncherGold"),
    CRIMSON("crimson", "com.anindra.messages.LauncherCrimson");

    companion object {
        fun fromKey(key: String?): AppIconStyle =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

enum class NotificationIconStyle(val key: String) {
    DEFAULT("default"),
    HEART("heart"),
    ENVELOPE("envelope"),
    STAR("star"),
    BELL("bell"),
    BOLT("bolt"),
    PAPER_PLANE("paper_plane"),
    FORUM("forum"),
    SHIELD("shield"),
    SMILE("smile"),
    CROWN("crown"),
    DIAMOND("diamond"),
    LOCK("lock"),
    FLAG("flag"),
    LOCATION("location"),
    CAMERA("camera"),
    MUSIC("music"),
    FIRE("fire"),
    GIFT("gift"),
    BOOKMARK("bookmark");

    companion object {
        fun fromKey(key: String?): NotificationIconStyle =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

data class WallpaperConfig(
    val imagePath: String = "",
    val pattern: WallpaperPattern = WallpaperPattern.NONE,
    val dimPercent: Int = 30,
    val blurDp: Int = 0,
    val patternOpacityPercent: Int = 100
) {
    val hasVisual: Boolean
        get() = imagePath.isNotBlank() || pattern != WallpaperPattern.NONE
}

/**
 * Copies user-selected Photo Picker images into app-internal storage so no
 * storage permissions are ever requested and wallpapers survive restarts.
 */
object WallpaperStore {
    private const val DIR_NAME = "wallpapers"

    private fun dir(context: Context): File = File(context.filesDir, DIR_NAME).apply { mkdirs() }

    private fun fileFor(context: Context, scopeKey: String): File =
        File(dir(context), "wp_${scopeKey.replace(Regex("[^a-zA-Z0-9_]"), "_")}.img")

    fun saveImage(context: Context, uri: Uri, scopeKey: String): String? = runCatching {
        val out = fileFor(context, scopeKey)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(out).use { output -> input.copyTo(output) }
        } ?: return null
        out.absolutePath
    }.getOrNull()

    fun clearImage(context: Context, scopeKey: String) {
        runCatching {
            val f = fileFor(context, scopeKey)
            if (f.exists()) f.delete()
        }
    }

    /** Pure helper deriving a smooth tonal gradient partner ARGB for outgoing bubbles. */
    fun gradientEndArgb(baseArgb: Long): Long {
        val a = (baseArgb ushr 24) and 0xFF
        val r = ((baseArgb ushr 16) and 0xFF).toFloat() / 255f
        val g = ((baseArgb ushr 8) and 0xFF).toFloat() / 255f
        val b = (baseArgb and 0xFF).toFloat() / 255f
        val maxC = maxOf(r, g, b)
        val minC = minOf(r, g, b)
        val delta = maxC - minC
        val l = (maxC + minC) / 2f
        val s = if (delta == 0f) 0f else delta / (1f - kotlin.math.abs(2f * l - 1f))
        var h = when {
            delta == 0f -> 210f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }
        if (h < 0f) h += 360f
        val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
        // Shift hue by ~20 degrees and tune saturation/lightness so both pastel light and deep dark bubbles get a silky 2-tone sheen.
        val nh = (h + 20f) % 360f
        val ns = if (luma > 0.55f) (s + 0.14f).coerceIn(0.28f, 0.92f) else (s + 0.10f).coerceIn(0.32f, 0.94f)
        val nl = if (luma > 0.55f) (l - 0.075f).coerceIn(0.62f, 0.88f) else (l + 0.09f).coerceIn(0.20f, 0.52f)
        val c = (1f - kotlin.math.abs(2f * nl - 1f)) * ns
        val x = c * (1f - kotlin.math.abs((nh / 60f) % 2f - 1f))
        val m = nl - c / 2f
        val (rp, gp, bp) = when {
            nh < 60f -> Triple(c, x, 0f)
            nh < 120f -> Triple(x, c, 0f)
            nh < 180f -> Triple(0f, c, x)
            nh < 240f -> Triple(0f, x, c)
            nh < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        val ri = ((rp + m) * 255f).toInt().coerceIn(0, 255).toLong()
        val gi = ((gp + m) * 255f).toInt().coerceIn(0, 255).toLong()
        val bi = ((bp + m) * 255f).toInt().coerceIn(0, 255).toLong()
        val out = (a shl 24) or (ri shl 16) or (gi shl 8) or bi
        return if (out == baseArgb) (baseArgb xor 0x00080402L) else out
    }
}
