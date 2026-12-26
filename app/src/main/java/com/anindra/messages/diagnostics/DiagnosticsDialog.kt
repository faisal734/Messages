package com.anindra.messages.diagnostics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun DiagnosticsDialog(
    report: String,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    val parsed = remember(report) { parseDiagnosticsReport(report) }
    var showRaw by remember { mutableStateOf(false) }
    val expanded = remember(report) {
        mutableStateMapOf<String, Boolean>().apply {
            parsed.sections.forEach { put(it.rawTitle, it.defaultExpanded) }
        }
    }
    val cs = MaterialTheme.colorScheme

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
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 600.dp)
                    .fillMaxHeight(0.88f)
                    .testTag("diagnostics_dialog")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 12.dp)
                    ) {
                        val headerContainer = if (parsed.summary.hasWarning) cs.errorContainer else cs.primaryContainer
                        val headerContent = if (parsed.summary.hasWarning) cs.onErrorContainer else cs.onPrimaryContainer
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(headerContainer)
                        ) {
                            Icon(
                                imageVector = if (parsed.summary.hasWarning) Icons.Rounded.WarningAmber else Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = headerContent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تشخيص النظام والتطبيق",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = buildString {
                                if (parsed.summary.appVersion.isNotBlank()) {
                                    append("الإصدار ").append(parsed.summary.appVersion)
                                }
                                if (parsed.summary.reportTime.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(parsed.summary.reportTime)
                                }
                            }.ifBlank { "ملخص حالة التطبيق والجهاز" }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("diagnostics_header_close")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                        }
                    }

                    // Mode switcher pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SegmentTab(
                                label = "ملخص منظم",
                                selected = !showRaw,
                                modifier = Modifier.weight(1f).testTag("diagnostics_tab_summary"),
                                onClick = { showRaw = false }
                            )
                            SegmentTab(
                                label = "التقرير النصي",
                                selected = showRaw,
                                modifier = Modifier.weight(1f).testTag("diagnostics_tab_raw"),
                                onClick = { showRaw = true }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Body
                    if (showRaw) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = cs.surfaceContainerLowest,
                            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                SelectionContainer {
                                    Text(
                                        text = report,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            textDirection = TextDirection.Ltr
                                        ),
                                        color = cs.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState())
                                            .padding(14.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item(key = "summary_card") {
                                DiagnosticsSummaryCard(summary = parsed.summary)
                            }
                            items(parsed.sections, key = { it.rawTitle }) { section ->
                                val isOpen = expanded[section.rawTitle] ?: section.defaultExpanded
                                DiagnosticsSectionCard(
                                    section = section,
                                    expanded = isOpen,
                                    onToggle = { expanded[section.rawTitle] = !isOpen }
                                )
                            }
                            item(key = "bottom_pad") {
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }

                    HorizontalDivider(
                        color = cs.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    // Action bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onCopy,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("diagnostics_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("نسخ التقرير")
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("diagnostics_close_button")
                        ) {
                            Text("إغلاق")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentTab(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) cs.primary else cs.surfaceContainerHigh,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DiagnosticsSummaryCard(summary: DiagSummary) {
    val cs = MaterialTheme.colorScheme
    val statusBg = if (summary.hasWarning) cs.errorContainer.copy(alpha = 0.65f) else cs.primaryContainer.copy(alpha = 0.65f)
    val statusFg = if (summary.hasWarning) cs.onErrorContainer else cs.onPrimaryContainer

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = statusBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (summary.hasWarning) {
                    "تم رصد ملاحظات تحتاج مراجعة"
                } else {
                    "التطبيق يعمل بحالة ممتازة"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = statusFg
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryMetricTile(
                    icon = Icons.Rounded.Sms,
                    label = "الافتراضي",
                    value = when (summary.defaultSms) {
                        true -> "مفعّل"
                        false -> "لا"
                        null -> "—"
                    },
                    tone = when (summary.defaultSms) {
                        true -> DiagTone.POSITIVE
                        false -> DiagTone.NEGATIVE
                        null -> DiagTone.NEUTRAL
                    },
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    icon = Icons.Rounded.Notifications,
                    label = "الإشعارات",
                    value = when (summary.notificationsEnabled) {
                        true -> "مفعّلة"
                        false -> "معطّلة"
                        null -> "—"
                    },
                    tone = when (summary.notificationsEnabled) {
                        true -> DiagTone.POSITIVE
                        false -> DiagTone.NEGATIVE
                        null -> DiagTone.NEUTRAL
                    },
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    icon = Icons.Rounded.SimCard,
                    label = "الشرائح",
                    value = summary.simCountLabel,
                    tone = DiagTone.NEUTRAL,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    icon = Icons.Rounded.Storage,
                    label = "الرسائل",
                    value = summary.messagesCount,
                    tone = DiagTone.NEUTRAL,
                    modifier = Modifier.weight(1f)
                )
            }
            if (summary.deniedPermissions > 0 || summary.crashCount > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (summary.deniedPermissions > 0) {
                        ToneChip(
                            text = "صلاحيات مرفوضة: ${summary.deniedPermissions}",
                            tone = DiagTone.NEGATIVE
                        )
                    }
                    if (summary.crashCount > 0) {
                        ToneChip(
                            text = "أعطال معلقة: ${summary.crashCount}",
                            tone = DiagTone.WARNING
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    tone: DiagTone,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val valueColor = when (tone) {
        DiagTone.POSITIVE -> cs.primary
        DiagTone.WARNING -> cs.tertiary
        DiagTone.NEGATIVE -> cs.error
        DiagTone.NEUTRAL -> cs.onSurface
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cs.surfaceContainerLowest,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = valueColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DiagnosticsSectionCard(
    section: DiagSection,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cs.surfaceContainer,
        border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(cs.secondaryContainer)
                ) {
                    Icon(
                        imageVector = sectionIcon(section.rawTitle),
                        contentDescription = null,
                        tint = cs.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = section.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface
                    )
                    Text(
                        text = "${section.entries.size} عنصر",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "طي القسم" else "عرض القسم",
                    tint = cs.onSurfaceVariant
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                SelectionContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                    ) {
                        HorizontalDivider(
                            color = cs.outlineVariant.copy(alpha = 0.35f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        section.entries.forEachIndexed { index, entry ->
                            if (index > 0) {
                                Spacer(Modifier.height(6.dp))
                            }
                            if (entry.value.isEmpty()) {
                                Text(
                                    text = entry.labelAr,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (entry.labelAr.startsWith("•")) FontWeight.Normal else FontWeight.SemiBold,
                                        textDirection = if (entry.isTechnical) TextDirection.Ltr else TextDirection.Content
                                    ),
                                    color = when (entry.tone) {
                                        DiagTone.NEGATIVE -> cs.error
                                        DiagTone.WARNING -> cs.tertiary
                                        else -> cs.onSurfaceVariant
                                    }
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = entry.labelAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        modifier = Modifier.weight(0.95f)
                                    )
                                    if (entry.tone != DiagTone.NEUTRAL && entry.value.length <= 24) {
                                        ToneChip(text = entry.value, tone = entry.tone)
                                    } else {
                                        Text(
                                            text = entry.value,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontFamily = if (entry.isTechnical) FontFamily.Monospace else FontFamily.Default,
                                                textDirection = if (entry.isTechnical) TextDirection.Ltr else TextDirection.Content
                                            ),
                                            color = cs.onSurface,
                                            modifier = Modifier.weight(1.05f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToneChip(text: String, tone: DiagTone) {
    val cs = MaterialTheme.colorScheme
    val (bg, fg) = when (tone) {
        DiagTone.POSITIVE -> cs.primaryContainer to cs.onPrimaryContainer
        DiagTone.WARNING -> cs.tertiaryContainer to cs.onTertiaryContainer
        DiagTone.NEGATIVE -> cs.errorContainer to cs.onErrorContainer
        DiagTone.NEUTRAL -> cs.surfaceContainerHighest to cs.onSurfaceVariant
    }
    Surface(
        shape = CircleShape,
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private fun sectionIcon(rawTitle: String): ImageVector = when (rawTitle) {
    "App" -> Icons.Rounded.Apps
    "Device" -> Icons.Rounded.PhoneAndroid
    "System" -> Icons.Rounded.Memory
    "Data" -> Icons.Rounded.Storage
    "Transfers" -> Icons.Rounded.SyncAlt
    "Backup" -> Icons.Rounded.Backup
    "SIM" -> Icons.Rounded.SimCard
    "MMS" -> Icons.Rounded.PermMedia
    "MMS downloads" -> Icons.Rounded.Download
    "MMS activity" -> Icons.Rounded.History
    "Display" -> Icons.Rounded.Smartphone
    else -> Icons.Rounded.VerifiedUser
}
