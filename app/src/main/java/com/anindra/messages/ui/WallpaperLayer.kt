package com.anindra.messages.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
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
            .drawBehind {
                if (!isAmoled && config.imagePath.isBlank()) {
                    val primaryBloomAlpha = if (isLight) 0.55f else 0.22f
                    val tertiaryBloomAlpha = if (isLight) 0.42f else 0.16f
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cs.primaryContainer.copy(alpha = primaryBloomAlpha),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.14f),
                            radius = size.maxDimension * 0.78f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cs.tertiaryContainer.copy(alpha = tertiaryBloomAlpha),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.82f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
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
            val strokeColor = cs.primary.copy(alpha = if (isLight) 0.105f else 0.085f)
            val dotColor = cs.primary.copy(alpha = if (isLight) 0.11f else 0.08f)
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
                        val path = Path()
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
                    WallpaperPattern.NONE -> Unit
                }
            }
        }
    }
}
