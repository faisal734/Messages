package com.anindra.messages.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

private val QUICK_SWATCHES = listOf(
    0xFFFFFFFFL, 0xFF111111L, 0xFF000000L, 0xFF0B57D0L, 0xFF38BDF8L, 0xFF00796BL,
    0xFF2DD4BFL, 0xFF2E7D32L, 0xFF7C3AEDL, 0xFF6A1B9AL, 0xFFC2185BL, 0xFFE64A19L,
    0xFFF59E0BL, 0xFFD4AF37L, 0xFF1E293BL, 0xFF37474FL, 0xFFEDE9FEL, 0xFFE0F2F1L,
    0xFFFFF3E0L, 0xFFFCE4ECL, 0xFFD3E3FDL, 0xFF0F172AL
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FreeColorPickerDialog(
    title: String,
    initialArgb: Long?,
    fallbackArgb: Long,
    contrastAgainstArgb: Long? = null,
    onPick: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val startArgb = initialArgb ?: fallbackArgb
    val initialHsv = remember(startArgb) { argbToHsv(startArgb) }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }
    val currentArgb = hsvToArgb(hue, sat, value)
    var hexInput by remember(startArgb) { mutableStateOf(formatHex6(startArgb)) }
    var hexError by remember { mutableStateOf(false) }

    val cs = MaterialTheme.colorScheme

    fun applyHsv(h: Float, s: Float, v: Float) {
        hue = h.coerceIn(0f, 360f)
        sat = s.coerceIn(0f, 1f)
        value = v.coerceIn(0f, 1f)
        hexInput = formatHex6(hsvToArgb(hue, sat, value))
        hexError = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = cs.surfaceContainerLow,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 460.dp)
                    .testTag("free_color_picker_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(currentArgb))
                                .border(1.5.dp, cs.outlineVariant, CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                        }
                    }

                    // 2D Saturation / Value square
                    val currentHue by rememberUpdatedState(hue)
                    val hueBrush = remember(hue) {
                        Brush.horizontalGradient(listOf(Color.White, Color(hsvToArgb(hue, 1f, 1f))))
                    }
                    val valueBrush = remember {
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
                    }
                    val rainbowBrush = remember {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFF0000),
                                Color(0xFFFFFF00),
                                Color(0xFF00FF00),
                                Color(0xFF00FFFF),
                                Color(0xFF0000FF),
                                Color(0xFFFF00FF),
                                Color(0xFFFF0000)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, cs.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val s = (offset.x / size.width).coerceIn(0f, 1f)
                                    val v = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                                    applyHsv(currentHue, s, v)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val s = (change.position.x / size.width).coerceIn(0f, 1f)
                                    val v = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                                    applyHsv(currentHue, s, v)
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(hueBrush)
                            drawRect(valueBrush)
                            val cx = sat * size.width
                            val cy = (1f - value) * size.height
                            drawCircle(
                                color = Color.White,
                                radius = 10.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.55f),
                                radius = 12.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }

                    // Hue bar
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "درجة اللون (Hue)",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .clip(CircleShape)
                                .background(rainbowBrush)
                        )
                        Slider(
                            value = hue,
                            onValueChange = { applyHsv(it, sat, value) },
                            valueRange = 0f..360f
                        )
                    }

                    // HEX entry + contrast check
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = hexInput,
                                onValueChange = { text ->
                                    val cleaned = text.uppercase().filter { it in "0123456789ABCDEF#" }.take(7)
                                    hexInput = cleaned
                                    val parsed = parseHexArgb(cleaned)
                                    if (parsed != null) {
                                        val hsv = argbToHsv(parsed)
                                        hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                                        hexError = false
                                    } else {
                                        hexError = cleaned.replace("#", "").length >= 6
                                    }
                                },
                                label = { Text("HEX") },
                                singleLine = true,
                                isError = hexError,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                modifier = Modifier.weight(1f).testTag("color_picker_hex_input")
                            )
                        }
                        if (contrastAgainstArgb != null) {
                            val ratio = contrastRatio(currentArgb, contrastAgainstArgb)
                            val ok = ratio >= 4.5
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (ok) cs.primaryContainer else cs.errorContainer
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Contrast,
                                        contentDescription = null,
                                        tint = if (ok) cs.onPrimaryContainer else cs.onErrorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${"%.1f".format(ratio)}:1",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ok) cs.onPrimaryContainer else cs.onErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    // Quick swatches
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QUICK_SWATCHES.forEach { argb ->
                            val selected = (argb and 0xFFFFFFL) == (currentArgb and 0xFFFFFFL)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.6f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        val hsv = argbToHsv(argb)
                                        applyHsv(hsv[0], hsv[1], hsv[2])
                                    }
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(com.anindra.messages.data.ChatStylePalette.contrastTextArgb(argb)),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { onPick(null) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تلقائي")
                        }
                        Spacer(Modifier.weight(1f))
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = CircleShape,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("إلغاء")
                        }
                        Button(
                            onClick = { onPick(currentArgb) },
                            shape = CircleShape,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("color_picker_apply")
                        ) {
                            Text("تطبيق")
                        }
                    }
                }
            }
        }
    }
}

