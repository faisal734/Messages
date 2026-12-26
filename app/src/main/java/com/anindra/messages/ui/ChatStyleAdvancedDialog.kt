package com.anindra.messages.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.anindra.messages.ui.BubblePosition
import com.anindra.messages.data.BubbleMetaPlacement
import com.anindra.messages.data.ChatLayoutMode
import com.anindra.messages.data.ChatStyle
import com.anindra.messages.data.ChatStylePalette
import com.anindra.messages.data.ChatStylePresets
import com.anindra.messages.data.ComposerVisualStyle
import com.anindra.messages.data.DateDividerStyle
import com.anindra.messages.data.SavedStyleTemplate
import com.anindra.messages.ui.theme.waIncomingBubble
import com.anindra.messages.ui.theme.waOnIncomingBubble
import com.anindra.messages.ui.theme.waOnOutgoingBubble
import com.anindra.messages.ui.theme.waOutgoingBubble
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChatStyleStudioDialog(
    initialStyle: ChatStyle,
    hasCopiedStyle: Boolean,
    savedTemplates: List<SavedStyleTemplate>,
    onCopyStyle: (ChatStyle) -> Unit,
    onPasteStyle: () -> ChatStyle?,
    onSaveTemplate: (String, ChatStyle) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onApply: (ChatStyle) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var draft by remember(initialStyle) { mutableStateOf(initialStyle) }
    var activeTab by remember { mutableIntStateOf(0) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    val outFallback = cs.waOutgoingBubble.toArgb().toLong() and 0xFFFFFFFFL
    val inFallback = cs.waIncomingBubble.toArgb().toLong() and 0xFFFFFFFFL
    val outEffective = draft.outgoingArgb ?: outFallback
    val inEffective = draft.incomingArgb ?: inFallback

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = cs.surfaceContainerLow,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .widthIn(max = 600.dp)
                    .fillMaxHeight(0.92f)
                    .testTag("chat_style_studio_dialog")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "استوديو تصميم المحادثة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ألوان حرة، قوالب جاهزة، هندسة الفقاعات، والخلفية",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onReset) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = "إعادة الافتراضي")
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                        }
                    }

                    ChatStyleStudioPreview(
                        style = draft,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    val tabs = listOf("القوالب والنسخ", "الألوان الحرة", "الفقاعات والخط", "التخطيط والأشرطة")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            FilterChip(
                                selected = activeTab == idx,
                                onClick = { activeTab = idx },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (activeTab) {
                            0 -> {
                                Text("قوالب المحادثة الجاهزة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ChatStylePresets.all.forEach { preset ->
                                        val selected = draft.copy(wallpaper = preset.style.wallpaper, notificationIcon = preset.style.notificationIcon) == preset.style
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                draft = preset.style.copy(
                                                    wallpaper = draft.wallpaper,
                                                    notificationIcon = draft.notificationIcon
                                                )
                                            },
                                            label = { Text(preset.nameAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }

                                if (savedTemplates.isNotEmpty()) {
                                    Text("قوالبك المحفوظة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        savedTemplates.forEach { tpl ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = cs.surfaceContainerHigh,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .clickable {
                                                        draft = ChatStyle.fromJson(tpl.payload, draft.wallpaper)
                                                    }
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                                                ) {
                                                    Text(tpl.name, modifier = Modifier.weight(1f))
                                                    IconButton(onClick = { onDeleteTemplate(tpl.id) }) {
                                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Text("إدارة ومشاركة التنسيق", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        onCopyStyle(draft)
                                        Toast.makeText(context, "تم نسخ تنسيق المحادثة", Toast.LENGTH_SHORT).show()
                                    }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("نسخ التنسيق")
                                    }
                                    if (hasCopiedStyle) {
                                        OutlinedButton(onClick = {
                                            onPasteStyle()?.let { pasted ->
                                                draft = pasted.copy(wallpaper = draft.wallpaper)
                                                Toast.makeText(context, "تم لصق التنسيق", Toast.LENGTH_SHORT).show()
                                            }
                                        }, modifier = Modifier.heightIn(min = 48.dp)) {
                                            Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("لصق التنسيق")
                                        }
                                    }
                                    OutlinedButton(onClick = { showSaveDialog = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("حفظ كقالب")
                                    }
                                    OutlinedButton(onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("chat_style_json", draft.toExtendedJson()))
                                        Toast.makeText(context, "تم تصدير JSON إلى الحافظة", Toast.LENGTH_SHORT).show()
                                    }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text("تصدير JSON")
                                    }
                                    OutlinedButton(onClick = { showImportDialog = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text("استيراد JSON")
                                    }
                                }
                            }
                            1 -> {
                                ColorOverrideRow("لون فقاعة الصادر", draft.outgoingCustomArgb, cs.waOutgoingBubble) {
                                    draft = draft.copy(outgoingCustomArgb = it)
                                }
                                ColorOverrideRow("نهاية تدرج الصادر", draft.outgoingGradientEndArgb, cs.primary) {
                                    draft = draft.copy(outgoingGradientEndArgb = it)
                                }
                                ColorOverrideRow("لون نص الصادر", draft.outgoingTextCustomArgb, cs.waOnOutgoingBubble, contrastAgainstArgb = outEffective) {
                                    draft = draft.copy(outgoingTextCustomArgb = it)
                                }
                                ColorOverrideRow("لون فقاعة الوارد", draft.incomingCustomArgb, cs.waIncomingBubble) {
                                    draft = draft.copy(incomingCustomArgb = it)
                                }
                                ColorOverrideRow("نهاية تدرج الوارد", draft.incomingGradientEndArgb, cs.surfaceContainerHigh) {
                                    draft = draft.copy(incomingGradientEndArgb = it)
                                }
                                ColorOverrideRow("لون نص الوارد", draft.incomingTextCustomArgb, cs.waOnIncomingBubble, contrastAgainstArgb = inEffective) {
                                    draft = draft.copy(incomingTextCustomArgb = it)
                                }
                                ColorOverrideRow("لون التمييز العام", draft.accentCustomArgb, cs.primary) {
                                    draft = draft.copy(accentCustomArgb = it)
                                }
                                ColorOverrideRow("لون الإطار والحدود", draft.borderCustomArgb, cs.primary) {
                                    draft = draft.copy(borderCustomArgb = it)
                                }
                                ColorOverrideRow("لون الروابط", draft.linkCustomArgb, cs.primary) {
                                    draft = draft.copy(linkCustomArgb = it)
                                }
                                ColorOverrideRow("خلفية الرد المقتبس", draft.quoteBgCustomArgb, cs.surfaceContainerHighest) {
                                    draft = draft.copy(quoteBgCustomArgb = it)
                                }
                                ColorOverrideRow("لون الوقت وعلامة التسليم", draft.metaCustomArgb, cs.onSurfaceVariant) {
                                    draft = draft.copy(metaCustomArgb = it)
                                }
                                ColorOverrideRow("لون خلفية المحادثة", draft.bgColorCustomArgb, cs.background) {
                                    draft = draft.copy(bgColorCustomArgb = it)
                                }
                                ColorOverrideRow("نهاية تدرج الخلفية", draft.bgGradientEndArgb, cs.surfaceContainerLow) {
                                    draft = draft.copy(bgGradientEndArgb = it)
                                }
                                ColorOverrideRow("لون الشريط العلوي", draft.topBarBgCustomArgb, cs.surfaceContainerLow) {
                                    draft = draft.copy(topBarBgCustomArgb = it)
                                }
                                ColorOverrideRow("لون شريط الكتابة", draft.composerBgCustomArgb, cs.surfaceContainerHigh) {
                                    draft = draft.copy(composerBgCustomArgb = it)
                                }
                                ColorOverrideRow("لون زر الإرسال", draft.sendButtonBgCustomArgb, cs.primary) {
                                    draft = draft.copy(sendButtonBgCustomArgb = it)
                                }
                            }
                            2 -> {
                                ToggleSettingRow("تفعيل تدرج الفقاعات", null, draft.gradientBubbles) {
                                    draft = draft.copy(gradientBubbles = it)
                                }
                                ToggleSettingRow("تفعيل إطار الفقاعات", null, draft.borderEnabled) {
                                    draft = draft.copy(borderEnabled = it)
                                }
                                SliderSettingRow("انحناء الزوايا المخصص", if (draft.customCornerDp < 0) "حسب الشكل" else "${draft.customCornerDp} dp", if (draft.customCornerDp < 0) 18f else draft.customCornerDp.toFloat(), 0f..32f) {
                                    draft = draft.copy(customCornerDp = it.roundToInt())
                                }
                                if (draft.customCornerDp >= 0) {
                                    TextButton(onClick = { draft = draft.copy(customCornerDp = -1) }) {
                                        Text("إرجاع الانحناء حسب شكل الفقاعة")
                                    }
                                }
                                SliderSettingRow("سماكة الإطار", "${"%.1f".format(draft.borderWidthDp)} dp", draft.borderWidthDp, 0.5f..4f) {
                                    draft = draft.copy(borderWidthDp = it)
                                }
                                SliderSettingRow("شفافية الفقاعة", "${draft.bubbleAlphaPercent}%", draft.bubbleAlphaPercent.toFloat(), 35f..100f) {
                                    draft = draft.copy(bubbleAlphaPercent = it.roundToInt())
                                }
                                SliderSettingRow("العرض الأقصى للفقاعة", "${draft.maxBubbleWidthPercent}%", draft.maxBubbleWidthPercent.toFloat(), 65f..92f) {
                                    draft = draft.copy(maxBubbleWidthPercent = it.roundToInt())
                                }
                                SliderSettingRow("المسافة بين الرسائل", "${draft.messageGapDp} dp", draft.messageGapDp.toFloat(), 1f..12f) {
                                    draft = draft.copy(messageGapDp = it.roundToInt())
                                }
                                SliderSettingRow("الحشو الأفقي", "${draft.bubblePaddingH} dp", draft.bubblePaddingH.toFloat(), 8f..22f) {
                                    draft = draft.copy(bubblePaddingH = it.roundToInt())
                                }
                                SliderSettingRow("الحشو العمودي", "${draft.bubblePaddingV} dp", draft.bubblePaddingV.toFloat(), 5f..16f) {
                                    draft = draft.copy(bubblePaddingV = it.roundToInt())
                                }
                                SliderSettingRow("حجم خط الرسائل", "${draft.fontScalePercent}%", draft.fontScalePercent.toFloat(), 85f..135f) {
                                    draft = draft.copy(fontScalePercent = it.roundToInt())
                                }
                                SliderSettingRow("ارتفاع الأسطر", "${draft.lineHeightPercent}%", draft.lineHeightPercent.toFloat(), 95f..140f) {
                                    draft = draft.copy(lineHeightPercent = it.roundToInt())
                                }
                                ToggleSettingRow("خط عريض لنص الرسائل", null, draft.fontWeightBold) {
                                    draft = draft.copy(fontWeightBold = it)
                                }
                            }
                            3 -> {
                                Text("نمط عرض الرسائل", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ChatLayoutMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = draft.layoutMode == mode,
                                            onClick = { draft = draft.copy(layoutMode = mode) },
                                            label = { Text(mode.labelAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Text("شكل شريط الكتابة السفلي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ComposerVisualStyle.entries.forEach { mode ->
                                        FilterChip(
                                            selected = draft.composerStyle == mode,
                                            onClick = { draft = draft.copy(composerStyle = mode) },
                                            label = { Text(mode.labelAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Text("شكل فاصل الأيام", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DateDividerStyle.entries.forEach { mode ->
                                        FilterChip(
                                            selected = draft.dateDividerStyle == mode,
                                            onClick = { draft = draft.copy(dateDividerStyle = mode) },
                                            label = { Text(mode.labelAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Text("موضع الوقت وعلامة التسليم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BubbleMetaPlacement.entries.forEach { mode ->
                                        FilterChip(
                                            selected = draft.metaPlacement == mode,
                                            onClick = { draft = draft.copy(metaPlacement = mode) },
                                            label = { Text(mode.labelAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(onClick = onDismiss, shape = CircleShape, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("إلغاء")
                        }
                        Button(
                            onClick = { onApply(draft) },
                            shape = CircleShape,
                            modifier = Modifier.weight(1.4f).heightIn(min = 48.dp).testTag("chat_style_studio_apply")
                        ) {
                            Text("تطبيق على المحادثة")
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("حفظ كقالب محادثة") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم القالب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = {
                    onSaveTemplate(name.trim(), draft)
                    showSaveDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("إلغاء") } }
        )
    }

    if (showImportDialog) {
        var pasted by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("استيراد قالب محادثة (JSON)") },
            text = {
                OutlinedTextField(
                    value = pasted,
                    onValueChange = { pasted = it },
                    label = { Text("الصق JSON هنا") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(enabled = pasted.isNotBlank(), onClick = {
                    draft = ChatStyle.fromJson(pasted, draft.wallpaper)
                    showImportDialog = false
                }) { Text("استيراد") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun ChatStyleStudioPreview(style: ChatStyle, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val bgStart = style.bgColorCustomArgb?.let { Color(it) } ?: cs.background
    val bgEnd = style.bgGradientEndArgb?.let { Color(it) } ?: bgStart
    val alpha = if (style.layoutMode == ChatLayoutMode.GLASS) (style.bubbleAlphaPercent.coerceAtMost(84) / 100f) else (style.bubbleAlphaPercent / 100f)
    val outBg = (style.outgoingArgb?.let { Color(it) } ?: cs.waOutgoingBubble).copy(alpha = alpha)
    val outEnd = (style.outgoingGradientEndArgb?.let { Color(it) } ?: outBg).copy(alpha = alpha)
    val inBg = (style.incomingArgb?.let { Color(it) } ?: cs.waIncomingBubble).copy(alpha = alpha)
    val outInk = style.resolvedOutgoingTextArgb()?.let { Color(it) }
        ?: style.outgoingArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.waOnOutgoingBubble
    val inInk = style.resolvedIncomingTextArgb()?.let { Color(it) }
        ?: style.incomingArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.waOnIncomingBubble
    val accent = style.accentArgb?.let { Color(it) } ?: cs.primary
    val borderColor = style.borderArgb?.let { Color(it) } ?: accent
    val linkColor = style.linkCustomArgb?.let { Color(it) } ?: accent
    val composerBg = style.composerBgCustomArgb?.let { Color(it) } ?: cs.surfaceContainerHigh
    val sendBg = style.sendButtonBgCustomArgb?.let { Color(it) } ?: accent
    val outShape = style.resolvedCorners(BubblePosition.SINGLE, true).toShape()
    val inShape = style.resolvedCorners(BubblePosition.SINGLE, false).toShape()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
            .border(1.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(style.messageGapDp.coerceIn(2, 8).dp)
    ) {
        // Date divider
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (style.dateDividerStyle) {
                DateDividerStyle.PILL -> Surface(shape = CircleShape, color = cs.surfaceContainerHigh.copy(alpha = 0.85f)) {
                    Text("اليوم", fontSize = 10.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp))
                }
                DateDividerStyle.LINE -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = borderColor.copy(alpha = 0.4f))
                    Text(" اليوم ", fontSize = 10.sp, color = cs.onSurfaceVariant)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = borderColor.copy(alpha = 0.4f))
                }
                DateDividerStyle.MINIMAL -> Text("اليوم", fontSize = 10.sp, color = cs.onSurfaceVariant)
            }
        }
        // Incoming bubble
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (style.layoutMode == ChatLayoutMode.ACCENT_BAR) {
                    Box(Modifier.width(3.dp).height(26.dp).clip(CircleShape).background(accent))
                    Spacer(Modifier.width(5.dp))
                }
                Surface(
                    shape = inShape,
                    color = inBg,
                    border = if (style.borderEnabled || style.layoutMode == ChatLayoutMode.GLASS) BorderStroke(style.borderWidthDp.dp, borderColor.copy(alpha = 0.7f)) else null
                ) {
                    Column(modifier = Modifier.padding(horizontal = style.bubblePaddingH.dp, vertical = (style.bubblePaddingV * 0.7f).dp)) {
                        Text(
                            text = "مرحباً! جرّب هذا الرابط:",
                            color = inInk,
                            fontSize = (12f * style.fontScalePercent / 100f).sp,
                            fontWeight = if (style.fontWeightBold) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            text = "example.com",
                            color = linkColor,
                            fontSize = (11f * style.fontScalePercent / 100f).sp,
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }
            }
        }
        // Outgoing bubble
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
            Surface(
                shape = outShape,
                color = if (style.gradientBubbles || style.outgoingGradientEndArgb != null) Color.Transparent else outBg,
                border = if (style.borderEnabled || style.layoutMode == ChatLayoutMode.GLASS) BorderStroke(style.borderWidthDp.dp, borderColor) else null,
                modifier = if (style.gradientBubbles || style.outgoingGradientEndArgb != null) {
                    Modifier.background(Brush.linearGradient(listOf(outBg, outEnd)), outShape)
                } else Modifier
            ) {
                Text(
                    text = "رائع جداً، التصميم واضح ✓✓",
                    color = outInk,
                    fontSize = (12f * style.fontScalePercent / 100f).sp,
                    fontWeight = if (style.fontWeightBold) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = style.bubblePaddingH.dp, vertical = (style.bubblePaddingV * 0.7f).dp)
                )
            }
        }
        // Mini composer
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = when (style.composerStyle) {
                    ComposerVisualStyle.COMPACT_BAR -> RoundedCornerShape(10.dp)
                    else -> CircleShape
                },
                color = when (style.composerStyle) {
                    ComposerVisualStyle.TRANSPARENT -> Color.Transparent
                    ComposerVisualStyle.GLASS -> composerBg.copy(alpha = 0.72f)
                    else -> composerBg
                },
                border = if (style.composerStyle == ComposerVisualStyle.GLASS || style.composerStyle == ComposerVisualStyle.TRANSPARENT) {
                    BorderStroke(0.75.dp, borderColor.copy(alpha = 0.5f))
                } else null,
                modifier = Modifier.weight(1f).height(30.dp)
            ) {
                Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text("اكتب رسالة...", fontSize = 11.sp, color = cs.onSurfaceVariant)
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(30.dp).clip(CircleShape).background(sendBg)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    tint = Color(ChatStylePalette.contrastTextArgb(sendBg.toArgb().toLong() and 0xFFFFFFFFL)),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
