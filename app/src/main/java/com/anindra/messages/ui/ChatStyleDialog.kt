package com.anindra.messages.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.BubbleShapeStyle
import com.anindra.messages.data.ChatColorPreset
import com.anindra.messages.data.ChatStyle
import com.anindra.messages.data.ChatStylePalette
import com.anindra.messages.ui.theme.incomingBubble
import com.anindra.messages.ui.theme.outgoingBubble

import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import com.anindra.messages.data.WallpaperConfig
import com.anindra.messages.data.WallpaperPattern
import com.anindra.messages.data.WallpaperStore

@Composable
internal fun ChatStyleDialog(
    initialStyle: ChatStyle,
    onApply: (ChatStyle) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
    wallpaperScopeKey: String = "chat_default"
) {
    var draft by remember(initialStyle) { mutableStateOf(initialStyle) }
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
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

    val previewIncomingBg = draft.incomingArgb?.let { Color(it) } ?: cs.incomingBubble
    val previewIncomingInk = draft.incomingArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.onSurface
    val previewOutgoingBg = draft.outgoingArgb?.let { Color(it) } ?: cs.outgoingBubble
    val previewOutgoingInk = draft.outgoingArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.onPrimaryContainer
    val previewAccent = draft.accentArgb?.let { Color(it) } ?: cs.primary
    val previewOnAccent = draft.accentArgb?.let { Color(ChatStylePalette.contrastTextArgb(it)) } ?: cs.onPrimary

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_style_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                color = previewIncomingBg,
                                shape = draft.shape.corners(BubblePosition.SINGLE, isMe = false).toShape()
                            ) {
                                Text(
                                    text = stringResource(R.string.chat_style_preview_incoming),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = previewIncomingInk,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            val outShape = draft.shape.corners(BubblePosition.SINGLE, isMe = true).toShape()
                            Surface(
                                color = if (draft.gradientBubbles) Color.Transparent else previewOutgoingBg,
                                shape = outShape,
                                modifier = if (draft.gradientBubbles) {
                                    Modifier.background(
                                        Brush.linearGradient(
                                            listOf(previewOutgoingBg, previewOutgoingBg.gradientPartner())
                                        ),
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
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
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

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.chat_style_shape),
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BubbleShapeStyle.entries.forEach { shape ->
                            val label = stringResource(
                                when (shape) {
                                    BubbleShapeStyle.ROUNDED -> R.string.chat_style_shape_rounded
                                    BubbleShapeStyle.SOFT -> R.string.chat_style_shape_soft
                                    BubbleShapeStyle.SHARP -> R.string.chat_style_shape_sharp
                                    BubbleShapeStyle.LEAF -> R.string.chat_style_shape_leaf
                                }
                            )
                            val isSelected = draft.shape == shape
                            FilterChip(
                                selected = isSelected,
                                onClick = { draft = draft.copy(shape = shape) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = previewAccent.copy(alpha = 0.18f),
                                    selectedLabelColor = cs.onSurface
                                ),
                                modifier = Modifier.testTag("chat_style_shape_${shape.key}")
                            )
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { draft = draft.copy(gradientBubbles = !draft.gradientBubbles) }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.appearance_gradient_bubbles),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = draft.gradientBubbles,
                        onCheckedChange = { draft = draft.copy(gradientBubbles = it) }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.appearance_wallpaper_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            wpPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.appearance_wallpaper_pick))
                        }
                        if (draft.wallpaper.imagePath.isNotBlank()) {
                            OutlinedButton(onClick = {
                                WallpaperStore.clearImage(context, wallpaperScopeKey)
                                draft = draft.copy(wallpaper = draft.wallpaper.copy(imagePath = ""))
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.appearance_wallpaper_clear))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WallpaperPattern.entries.forEach { pat ->
                            FilterChip(
                                selected = draft.wallpaper.imagePath.isBlank() && draft.wallpaper.pattern == pat,
                                onClick = {
                                    draft = draft.copy(
                                        wallpaper = draft.wallpaper.copy(imagePath = "", pattern = pat)
                                    )
                                },
                                label = { Text(wallpaperPatternLabel(pat)) }
                            )
                        }
                    }
                }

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
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.chat_style_reset))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("chat_style_cancel_button")
            ) {
                Text(stringResource(R.string.common_cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onApply(draft) },
                modifier = Modifier.testTag("chat_style_apply_button")
            ) {
                Text(stringResource(R.string.chat_style_apply))
            }
        }
    )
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
    val checkTint = Color(ChatStylePalette.contrastTextArgb(
        ((color.alpha * 255).toLong() shl 24) or
            ((color.red * 255).toLong() shl 16) or
            ((color.green * 255).toLong() shl 8) or
            (color.blue * 255).toLong()
    ))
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
