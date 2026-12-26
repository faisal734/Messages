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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.anindra.messages.data.ConversationListLayout
import com.anindra.messages.data.ListStyle
import com.anindra.messages.data.ListStylePresets
import com.anindra.messages.data.ListTimePosition
import com.anindra.messages.data.SavedStyleTemplate
import com.anindra.messages.data.UnreadHighlightStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ListStyleDialog(
    initialStyle: ListStyle,
    separateThemes: Boolean,
    savedTemplates: List<SavedStyleTemplate>,
    isDark: Boolean,
    onSaveTemplate: (String, ListStyle) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onApply: (ListStyle, Boolean) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var draft by remember(initialStyle) { mutableStateOf(initialStyle) }
    var separate by remember(separateThemes) { mutableStateOf(separateThemes) }
    var activeTab by remember { mutableIntStateOf(0) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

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
                    .testTag("list_style_dialog")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تخصيص عرض المحادثات",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (separate) {
                                    if (isDark) "تخصيص مستقل للوضع الداكن" else "تخصيص مستقل للوضع الفاتح"
                                } else "قوالب جاهزة، ألوان حرة، وأنماط تخطيط كاملة",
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

                    // Live preview
                    ListStyleLivePreview(
                        style = draft,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    // Tab bar
                    val tabs = listOf("القوالب والتخطيط", "الألوان", "البطاقات والخطوط", "الصفوف والعناصر")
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
                                Text("قوالب جاهزة بضغطة واحدة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ListStylePresets.all.forEach { preset ->
                                        val isCurrent = draft == preset.style
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isCurrent) cs.primaryContainer else cs.surfaceContainerHigh,
                                            border = BorderStroke(
                                                width = if (isCurrent) 1.5.dp else 0.75.dp,
                                                color = if (isCurrent) cs.primary else cs.outlineVariant.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { draft = preset.style }
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                                Text(preset.nameAr, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                Text(preset.descriptionAr, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }

                                if (savedTemplates.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("قوالبك المحفوظة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        savedTemplates.forEach { tpl ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = cs.surfaceContainerHigh,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .clickable { draft = ListStyle.fromJson(tpl.payload) }
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                                                ) {
                                                    Text(tpl.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                                    IconButton(onClick = { onDeleteTemplate(tpl.id) }) {
                                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(4.dp))
                                Text("نمط تخطيط القائمة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ConversationListLayout.entries.forEach { mode ->
                                        FilterChip(
                                            selected = draft.layout == mode,
                                            onClick = {
                                                draft = draft.copy(
                                                    layout = mode,
                                                    cardSpacingDp = when (mode) {
                                                        ConversationListLayout.CARDS -> maxOf(draft.cardSpacingDp, 6)
                                                        ConversationListLayout.GLASS -> maxOf(draft.cardSpacingDp, 8)
                                                        ConversationListLayout.COMPACT -> 0
                                                        ConversationListLayout.CLASSIC -> 0
                                                    },
                                                    cardAlphaPercent = if (mode == ConversationListLayout.GLASS) 78 else 100
                                                )
                                            },
                                            label = { Text(mode.labelAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }

                                ToggleSettingRow(
                                    title = "فصل مظهر الوضع الفاتح عن الداكن",
                                    subtitle = "يسمح بحفظ تصميم مختلف لكل وضع تلقائياً",
                                    checked = separate,
                                    onCheckedChange = { separate = it }
                                )

                                // Save / Export / Import
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { showSaveDialog = true },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("حفظ كقالب")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("list_style_json", draft.toJson()))
                                            Toast.makeText(context, "تم نسخ القالب (JSON)", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("تصدير")
                                    }
                                    OutlinedButton(
                                        onClick = { showImportDialog = true },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("استيراد")
                                    }
                                }
                            }
                            1 -> {
                                ColorOverrideRow("خلفية الشاشة", draft.pageBgArgb, cs.background) { draft = draft.copy(pageBgArgb = it) }
                                ColorOverrideRow("نهاية تدرج الخلفية", draft.pageBgEndArgb, cs.surfaceContainerLow) { draft = draft.copy(pageBgEndArgb = it) }
                                ColorOverrideRow("لون بطاقة المحادثة", draft.rowBgArgb, cs.surfaceContainerLowest) { draft = draft.copy(rowBgArgb = it) }
                                ColorOverrideRow("لون غير المقروءة", draft.unreadRowBgArgb, cs.secondaryContainer.copy(alpha = 0.5f)) { draft = draft.copy(unreadRowBgArgb = it) }
                                ColorOverrideRow("لون المثبتة", draft.pinnedRowBgArgb, cs.surfaceContainerLow) { draft = draft.copy(pinnedRowBgArgb = it) }
                                ColorOverrideRow("لون الإطار والحدود", draft.borderArgb, cs.outlineVariant) { draft = draft.copy(borderArgb = it) }
                                ColorOverrideRow("لون الفواصل", draft.dividerArgb, cs.outlineVariant) { draft = draft.copy(dividerArgb = it) }
                                ColorOverrideRow("لون اسم المرسل", draft.titleArgb, cs.onSurface) { draft = draft.copy(titleArgb = it) }
                                ColorOverrideRow("لون معاينة الرسالة", draft.snippetArgb, cs.onSurfaceVariant) { draft = draft.copy(snippetArgb = it) }
                                ColorOverrideRow("لون الوقت", draft.timeArgb, cs.onSurfaceVariant) { draft = draft.copy(timeArgb = it) }
                                ColorOverrideRow("خلفية شارة غير المقروء", draft.unreadBadgeBgArgb, cs.primary) { draft = draft.copy(unreadBadgeBgArgb = it) }
                                ColorOverrideRow("رقم شارة غير المقروء", draft.unreadBadgeTextArgb, cs.onPrimary) { draft = draft.copy(unreadBadgeTextArgb = it) }
                                ColorOverrideRow("لون الشريط العلوي", draft.headerBgArgb, cs.background) { draft = draft.copy(headerBgArgb = it) }
                                ColorOverrideRow("لون شريط البحث", draft.searchBgArgb, cs.surfaceContainerHigh) { draft = draft.copy(searchBgArgb = it) }
                                ColorOverrideRow("لون زر محادثة جديدة", draft.fabBgArgb, cs.primaryContainer) { draft = draft.copy(fabBgArgb = it) }
                                ColorOverrideRow("لون أيقونة الزر", draft.fabIconArgb, cs.onPrimaryContainer) { draft = draft.copy(fabIconArgb = it) }
                            }
                            2 -> {
                                SliderSettingRow("انحناء الزوايا", "${draft.cardCornerDp} dp", draft.cardCornerDp.toFloat(), 0f..28f) {
                                    draft = draft.copy(cardCornerDp = it.roundToInt())
                                }
                                SliderSettingRow("التباعد بين البطاقات", "${draft.cardSpacingDp} dp", draft.cardSpacingDp.toFloat(), 0f..16f) {
                                    draft = draft.copy(cardSpacingDp = it.roundToInt())
                                }
                                SliderSettingRow("الحشو العمودي", "${draft.cardPaddingV} dp", draft.cardPaddingV.toFloat(), 6f..22f) {
                                    draft = draft.copy(cardPaddingV = it.roundToInt())
                                }
                                SliderSettingRow("الظل / الارتفاع", "${draft.cardElevationDp} dp", draft.cardElevationDp.toFloat(), 0f..8f) {
                                    draft = draft.copy(cardElevationDp = it.roundToInt())
                                }
                                SliderSettingRow("شفافية البطاقة", "${draft.cardAlphaPercent}%", draft.cardAlphaPercent.toFloat(), 35f..100f) {
                                    draft = draft.copy(cardAlphaPercent = it.roundToInt())
                                }
                                ToggleSettingRow("تفعيل إطار البطاقة", null, draft.borderEnabled) {
                                    draft = draft.copy(borderEnabled = it)
                                }
                                if (draft.borderEnabled) {
                                    SliderSettingRow("سماكة الإطار", "${"%.1f".format(draft.borderWidthDp)} dp", draft.borderWidthDp, 0.5f..3f) {
                                        draft = draft.copy(borderWidthDp = it)
                                    }
                                }
                                SliderSettingRow("حجم اسم المرسل", "${draft.nameScalePercent}%", draft.nameScalePercent.toFloat(), 85f..130f) {
                                    draft = draft.copy(nameScalePercent = it.roundToInt())
                                }
                                SliderSettingRow("حجم المعاينة", "${draft.snippetScalePercent}%", draft.snippetScalePercent.toFloat(), 85f..125f) {
                                    draft = draft.copy(snippetScalePercent = it.roundToInt())
                                }
                                ToggleSettingRow("خط عريض دائماً للأسماء", null, draft.boldNames) {
                                    draft = draft.copy(boldNames = it)
                                }
                            }
                            3 -> {
                                Text("أسلوب تمييز غير المقروء", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    UnreadHighlightStyle.entries.forEach { hl ->
                                        FilterChip(
                                            selected = draft.unreadHighlight == hl,
                                            onClick = { draft = draft.copy(unreadHighlight = hl) },
                                            label = { Text(hl.labelAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Text("موضع الوقت", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ListTimePosition.entries.forEach { pos ->
                                        FilterChip(
                                            selected = draft.timePosition == pos,
                                            onClick = { draft = draft.copy(timePosition = pos) },
                                            label = { Text(pos.labelAr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                SliderSettingRow("عدد أسطر المعاينة", "${draft.previewLines} أسطر", draft.previewLines.toFloat(), 1f..3f) {
                                    draft = draft.copy(previewLines = it.roundToInt())
                                }
                                ToggleSettingRow("إظهار الصور الرمزية", null, draft.showAvatars) {
                                    draft = draft.copy(showAvatars = it)
                                }
                                ToggleSettingRow("إظهار الفواصل بين الصفوف", null, draft.showDividers) {
                                    draft = draft.copy(showDividers = it)
                                }
                                ToggleSettingRow("إظهار عداد رسائل المحادثة", null, draft.showMessageCount) {
                                    draft = draft.copy(showMessageCount = it)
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
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("إلغاء") }
                        Button(
                            onClick = { onApply(draft, separate) },
                            shape = CircleShape,
                            modifier = Modifier.weight(1.4f).heightIn(min = 48.dp).testTag("list_style_apply_button")
                        ) { Text("تطبيق التصميم") }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("حفظ كقالب خاص") },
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
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onSaveTemplate(name.trim(), draft)
                        showSaveDialog = false
                    }
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("إلغاء") } }
        )
    }

    if (showImportDialog) {
        var pasted by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("استيراد قالب (JSON)") },
            text = {
                OutlinedTextField(
                    value = pasted,
                    onValueChange = { pasted = it },
                    label = { Text("الصق نص القالب هنا") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = pasted.isNotBlank(),
                    onClick = {
                        draft = ListStyle.fromJson(pasted)
                        showImportDialog = false
                    }
                ) { Text("استيراد") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun ListStyleLivePreview(style: ListStyle, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val bgStart = style.pageBgArgb?.let { Color(it) } ?: cs.background
    val bgEnd = style.pageBgEndArgb?.let { Color(it) } ?: bgStart
    val alpha = style.cardAlphaPercent / 100f
    val rowBg = (style.rowBgArgb?.let { Color(it) } ?: cs.surfaceContainerLowest).copy(alpha = alpha)
    val unreadBg = (style.unreadRowBgArgb?.let { Color(it) } ?: cs.secondaryContainer.copy(alpha = 0.45f)).copy(alpha = alpha)
    val pinnedBg = (style.pinnedRowBgArgb?.let { Color(it) } ?: cs.surfaceContainerLow).copy(alpha = alpha)
    val titleColor = style.titleArgb?.let { Color(it) } ?: cs.onSurface
    val snippetColor = style.snippetArgb?.let { Color(it) } ?: cs.onSurfaceVariant
    val timeColor = style.timeArgb?.let { Color(it) } ?: cs.onSurfaceVariant
    val badgeBg = style.unreadBadgeBgArgb?.let { Color(it) } ?: cs.primary
    val badgeInk = style.unreadBadgeTextArgb?.let { Color(it) } ?: cs.onPrimary
    val borderColor = style.borderArgb?.let { Color(it) } ?: cs.outlineVariant.copy(alpha = 0.55f)
    val searchBg = style.searchBgArgb?.let { Color(it) } ?: cs.surfaceContainerHigh
    val fabBg = style.fabBgArgb?.let { Color(it) } ?: cs.primaryContainer
    val fabInk = style.fabIconArgb?.let { Color(it) } ?: cs.onPrimaryContainer

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
            .border(1.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(style.cardSpacingDp.coerceIn(0, 8).dp)) {
            Surface(shape = CircleShape, color = searchBg, modifier = Modifier.fillMaxWidth().height(32.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp)) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = snippetColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("بحث في الرسائل...", style = MaterialTheme.typography.labelMedium, color = snippetColor)
                }
            }
            PreviewInboxRow("أحمد العلي", "السلام عليكم، هل وصلك الملف؟", "٩:١٥ م", 2, pinned = false, style = style, bg = unreadBg, border = borderColor, titleColor = titleColor, snippetColor = snippetColor, timeColor = timeColor, badgeBg = badgeBg, badgeInk = badgeInk)
            if (style.showDividers && style.layout != ConversationListLayout.CARDS && style.layout != ConversationListLayout.GLASS) {
                HorizontalDivider(color = style.dividerArgb?.let { Color(it) } ?: cs.outlineVariant.copy(alpha = 0.4f))
            }
            PreviewInboxRow("فريق العمل", "تم اعتماد التحديث الجديد بنجاح.", "أمس", 0, pinned = true, style = style, bg = pinnedBg, border = borderColor, titleColor = titleColor, snippetColor = snippetColor, timeColor = timeColor, badgeBg = badgeBg, badgeInk = badgeInk)
            if (style.showDividers && style.layout != ConversationListLayout.CARDS && style.layout != ConversationListLayout.GLASS) {
                HorizontalDivider(color = style.dividerArgb?.let { Color(it) } ?: cs.outlineVariant.copy(alpha = 0.4f))
            }
            PreviewInboxRow("البنك الأهلي", "كود التحقق الخاص بك هو 482910", "الثلاثاء", 0, pinned = false, style = style, bg = rowBg, border = borderColor, titleColor = titleColor, snippetColor = snippetColor, timeColor = timeColor, badgeBg = badgeBg, badgeInk = badgeInk)
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = fabBg,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = fabInk, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun PreviewInboxRow(
    name: String,
    snippet: String,
    time: String,
    unread: Int,
    pinned: Boolean,
    style: ListStyle,
    bg: Color,
    border: Color,
    titleColor: Color,
    snippetColor: Color,
    timeColor: Color,
    badgeBg: Color,
    badgeInk: Color
) {
    val shape = RoundedCornerShape(
        if (style.layout == ConversationListLayout.CLASSIC && !style.borderEnabled) 4.dp
        else style.cardCornerDp.coerceIn(0, 22).dp
    )
    val useBorder = style.borderEnabled || style.layout == ConversationListLayout.GLASS
    val effectiveBg = if (unread > 0 && style.unreadHighlight == UnreadHighlightStyle.COLOR) bg else bg
    Surface(
        shape = shape,
        color = effectiveBg,
        shadowElevation = if (style.layout == ConversationListLayout.CARDS) style.cardElevationDp.coerceAtMost(4).dp else 0.dp,
        border = if (useBorder) BorderStroke(style.borderWidthDp.dp, border) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = (style.cardPaddingV * 0.6f).coerceIn(5f, 12f).dp)
        ) {
            if (unread > 0 && style.unreadHighlight == UnreadHighlightStyle.ACCENT_BAR) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(28.dp)
                        .clip(CircleShape)
                        .background(badgeBg)
                )
                Spacer(Modifier.width(6.dp))
            }
            if (style.showAvatars) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(badgeBg.copy(alpha = 0.18f))
                ) {
                    Text(name.first().toString(), color = badgeBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        color = titleColor,
                        fontSize = (13f * style.nameScalePercent / 100f).sp,
                        fontWeight = if (style.boldNames || (unread > 0 && style.unreadHighlight == UnreadHighlightStyle.BOLD)) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (pinned) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = timeColor, modifier = Modifier.size(12.dp))
                    }
                    if (style.timePosition == ListTimePosition.INLINE) {
                        Spacer(Modifier.width(6.dp))
                        Text(time, color = timeColor, fontSize = 10.sp)
                    }
                }
                Text(
                    text = snippet,
                    color = snippetColor,
                    fontSize = (11f * style.snippetScalePercent / 100f).sp,
                    maxLines = style.previewLines,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (style.timePosition != ListTimePosition.INLINE) {
                    Text(time, color = if (unread > 0) badgeBg else timeColor, fontSize = 10.sp, fontWeight = if (unread > 0) FontWeight.Bold else FontWeight.Normal)
                }
                if (unread > 0) {
                    if (style.unreadHighlight == UnreadHighlightStyle.DOT) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(badgeBg))
                    } else {
                        Surface(shape = CircleShape, color = badgeBg) {
                            Text(
                                text = unread.toString(),
                                color = badgeInk,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SliderSettingRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
internal fun ToggleSettingRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
