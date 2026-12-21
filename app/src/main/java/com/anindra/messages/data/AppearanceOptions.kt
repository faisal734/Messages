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
    DIAMONDS("diamonds");

    companion object {
        fun fromKey(key: String?): WallpaperPattern =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class AppIconStyle(val key: String, val aliasClass: String) {
    DEFAULT("default", "com.anindra.messages.LauncherDefault"),
    AMOLED("amoled", "com.anindra.messages.LauncherAmoled"),
    PASTEL("pastel", "com.anindra.messages.LauncherPastel"),
    MONO("mono", "com.anindra.messages.LauncherMono");

    companion object {
        fun fromKey(key: String?): AppIconStyle =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

data class WallpaperConfig(
    val imagePath: String = "",
    val pattern: WallpaperPattern = WallpaperPattern.NONE,
    val dimPercent: Int = 30,
    val blurDp: Int = 0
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
        val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
        // Shift subtly toward cooler/deeper tone on light swatches, brighter on dark swatches.
        val nr = (if (luma > 0.55f) r * 0.88f else (r + 0.14f).coerceAtMost(1f))
        val ng = (if (luma > 0.55f) g * 0.90f else (g + 0.10f).coerceAtMost(1f))
        val nb = (if (luma > 0.55f) (b + 0.06f).coerceAtMost(1f) else (b + 0.20f).coerceAtMost(1f))
        val ri = (nr * 255f).toInt().coerceIn(0, 255).toLong()
        val gi = (ng * 255f).toInt().coerceIn(0, 255).toLong()
        val bi = (nb * 255f).toInt().coerceIn(0, 255).toLong()
        return (a shl 24) or (ri shl 16) or (gi shl 8) or bi
    }
}
