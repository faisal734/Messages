package com.anindra.messages.ui

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.AppIconStyle
import com.anindra.messages.data.BubbleShapeStyle
import com.anindra.messages.data.ChatColorPreset
import com.anindra.messages.data.ChatStyle
import com.anindra.messages.data.ChatStylePalette
import com.anindra.messages.data.NotificationIconStyle
import com.anindra.messages.data.SavedStyleTemplate
import com.anindra.messages.data.WallpaperPattern
import com.anindra.messages.data.WallpaperStore
import com.anindra.messages.sms.defaultColor
import com.anindra.messages.sms.smallIconRes
import com.anindra.messages.ui.theme.incomingBubble
import com.anindra.messages.ui.theme.outgoingBubble

private data class ChatStyleCombo(
    val key: String,
    val outgoingKey: String,
    val incomingKey: String,
    val accentKey: String
)

private val HARMONIOUS_COMBOS = listOf(
    ChatStyleCombo("default", ChatStyle.DEFAULT_KEY, ChatStyle.DEFAULT_KEY, ChatStyle.DEFAULT_KEY),
    ChatStyleCombo("ocean", "ocean", "cool_blue", "blue"),
    ChatStyleCombo("emerald", "emerald", "sage", "emerald"),
    ChatStyleCombo("teal", "teal", "soft_mint", "teal"),
    ChatStyleCombo("violet", "purple", "lilac", "purple"),
    ChatStyleCombo("berry", "berry", "blush", "berry"),
    ChatStyleCombo("sunset", "coral", "sand", "coral"),
    ChatStyleCombo("midnight", "slate", "charcoal", "indigo")
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun ChatStyleDialog(
    initialStyle: ChatStyle,
    onApply: (ChatStyle) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
    wallpaperScopeKey: String = "chat_default",
    isPerChat: Boolean = true,
    hasCopiedStyle: Boolean = false,
    savedTemplates: List<SavedStyleTemplate> = emptyList(),
    onCopyStyle: (ChatStyle) -> Unit = {},
    onPasteStyle: () -> ChatStyle? = { null },
    onSaveTemplate: (String, ChatStyle) -> Unit = { _, _ -> },
    onDeleteTemplate: (String) -> Unit = {},
    showStudioButton: Boolean = true
) {
    var draft by remember(initialStyle) { mutableStateOf(initialStyle) }
    var activeTab by remember { mutableIntStateOf(0) }
    var showStudioDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val wpPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val path = WallpaperStore.saveImage(context, uri, wallpaperScopeKey)
            if (path != null) {
                draft = draft.copy(wallpaper = draft.wallpaper.copy(imagePath = path))
            }
        }
    }

    val previewIncomingBase = draft.incomingArgb?.let { Color(it) } ?: cs.incomingBubble
    val previewOutgoingBase = draft.outgoingArgb?.let { Color(it) } ?: cs.outgoingBubble
    val previewAccent = draft.accentArgb?.let { Color(it) } ?: cs.primary
    val previewOnAccent = draft.accentArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.onPrimary
    val customBorderColor = draft.borderArgb?.let { Color(it) } ?: previewAccent
    val customTextColor = draft.textArgb?.let { Color(it) }

    val isOutlined = draft.shape.isOutlined
    val hasBorder = draft.borderEnabled || isOutlined
    val previewIncomingBg = if (isOutlined) previewIncomingBase.copy(alpha = 0.16f) else previewIncomingBase
    val previewIncomingInk = when {
        customTextColor != null -> customTextColor
        isOutlined -> cs.onSurface
        else -> draft.incomingArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.onSurface
    }
    val previewIncomingBorder = if (hasBorder) {
        BorderStroke(
            width = 1.75.dp,
            color = if (draft.borderArgb != null) customBorderColor else previewAccent.copy(alpha = 0.7f)
        )
    } else null

    val outgoingPartner = previewOutgoingBase.gradientPartner()
    val useOutGradient = draft.gradientBubbles && !isOutlined
    val previewOutgoingBg = if (isOutlined) previewOutgoingBase.copy(alpha = 0.2f) else previewOutgoingBase
    val previewOutgoingInk = when {
        customTextColor != null -> customTextColor
        isOutlined -> cs.onSurface
        useOutGradient -> contrastInkForColors(previewOutgoingBase, outgoingPartner)
        else -> draft.outgoingArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.onPrimaryContainer
    }
    val previewOutgoingBorder = if (hasBorder) BorderStroke(1.75.dp, customBorderColor) else null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = cs.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.chat_style_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface
                )
                TextButton(
                    onClick = {
                        WallpaperStore.clearImage(context, wallpaperScopeKey)
                        draft = ChatStyle.DEFAULT
                        onReset()
                    },
                    modifier = Modifier.testTag("chat_style_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        stringResource(
                            if (isPerChat) R.string.chat_style_use_default else R.string.chat_style_reset
                        )
                    )
                }
            }

            // Sticky live preview strip
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainerLowest,
                border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (draft.wallpaper.hasVisual) {
                        WallpaperLayer(
                            config = draft.wallpaper,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                color = previewIncomingBg,
                                border = previewIncomingBorder,
                                shape = draft.shape.composeShape(BubblePosition.SINGLE, isMe = false)
                            ) {
                                Text(
                                    text = stringResource(R.string.chat_style_preview_incoming),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = previewIncomingInk,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            val outShape = draft.shape.composeShape(BubblePosition.SINGLE, isMe = true)
                            Surface(
                                color = if (useOutGradient) Color.Transparent else previewOutgoingBg,
                                border = previewOutgoingBorder,
                                shape = outShape,
                                modifier = if (useOutGradient) {
                                    Modifier.background(
                                        Brush.linearGradient(listOf(previewOutgoingBase, outgoingPartner)),
                                        shape = outShape
                                    )
                                } else {
                                    Modifier
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.chat_style_preview_outgoing),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = previewOutgoingInk,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(previewAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    tint = previewOnAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (showStudioButton) {
                Surface(
                    onClick = { showStudioDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = cs.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(min = 48.dp)
                        .testTag("chat_style_open_studio_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "الاستوديو المتقدم (ألوان حرة وقوالب وتخطيط)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (draft.hasExtendedOverrides) {
                            Surface(
                                shape = CircleShape,
                                color = cs.primary
                            ) {
                                Text(
                                    text = "مخصص",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // 4-tab selector pill bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceContainerHighest)
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    Triple(0, Icons.Rounded.Palette, R.string.chat_style_tab_colors),
                    Triple(1, Icons.Rounded.Style, R.string.chat_style_tab_bubbles),
                    Triple(2, Icons.Rounded.Wallpaper, R.string.chat_style_tab_wallpaper),
                    Triple(3, Icons.Rounded.Notifications, R.string.chat_style_tab_icon)
                )
                tabs.forEach { (idx, icon, labelRes) ->
                    val isSel = activeTab == idx
                    Surface(
                        onClick = { activeTab = idx },
                        shape = CircleShape,
                        color = if (isSel) cs.surface else Color.Transparent,
                        tonalElevation = if (isSel) 2.dp else 0.dp,
                        modifier = Modifier
                            .widthIn(min = 80.dp)
                            .heightIn(min = 48.dp)
                            .testTag("chat_style_tab_$idx")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSel) cs.primary else cs.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSel) cs.primary else cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Scrollable tab content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp, max = 330.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        // One-tap harmonious presets
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionLabel(stringResource(R.string.chat_style_presets))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HARMONIOUS_COMBOS.forEach { combo ->
                                    val isMatch = draft.outgoingKey == combo.outgoingKey &&
                                        draft.incomingKey == combo.incomingKey &&
                                        draft.accentKey == combo.accentKey
                                    val outColor = ChatStylePalette.outgoingColor(combo.outgoingKey)?.let { Color(it) } ?: cs.outgoingBubble
                                    val inColor = ChatStylePalette.incomingColor(combo.incomingKey)?.let { Color(it) } ?: cs.incomingBubble
                                    val accColor = ChatStylePalette.accentColor(combo.accentKey)?.let { Color(it) } ?: cs.primary
                                    Surface(
                                        onClick = {
                                            draft = draft.copy(
                                                outgoingKey = combo.outgoingKey,
                                                incomingKey = combo.incomingKey,
                                                accentKey = combo.accentKey
                                            )
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isMatch) cs.primaryContainer.copy(alpha = 0.55f) else cs.surface,
                                        border = BorderStroke(
                                            width = if (isMatch) 2.dp else 1.dp,
                                            color = if (isMatch) cs.primary else cs.outlineVariant.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("chat_style_preset_${combo.key}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy((-6).dp)
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(inColor)
                                                    .border(1.dp, cs.outlineVariant.copy(alpha = 0.6f), CircleShape)
                                            )
                                            Box(
                                                Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(outColor)
                                                    .border(1.dp, cs.surface, CircleShape)
                                            )
                                            Box(
                                                Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(accColor)
                                                    .border(1.dp, cs.surface, CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        ChatStyleColorRow(
                            title = stringResource(R.string.chat_style_outgoing_color),
                            presets = ChatStylePalette.outgoingPresets,
                            selectedKey = draft.outgoingKey,
                            defaultPreviewColor = cs.outgoingBubble,
                            accentRingColor = previewAccent,
                            tagPrefix = "outgoing",
                            onSelect = { draft = draft.copy(outgoingKey = it) }
                        )

                        ChatStyleColorRow(
                            title = stringResource(R.string.chat_style_incoming_color),
                            presets = ChatStylePalette.incomingPresets,
                            selectedKey = draft.incomingKey,
                            defaultPreviewColor = cs.incomingBubble,
                            accentRingColor = previewAccent,
                            tagPrefix = "incoming",
                            onSelect = { draft = draft.copy(incomingKey = it) }
                        )

                        ChatStyleColorRow(
                            title = stringResource(R.string.chat_style_accent_color),
                            presets = ChatStylePalette.accentPresets,
                            selectedKey = draft.accentKey,
                            defaultPreviewColor = cs.primary,
                            accentRingColor = previewAccent,
                            tagPrefix = "accent",
                            onSelect = { draft = draft.copy(accentKey = it) }
                        )

                        ChatStyleColorRow(
                            title = stringResource(R.string.chat_style_text_color),
                            presets = ChatStylePalette.textPresets,
                            selectedKey = draft.textKey,
                            defaultPreviewColor = cs.onSurface,
                            accentRingColor = previewAccent,
                            tagPrefix = "text",
                            onSelect = { draft = draft.copy(textKey = it) }
                        )
                    }

                    1 -> {
                        SectionLabel(stringResource(R.string.chat_style_shape))
                        val shapePairs = remember { BubbleShapeStyle.entries.chunked(2) }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            shapePairs.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { shape ->
                                        val isSelected = draft.shape == shape
                                        val label = bubbleShapeLabel(shape)
                                        val miniShape = shape.composeShape(BubblePosition.SINGLE, isMe = true)
                                        Surface(
                                            onClick = { draft = draft.copy(shape = shape) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isSelected) cs.primaryContainer.copy(alpha = 0.5f) else cs.surface,
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) previewAccent else cs.outlineVariant.copy(alpha = 0.4f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 56.dp)
                                                .testTag("chat_style_shape_${shape.key}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) cs.onSurface else cs.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Surface(
                                                    shape = miniShape,
                                                    color = if (shape.isOutlined) Color.Transparent else previewAccent.copy(alpha = 0.85f),
                                                    border = if (shape.isOutlined) BorderStroke(1.5.dp, previewAccent) else null,
                                                    modifier = Modifier.size(width = 36.dp, height = 22.dp)
                                                ) {}
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cs.surface,
                            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { draft = draft.copy(gradientBubbles = !draft.gradientBubbles) }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.appearance_gradient_bubbles),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurface
                                )
                                Switch(
                                    checked = draft.gradientBubbles,
                                    onCheckedChange = { draft = draft.copy(gradientBubbles = it) }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cs.surface,
                            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_style_border_toggle")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { draft = draft.copy(borderEnabled = !draft.borderEnabled) }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.chat_style_bubble_border),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurface
                                )
                                Switch(
                                    checked = draft.borderEnabled,
                                    onCheckedChange = { draft = draft.copy(borderEnabled = it) }
                                )
                            }
                        }

                        AnimatedVisibility(visible = draft.borderEnabled || draft.shape.isOutlined) {
                            ChatStyleColorRow(
                                title = stringResource(R.string.chat_style_border_color),
                                presets = ChatStylePalette.borderPresets,
                                selectedKey = draft.borderKey,
                                defaultPreviewColor = previewAccent,
                                accentRingColor = previewAccent,
                                tagPrefix = "border",
                                onSelect = { draft = draft.copy(borderKey = it) }
                            )
                        }
                    }

                    2 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    wpPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.appearance_wallpaper_pick))
                            }
                            if (draft.wallpaper.imagePath.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        WallpaperStore.clearImage(context, wallpaperScopeKey)
                                        draft = draft.copy(wallpaper = draft.wallpaper.copy(imagePath = ""))
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.appearance_wallpaper_clear))
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            WallpaperPattern.entries.forEach { pat ->
                                val isSel = draft.wallpaper.imagePath.isBlank() && draft.wallpaper.pattern == pat
                                WallpaperPatternPreviewCard(
                                    pattern = pat,
                                    label = wallpaperPatternLabel(pat),
                                    selected = isSel,
                                    opacityPercent = draft.wallpaper.patternOpacityPercent,
                                    testTag = "chat_style_pattern_${pat.key}",
                                    onClick = {
                                        if (draft.wallpaper.imagePath.isNotBlank()) {
                                            WallpaperStore.clearImage(context, wallpaperScopeKey)
                                        }
                                        draft = draft.copy(
                                            wallpaper = draft.wallpaper.copy(imagePath = "", pattern = pat)
                                        )
                                    }
                                )
                            }
                        }
                        if (draft.wallpaper.imagePath.isBlank() && draft.wallpaper.pattern != WallpaperPattern.NONE) {
                            Text(
                                text = stringResource(
                                    R.string.appearance_wallpaper_opacity,
                                    draft.wallpaper.patternOpacityPercent
                                ).inAppNumerals(),
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurfaceVariant
                            )
                            Slider(
                                value = draft.wallpaper.patternOpacityPercent.toFloat(),
                                onValueChange = {
                                    draft = draft.copy(
                                        wallpaper = draft.wallpaper.copy(patternOpacityPercent = it.toInt())
                                    )
                                },
                                valueRange = 20f..100f
                            )
                        }
                        if (draft.wallpaper.imagePath.isNotBlank()) {
                            Text(
                                text = stringResource(
                                    R.string.appearance_wallpaper_dim,
                                    draft.wallpaper.dimPercent
                                ).inAppNumerals(),
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurfaceVariant
                            )
                            Slider(
                                value = draft.wallpaper.dimPercent.toFloat(),
                                onValueChange = {
                                    draft = draft.copy(
                                        wallpaper = draft.wallpaper.copy(dimPercent = it.toInt())
                                    )
                                },
                                valueRange = 0f..80f
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Text(
                                    text = stringResource(
                                        R.string.appearance_wallpaper_blur,
                                        draft.wallpaper.blurDp
                                    ).inAppNumerals(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurfaceVariant
                                )
                                Slider(
                                    value = draft.wallpaper.blurDp.toFloat(),
                                    onValueChange = {
                                        draft = draft.copy(
                                            wallpaper = draft.wallpaper.copy(blurDp = it.toInt())
                                        )
                                    },
                                    valueRange = 0f..24f
                                )
                            }
                        }
                    }

                    else -> {
                        SectionLabel(stringResource(R.string.chat_style_notif_icon_title))
                        Text(
                            text = stringResource(R.string.chat_style_icon_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                        // Mini status bar preview
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainerHighest,
                            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "12:30".inAppNumerals(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.onSurface
                                    )
                                    val previewIconColor = draft.notificationIcon.defaultColor()
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(previewIconColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(draft.notificationIcon.smallIconRes()),
                                            contentDescription = notificationIconLabel(draft.notificationIcon),
                                            tint = previewIconColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Wifi,
                                        contentDescription = null,
                                        tint = cs.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.BatteryFull,
                                        contentDescription = null,
                                        tint = cs.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NotificationIconStyle.entries.forEach { style ->
                                NotificationIconTile(
                                    style = style,
                                    selected = draft.notificationIcon == style,
                                    accentColor = previewAccent,
                                    testTag = "chat_style_notif_icon_${style.key}",
                                    onClick = { draft = draft.copy(notificationIcon = style) }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            Spacer(Modifier.height(10.dp))

            // Sticky bottom action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("chat_style_cancel_button")
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
                Button(
                    onClick = { onApply(draft) },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("chat_style_apply_button")
                ) {
                    Text(stringResource(R.string.chat_style_apply))
                }
            }
        }
    }

    if (showStudioDialog) {
        ChatStyleStudioDialog(
            initialStyle = draft,
            hasCopiedStyle = hasCopiedStyle,
            savedTemplates = savedTemplates,
            onCopyStyle = onCopyStyle,
            onPasteStyle = onPasteStyle,
            onSaveTemplate = onSaveTemplate,
            onDeleteTemplate = onDeleteTemplate,
            onApply = { updated ->
                draft = updated
                showStudioDialog = false
            },
            onReset = {
                draft = ChatStyle.DEFAULT.copy(wallpaper = draft.wallpaper, notificationIcon = draft.notificationIcon)
                showStudioDialog = false
            },
            onDismiss = { showStudioDialog = false }
        )
    }
}

@Composable
internal fun NotificationIconTile(
    style: NotificationIconStyle,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val label = notificationIconLabel(style)
    val iconColor = style.defaultColor()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = selected
            }
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.size(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = if (selected) 0.24f else 0.13f))
                    .border(
                        width = if (selected) 2.2.dp else 1.dp,
                        color = if (selected) iconColor else iconColor.copy(alpha = 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(style.smallIconRes()),
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(iconColor)
                        .border(1.5.dp, cs.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = cs.surface,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) iconColor else cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun notificationIconLabel(style: NotificationIconStyle): String = when (style) {
    NotificationIconStyle.DEFAULT -> stringResource(R.string.notif_icon_default)
    NotificationIconStyle.HEART -> stringResource(R.string.notif_icon_heart)
    NotificationIconStyle.ENVELOPE -> stringResource(R.string.notif_icon_envelope)
    NotificationIconStyle.STAR -> stringResource(R.string.notif_icon_star)
    NotificationIconStyle.BELL -> stringResource(R.string.notif_icon_bell)
    NotificationIconStyle.BOLT -> stringResource(R.string.notif_icon_bolt)
    NotificationIconStyle.PAPER_PLANE -> stringResource(R.string.notif_icon_paper_plane)
    NotificationIconStyle.FORUM -> stringResource(R.string.notif_icon_forum)
    NotificationIconStyle.SHIELD -> stringResource(R.string.notif_icon_shield)
    NotificationIconStyle.SMILE -> stringResource(R.string.notif_icon_smile)
    NotificationIconStyle.CROWN -> stringResource(R.string.notif_icon_crown)
    NotificationIconStyle.DIAMOND -> stringResource(R.string.notif_icon_diamond)
    NotificationIconStyle.LOCK -> stringResource(R.string.notif_icon_lock)
    NotificationIconStyle.FLAG -> stringResource(R.string.notif_icon_flag)
    NotificationIconStyle.LOCATION -> stringResource(R.string.notif_icon_location)
    NotificationIconStyle.CAMERA -> stringResource(R.string.notif_icon_camera)
    NotificationIconStyle.MUSIC -> stringResource(R.string.notif_icon_music)
    NotificationIconStyle.FIRE -> stringResource(R.string.notif_icon_fire)
    NotificationIconStyle.GIFT -> stringResource(R.string.notif_icon_gift)
    NotificationIconStyle.BOOKMARK -> stringResource(R.string.notif_icon_bookmark)
}

@Composable
internal fun AppIconTile(
    style: AppIconStyle,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val label = appIconLabel(style)
    val (bgRes, fgRes) = appIconDrawables(style)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = selected
            }
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(15.dp)
                    )
            ) {
                Image(
                    painter = painterResource(bgRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Image(
                    painter = painterResource(fgRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.42f
                            scaleY = 1.42f
                        }
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(cs.primary)
                        .border(1.5.dp, cs.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = cs.onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) cs.primary else cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

internal fun appIconDrawables(style: AppIconStyle): Pair<Int, Int> = when (style) {
    AppIconStyle.DEFAULT -> R.drawable.ic_launcher_background to R.drawable.ic_launcher_foreground
    AppIconStyle.AMOLED -> R.drawable.ic_launcher_bg_amoled to R.drawable.ic_launcher_fg_amoled
    AppIconStyle.PASTEL -> R.drawable.ic_launcher_bg_pastel to R.drawable.ic_launcher_fg_pastel
    AppIconStyle.MONO -> R.drawable.ic_launcher_bg_mono to R.drawable.ic_launcher_fg_mono
    AppIconStyle.GLOSSY -> R.drawable.ic_launcher_background_glossy to R.drawable.ic_launcher_foreground_glossy
    AppIconStyle.EMERALD -> R.drawable.ic_launcher_bg_emerald to R.drawable.ic_launcher_fg_emerald
    AppIconStyle.VIOLET -> R.drawable.ic_launcher_bg_violet to R.drawable.ic_launcher_fg_violet
    AppIconStyle.CORAL -> R.drawable.ic_launcher_bg_coral to R.drawable.ic_launcher_fg_coral
    AppIconStyle.TEAL -> R.drawable.ic_launcher_bg_teal to R.drawable.ic_launcher_fg_teal
    AppIconStyle.GOLD -> R.drawable.ic_launcher_bg_gold to R.drawable.ic_launcher_fg_gold
    AppIconStyle.CRIMSON -> R.drawable.ic_launcher_bg_crimson to R.drawable.ic_launcher_fg_crimson
}

@Composable
internal fun appIconLabel(style: AppIconStyle): String = when (style) {
    AppIconStyle.DEFAULT -> stringResource(R.string.appearance_icon_default)
    AppIconStyle.AMOLED -> stringResource(R.string.appearance_icon_amoled)
    AppIconStyle.PASTEL -> stringResource(R.string.appearance_icon_pastel)
    AppIconStyle.MONO -> stringResource(R.string.appearance_icon_mono)
    AppIconStyle.GLOSSY -> stringResource(R.string.appearance_icon_glossy)
    AppIconStyle.EMERALD -> stringResource(R.string.appearance_icon_emerald)
    AppIconStyle.VIOLET -> stringResource(R.string.appearance_icon_violet)
    AppIconStyle.CORAL -> stringResource(R.string.appearance_icon_coral)
    AppIconStyle.TEAL -> stringResource(R.string.appearance_icon_teal)
    AppIconStyle.GOLD -> stringResource(R.string.appearance_icon_gold)
    AppIconStyle.CRIMSON -> stringResource(R.string.appearance_icon_crimson)
}

@Composable
internal fun bubbleShapeLabel(shape: BubbleShapeStyle): String = when (shape) {
    BubbleShapeStyle.ROUNDED -> stringResource(R.string.chat_style_shape_rounded)
    BubbleShapeStyle.SOFT -> stringResource(R.string.chat_style_shape_soft)
    BubbleShapeStyle.SHARP -> stringResource(R.string.chat_style_shape_sharp)
    BubbleShapeStyle.LEAF -> stringResource(R.string.chat_style_shape_leaf)
    BubbleShapeStyle.PILL -> stringResource(R.string.chat_style_shape_pill)
    BubbleShapeStyle.TAIL -> stringResource(R.string.chat_style_shape_tail)
    BubbleShapeStyle.OUTLINE -> stringResource(R.string.chat_style_shape_outline)
    BubbleShapeStyle.CUT -> stringResource(R.string.chat_style_shape_cut)
}

@Composable
internal fun ChatStyleColorRow(
    title: String,
    presets: List<ChatColorPreset>,
    selectedKey: String,
    defaultPreviewColor: Color,
    accentRingColor: Color,
    tagPrefix: String,
    onSelect: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val defaultDesc = stringResource(R.string.chat_style_default)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = cs.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ChatStyleSwatch(
                color = defaultPreviewColor,
                isSelected = selectedKey == ChatStyle.DEFAULT_KEY,
                accentRingColor = accentRingColor,
                contentDesc = "$title: $defaultDesc",
                testTag = "chat_style_${tagPrefix}_default",
                onClick = { onSelect(ChatStyle.DEFAULT_KEY) }
            )
            presets.forEach { preset ->
                ChatStyleSwatch(
                    color = Color(preset.argb),
                    isSelected = selectedKey == preset.key,
                    accentRingColor = accentRingColor,
                    contentDesc = "$title: ${preset.key}",
                    testTag = "chat_style_${tagPrefix}_${preset.key}",
                    onClick = { onSelect(preset.key) }
                )
            }
        }
    }
}

@Composable
internal fun ChatStyleSwatch(
    color: Color,
    isSelected: Boolean,
    accentRingColor: Color,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val checkTint = contrastInkForColor(color)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = contentDesc
                selected = isSelected
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) accentRingColor else cs.outlineVariant,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = checkTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