internal fun formatHex6(argb: Long): String = "#%06X".format(argb and 0xFFFFFFL)

internal fun parseHexArgb(raw: String): Long? {
    val clean = raw.trim().removePrefix("#")
    val value = clean.toLongOrNull(16) ?: return null
    return when (clean.length) {
        3 -> {
            val expanded = buildString(6) {
                for (ch in clean) {
                    append(ch)
                    append(ch)
                }
            }
            expanded.toLongOrNull(16)?.let { 0xFF000000L or it }
        }
        6 -> 0xFF000000L or value
        8 -> value and 0xFFFFFFFFL
        else -> null
    }
}

internal fun contrastRatio(argb1: Long, argb2: Long): Double {
    val l1 = relLuminance(argb1)
    val l2 = relLuminance(argb2)
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

private fun relLuminance(argb: Long): Double {
    fun linear(c: Int): Double {
        val v = c / 255.0
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
    val r = ((argb shr 16) and 0xFF).toInt()
    val g = ((argb shr 8) and 0xFF).toInt()
    val b = (argb and 0xFF).toInt()
    return 0.2126 * linear(r) + 0.7152 * linear(g) + 0.0722 * linear(b)
}

internal fun argbToHsv(argb: Long): FloatArray {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC
    val h = when {
        delta == 0f -> 0f
        maxC == r -> (60f * (((g - b) / delta) % 6f) + 360f) % 360f
        maxC == g -> (60f * (((b - r) / delta) + 2f) + 360f) % 360f
        else -> (60f * (((r - g) / delta) + 4f) + 360f) % 360f
    }
    val s = if (maxC == 0f) 0f else delta / maxC
    return floatArrayOf(h, s, maxC)
}

internal fun hsvToArgb(h: Float, s: Float, v: Float): Long {
    val nh = ((h % 360f) + 360f) % 360f
    val c = v * s
    val x = c * (1f - abs((nh / 60f) % 2f - 1f))
    val m = v - c
    val (rp, gp, bp) = when {
        nh < 60f -> Triple(c, x, 0f)
        nh < 120f -> Triple(x, c, 0f)
        nh < 180f -> Triple(0f, c, x)
        nh < 240f -> Triple(0f, x, c)
        nh < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val ri = ((rp + m) * 255f + 0.5f).toInt().coerceIn(0, 255).toLong()
    val gi = ((gp + m) * 255f + 0.5f).toInt().coerceIn(0, 255).toLong()
    val bi = ((bp + m) * 255f + 0.5f).toInt().coerceIn(0, 255).toLong()
    return 0xFF000000L or (ri shl 16) or (gi shl 8) or bi
}

@Composable
internal fun ColorOverrideRow(
    label: String,
    colorArgb: Long?,
    fallbackColor: Color,
    contrastAgainstArgb: Long? = null,
    onPick: (Long?) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val effectiveColor = colorArgb?.let { Color(it) } ?: fallbackColor
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cs.surfaceContainerHigh,
        border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { open = true }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(effectiveColor)
                    .border(1.5.dp, cs.outlineVariant, CircleShape)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurface
                )
                Text(
                    text = if (colorArgb != null) formatHex6(colorArgb) else "تلقائي من السمة",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = if (colorArgb != null) FontFamily.Monospace else FontFamily.Default
                    ),
                    color = cs.onSurfaceVariant
                )
            }
            if (colorArgb != null) {
                TextButton(onClick = { onPick(null) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("إعادة")
                }
            }
        }
    }
    if (open) {
        FreeColorPickerDialog(
            title = label,
            initialArgb = colorArgb,
            fallbackArgb = fallbackColor.toArgb().toLong() and 0xFFFFFFFFL,
            contrastAgainstArgb = contrastAgainstArgb,
            onPick = {
                onPick(it)
                open = false
            },
            onDismiss = { open = false }
        )
    }
}
