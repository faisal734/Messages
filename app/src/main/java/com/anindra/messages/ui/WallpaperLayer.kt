package com.anindra.messages.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.anindra.messages.data.WallpaperConfig
import com.anindra.messages.data.WallpaperPattern
import java.io.File

/**
 * Theme-adaptive background layer for conversations supporting either a local
 * Photo Picker wallpaper (with dim scrim and optional blur on API 31+) or a
 * subtle Material 3 geometric pattern drawn over an atmospheric ambient wash.
 */
@Composable
fun WallpaperLayer(
    config: WallpaperConfig,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val isAmoled = cs.background == Color.Black
    val isLight = cs.background.luminance() > 0.5f
    val baseBg = if (isLight && config.imagePath.isBlank()) cs.surfaceContainerLow else cs.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .drawWithCache {
                if (isAmoled || config.imagePath.isNotBlank()) {
                    onDrawBehind {}
                } else {
                    val primaryBloomAlpha = if (isLight) 0.55f else 0.22f
                    val tertiaryBloomAlpha = if (isLight) 0.42f else 0.16f
                    val primaryBrush = Brush.radialGradient(
                        colors = listOf(
                            cs.primaryContainer.copy(alpha = primaryBloomAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.14f),
                        radius = size.maxDimension * 0.78f
                    )
                    val tertiaryBrush = Brush.radialGradient(
                        colors = listOf(
                            cs.tertiaryContainer.copy(alpha = tertiaryBloomAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.82f),
                        radius = size.maxDimension * 0.72f
                    )
                    onDrawBehind {
                        drawRect(brush = primaryBrush)
                        drawRect(brush = tertiaryBrush)
                    }
                }
            }
    ) {
        val file = config.imagePath.takeIf { it.isNotBlank() }?.let { File(it) }
        if (file != null && file.exists()) {
            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && config.blurDp > 0) {
                Modifier.blur(config.blurDp.dp)
            } else {
                Modifier
            }
            AsyncImage(
                model = file,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurMod)
            )
            if (config.dimPercent > 0) {
                val alpha = (config.dimPercent.coerceIn(0, 85) / 100f)
                Box(modifier = Modifier.fillMaxSize().background(cs.background.copy(alpha = alpha)))
            }
        } else if (config.pattern != WallpaperPattern.NONE) {
            val opacityFactor = (config.patternOpacityPercent.coerceIn(20, 100) / 100f)
            val strokeColor = cs.primary.copy(alpha = (if (isLight) 0.105f else 0.085f) * opacityFactor)
            val dotColor = cs.primary.copy(alpha = (if (isLight) 0.11f else 0.08f) * opacityFactor)
            val secondaryWash = cs.tertiary.copy(alpha = (if (isLight) 0.10f else 0.08f) * opacityFactor)
            val containerWash = cs.primaryContainer.copy(alpha = (if (isLight) 0.58f else 0.30f) * opacityFactor)
            val tertiaryWash = cs.tertiaryContainer.copy(alpha = (if (isLight) 0.45f else 0.24f) * opacityFactor)
            val path = remember { Path() }
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (config.pattern) {
                    WallpaperPattern.DOTS -> {
                        val step = 28.dp.toPx()
                        var y = step / 2f
                        var row = 0
                        while (y < size.height + step) {
                            var x = if (row % 2 == 0) step / 2f else step
                            while (x < size.width + step) {
                                drawCircle(dotColor, radius = 2.dp.toPx(), center = Offset(x, y))
                                x += step
                            }
                            y += step
                            row++
                        }
                    }
                    WallpaperPattern.GRID -> {
                        val step = 32.dp.toPx()
                        val w = 1.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawLine(strokeColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = w)
                            x += step
                        }
                        var y = 0f
                        while (y < size.height) {
                            drawLine(strokeColor, Offset(0f, y), Offset(size.width, y), strokeWidth = w)
                            y += step
                        }
                    }
                    WallpaperPattern.DIAGONAL -> {
                        val step = 26.dp.toPx()
                        val w = 1.2.dp.toPx()
                        var start = -size.height
                        while (start < size.width + size.height) {
                            drawLine(
                                strokeColor,
                                Offset(start, 0f),
                                Offset(start + size.height, size.height),
                                strokeWidth = w
                            )
                            start += step
                        }
                    }
                    WallpaperPattern.DIAMONDS -> {
                        val step = 44.dp.toPx()
                        val half = step / 2f
                        var y = 0f
                        while (y < size.height + step) {
                            var x = 0f
                            while (x < size.width + step) {
                                path.reset()
                                path.moveTo(x, y - half * 0.65f)
                                path.lineTo(x + half * 0.65f, y)
                                path.lineTo(x, y + half * 0.65f)
                                path.lineTo(x - half * 0.65f, y)
                                path.close()
                                drawPath(path, strokeColor, style = Stroke(width = 1.dp.toPx()))
                                x += step
                            }
                            y += step
                        }
                    }
                    WallpaperPattern.AURORA -> {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(containerWash, Color.Transparent),
                                center = Offset(size.width * 0.18f, size.height * 0.18f),
                                radius = size.maxDimension * 0.85f
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(tertiaryWash, Color.Transparent),
                                center = Offset(size.width * 0.82f, size.height * 0.48f),
                                radius = size.maxDimension * 0.78f
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(cs.secondaryContainer.copy(alpha = (if (isLight) 0.50f else 0.22f) * opacityFactor), Color.Transparent),
                                center = Offset(size.width * 0.35f, size.height * 0.90f),
                                radius = size.maxDimension * 0.74f
                            )
                        )
                    }
                    WallpaperPattern.WAVES -> {
                        val bandStep = 36.dp.toPx()
                        val amp = 10.dp.toPx()
                        val w = 1.3.dp.toPx()
                        var baseY = bandStep * 0.5f
                        var row = 0
                        while (baseY < size.height + bandStep) {
                            path.reset()
                            val phase = if (row % 2 == 0) 0f else 1.6f
                            var x = 0f
                            path.moveTo(0f, baseY)
                            val seg = 18.dp.toPx()
                            while (x <= size.width + seg) {
                                val angle = (x / 72.dp.toPx()) * Math.PI.toFloat() * 2f + phase
                                val y = baseY + kotlin.math.sin(angle) * amp
                                path.lineTo(x, y)
                                x += seg
                            }
                            drawPath(path, if (row % 2 == 0) strokeColor else secondaryWash, style = Stroke(width = w))
                            baseY += bandStep
                            row++
                        }
                    }
                    WallpaperPattern.SPARKLES -> {
                        val step = 52.dp.toPx()
                        val starR = 5.5.dp.toPx()
                        var y = step * 0.45f
                        var row = 0
                        while (y < size.height + step) {
                            var x = if (row % 2 == 0) step * 0.45f else step * 0.95f
                            var col = 0
                            while (x < size.width + step) {
                                if ((row + col) % 2 == 0) {
                                    path.reset()
                                    path.moveTo(x, y - starR)
                                    path.quadraticTo(x, y, x + starR, y)
                                    path.quadraticTo(x, y, x, y + starR)
                                    path.quadraticTo(x, y, x - starR, y)
                                    path.quadraticTo(x, y, x, y - starR)
                                    path.close()
                                    drawPath(path, if (col % 3 == 0) secondaryWash else dotColor)
                                } else {
                                    drawCircle(dotColor, radius = 1.6.dp.toPx(), center = Offset(x, y))
                                }
                                x += step
                                col++
                            }
                            y += step
                            row++
                        }
                    }
                    WallpaperPattern.BLOBS -> {
                        drawCircle(containerWash, radius = size.minDimension * 0.34f, center = Offset(size.width * 0.14f, size.height * 0.20f))
                        drawCircle(tertiaryWash, radius = size.minDimension * 0.28f, center = Offset(size.width * 0.88f, size.height * 0.28f))
                        drawCircle(cs.secondaryContainer.copy(alpha = (if (isLight) 0.42f else 0.18f) * opacityFactor), radius = size.minDimension * 0.30f, center = Offset(size.width * 0.72f, size.height * 0.78f))
                        drawCircle(containerWash, radius = size.minDimension * 0.22f, center = Offset(size.width * 0.24f, size.height * 0.84f))
                    }
                    WallpaperPattern.GEOMETRIC -> {
                        val step = 50.dp.toPx()
                        val r = step * 0.34f
                        val stroke = Stroke(width = 1.dp.toPx())
                        var y = step * 0.5f
                        var row = 0
                        while (y < size.height + step) {
                            var x = if (row % 2 == 0) step * 0.5f else step
                            while (x < size.width + step) {
                                drawCircle(strokeColor, radius = r, center = Offset(x, y), style = stroke)
                                drawCircle(secondaryWash, radius = r * 0.48f, center = Offset(x, y), style = stroke)
                                x += step
                            }
                            y += step * 0.86f
                            row++
                        }
                    }
                    WallpaperPattern.GRAIN -> {
                        val step = 14.dp.toPx()
                        var y = step * 0.5f
                        var row = 0
                        while (y < size.height + step) {
                            var x = step * 0.5f
                            var col = 0
                            while (x < size.width + step) {
                                val hash = ((row * 31 + col * 17) and 7)
                                if (hash < 4) {
                                    val dx = ((hash - 2) * 1.4f).dp.toPx()
                                    val dy = (((row + col) % 3 - 1) * 1.2f).dp.toPx()
                                    drawCircle(
                                        dotColor.copy(alpha = dotColor.alpha * (0.55f + (hash * 0.1f))),
                                        radius = (0.9f + (hash % 2) * 0.45f).dp.toPx(),
                                        center = Offset(x + dx, y + dy)
                                    )
                                }
                                x += step
                                col++
                            }
                            y += step
                            row++
                        }
                    }
                    WallpaperPattern.NONE -> Unit
                }
            }
        }
    }
}
