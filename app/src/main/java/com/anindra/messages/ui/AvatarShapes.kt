package com.anindra.messages.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.anindra.messages.data.AvatarShapeStyle
import com.anindra.messages.data.ListDensity
import com.anindra.messages.data.UnreadBadgeStyle
import com.anindra.messages.data.WallpaperConfig
import com.anindra.messages.data.WallpaperStore
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAvatarShape = compositionLocalOf { AvatarShapeStyle.CIRCLE }
val LocalListDensity = compositionLocalOf { ListDensity.DEFAULT }
val LocalPreviewLines = compositionLocalOf { 1 }
val LocalUnreadBadgeStyle = compositionLocalOf { UnreadBadgeStyle.CIRCLE }
val LocalGradientBubbles = compositionLocalOf { false }
val LocalFrostedBars = compositionLocalOf { false }
val LocalFloatingDatePill = compositionLocalOf { true }
val LocalWallpaperConfig = compositionLocalOf { WallpaperConfig() }

fun AvatarShapeStyle.toComposeShape(): Shape = when (this) {
    AvatarShapeStyle.CIRCLE -> CircleShape
    AvatarShapeStyle.SQUIRCLE -> RoundedCornerShape(32)
    AvatarShapeStyle.ROUNDED -> RoundedCornerShape(14.dp)
    AvatarShapeStyle.HEXAGON -> HexagonAvatarShape
}

private val HexagonAvatarShape: Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = size.width * 0.48f
    val ry = size.height * 0.48f
    for (i in 0 until 6) {
        val angle = (PI / 3.0 * i) - PI / 2.0
        val x = cx + (rx * cos(angle)).toFloat()
        val y = cy + (ry * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

fun Color.gradientPartner(): Color {
    val a = ((alpha * 255f).toInt().coerceIn(0, 255).toLong())
    val r = ((red * 255f).toInt().coerceIn(0, 255).toLong())
    val g = ((green * 255f).toInt().coerceIn(0, 255).toLong())
    val b = ((blue * 255f).toInt().coerceIn(0, 255).toLong())
    val packed = (a shl 24) or (r shl 16) or (g shl 8) or b
    return Color(WallpaperStore.gradientEndArgb(packed))
}
