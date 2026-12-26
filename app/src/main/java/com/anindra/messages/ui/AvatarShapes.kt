package com.anindra.messages.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.anindra.messages.data.AvatarShapeStyle
import com.anindra.messages.data.BubbleShapeStyle
import com.anindra.messages.data.ChatStylePalette
import com.anindra.messages.data.ListDensity
import com.anindra.messages.data.ListStyle
import com.anindra.messages.data.UnreadBadgeStyle
import com.anindra.messages.data.WallpaperConfig
import com.anindra.messages.data.WallpaperStore
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAvatarShape = compositionLocalOf { AvatarShapeStyle.CIRCLE }
val LocalListDensity = compositionLocalOf { ListDensity.DEFAULT }
val LocalListStyle = compositionLocalOf { ListStyle.DEFAULT }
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

fun BubbleShapeStyle.composeShape(position: BubblePosition, isMe: Boolean): Shape {
    val c = corners(position, isMe)
    return if (isCutCorner) {
        CutCornerShape(
            topStart = c.topStart.dp,
            topEnd = c.topEnd.dp,
            bottomStart = c.bottomStart.dp,
            bottomEnd = c.bottomEnd.dp
        )
    } else {
        c.toShape()
    }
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

fun Color.toPackedArgb(): Long {
    val a = ((alpha * 255f).toInt().coerceIn(0, 255).toLong())
    val r = ((red * 255f).toInt().coerceIn(0, 255).toLong())
    val g = ((green * 255f).toInt().coerceIn(0, 255).toLong())
    val b = ((blue * 255f).toInt().coerceIn(0, 255).toLong())
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

fun Color.gradientPartner(): Color = Color(WallpaperStore.gradientEndArgb(toPackedArgb()))

fun contrastInkForColor(background: Color): Color =
    Color(ChatStylePalette.contrastTextArgb(background.toPackedArgb()))

fun contrastInkForColors(start: Color, end: Color): Color =
    contrastInkForColor(lerp(start, end, 0.5f))

