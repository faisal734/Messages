package com.anindra.messages.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.MessageReplyCodec

/** Pending reply attached to the chat composer (full message or selected excerpt). */
data class PendingReply(
    val messageId: Long,
    val snippet: String,
    val isExcerpt: Boolean
)

/** Compact M3 preview bar drawn directly above the message composer when replying. */
@Composable
internal fun ReplyPreviewBar(
    reply: PendingReply,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    accentColorOverride: Color? = null
) {
    val cs = MaterialTheme.colorScheme
    val accent = accentColorOverride ?: cs.primary
    val overhead = MessageReplyCodec.quoteOverheadChars(reply.snippet)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainerHigh,
        border = BorderStroke(0.5.dp, cs.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("reply_preview_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(
                            if (reply.isExcerpt) R.string.reply_excerpt_label else R.string.reply_label
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.reply_cost_chars, overhead).inAppNumerals(),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                Text(
                    text = reply.snippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp).testTag("reply_preview_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.common_close),
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/** Quoted snippet card rendered inside a bubble for decoded `><quote>\n<reply>` messages. */
@Composable
internal fun InlineQuotedMessage(
    quote: String,
    accentColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor ?: textColor.copy(alpha = 0.08f),
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp)
            .testTag("quoted_message_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = quote,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

/** Bottom sheet letting the user pick a quick sentence/line or drag-select an exact part of a message to reply with a minimal quote. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun SelectExcerptReplyDialog(
    messageBody: String,
    onConfirmExcerpt: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val cleanBody = remember(messageBody) {
        MessageReplyCodec.parse(messageBody)?.replyBody ?: messageBody
    }
    val quickParts = remember(cleanBody) {
        cleanBody
            .split(Regex("[\\r\\n]+|(?<=[.!؟!?؛;])\\s+"))
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinct()
            .take(8)
    }
    var fieldValue by remember(cleanBody) { mutableStateOf(TextFieldValue(cleanBody)) }
    val selectedText = remember(fieldValue) {
        val sel = fieldValue.selection
        if (sel.min < sel.max && sel.max <= fieldValue.text.length) {
            fieldValue.text.substring(sel.min, sel.max).trim()
        } else {
            ""
        }
    }
    val previewSnippet = remember(selectedText) {
        if (selectedText.isNotEmpty()) MessageReplyCodec.makeSnippet(selectedText, isExcerpt = true)
        else ""
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = cs.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cs.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = null,
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.reply_excerpt_dialog_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface
                    )
                    Text(
                        text = stringResource(R.string.reply_excerpt_dialog_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            if (quickParts.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.reply_excerpt_quick_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickParts.forEach { part ->
                            val isSelected = selectedText == part
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val idx = cleanBody.indexOf(part)
                                    if (idx >= 0) {
                                        fieldValue = TextFieldValue(
                                            text = cleanBody,
                                            selection = TextRange(idx, idx + part.length)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = part,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cs.primaryContainer,
                                    selectedLabelColor = cs.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cs.surface,
                border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { updated ->
                        fieldValue = TextFieldValue(text = cleanBody, selection = updated.selection)
                    },
                    readOnly = true,
                    textStyle = directionalStyle(
                        MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                        cleanBody
                    ),
                    cursorBrush = SolidColor(cs.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 84.dp, max = 200.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                        .testTag("excerpt_selector_field")
                )
            }

            if (previewSnippet.isNotEmpty()) {
                val overhead = MessageReplyCodec.quoteOverheadChars(previewSnippet)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(cs.primary)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewSnippet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.reply_cost_chars, overhead).inAppNumerals(),
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.primary
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
                Button(
                    enabled = previewSnippet.isNotEmpty(),
                    onClick = {
                        if (previewSnippet.isNotEmpty()) onConfirmExcerpt(previewSnippet)
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("excerpt_reply_confirm")
                ) {
                    Text(stringResource(R.string.reply_excerpt_action))
                }
            }
        }
    }
}

/** Bottom sheet shown when tapping a phone number inside an SMS bubble. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PhoneNumberActionSheet(
    displayNumber: String,
    dialableNumber: String,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = displayNumber,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )
            PhoneActionRow(
                icon = Icons.Rounded.Call,
                label = stringResource(R.string.phone_action_call),
                testTag = "phone_action_call",
                onClick = {
                    onDismiss()
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialableNumber")))
                    }
                }
            )
            PhoneActionRow(
                icon = Icons.Rounded.ContentCopy,
                label = stringResource(R.string.phone_action_copy),
                testTag = "phone_action_copy",
                onClick = {
                    copyNumber(context, dialableNumber)
                    onDismiss()
                }
            )
            PhoneActionRow(
                icon = Icons.AutoMirrored.Rounded.Chat,
                label = stringResource(R.string.phone_action_message),
                testTag = "phone_action_message",
                onClick = {
                    onDismiss()
                    onMessage(dialableNumber)
                }
            )
            PhoneActionRow(
                icon = Icons.Rounded.PersonAdd,
                label = stringResource(R.string.phone_action_save),
                testTag = "phone_action_save",
                onClick = {
                    onDismiss()
                    ContactActions.addIntent(null, dialableNumber)?.let { intent ->
                        runCatching { context.startActivity(intent) }
                    }
                }
            )
        }
    }
}

@Composable
internal fun PhoneActionRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(cs.secondaryContainer.copy(alpha = 0.78f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun copyNumber(context: Context, number: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("phone", number))
    Toast.makeText(context, context.getString(R.string.phone_action_copied), Toast.LENGTH_SHORT).show()
}
