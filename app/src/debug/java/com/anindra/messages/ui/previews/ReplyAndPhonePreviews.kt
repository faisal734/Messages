package com.anindra.messages.ui.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.anindra.messages.ui.InlineQuotedMessage
import com.anindra.messages.ui.PendingReply
import com.anindra.messages.ui.PhoneActionRow
import com.anindra.messages.ui.PhoneNumberActionSheet
import com.anindra.messages.ui.ReplyPreviewBar
import com.anindra.messages.ui.SelectExcerptReplyDialog
import com.anindra.messages.ui.theme.MessagesTheme

@PreviewLightDark
@Composable
fun ReplyPreviewBarPreview() {
    MessagesTheme {
        Box(Modifier.padding(12.dp)) {
            ReplyPreviewBar(
                reply = PendingReply(
                    messageId = 1L,
                    snippet = "موعدنا غداً 5م",
                    isExcerpt = false
                ),
                onDismiss = {}
            )
        }
    }
}

@PreviewLightDark
@Composable
fun InlineQuotedMessagePreview() {
    MessagesTheme {
        Box(Modifier.padding(12.dp)) {
            InlineQuotedMessage(
                quote = "موعدنا غداً 5م",
                accentColor = MaterialTheme.colorScheme.primary,
                textColor = MaterialTheme.colorScheme.onSurface,
                onClick = {}
            )
        }
    }
}

@PreviewLightDark
@Composable
fun SelectExcerptReplyDialogPreview() {
    MessagesTheme {
        SelectExcerptReplyDialog(
            messageBody = "تفضل رقم التواصل 0501234567 والموعد غداً الساعة الخامسة مساءً",
            onConfirmExcerpt = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun PhoneNumberActionSheetPreview() {
    MessagesTheme {
        PhoneNumberActionSheet(
            displayNumber = "٠٥٠١٢٣٤٥٦٧",
            dialableNumber = "0501234567",
            onDismiss = {},
            onMessage = {}
        )
    }
}

@PreviewLightDark
@Composable
fun PhoneActionRowPreview() {
    MessagesTheme {
        Box(Modifier.padding(12.dp)) {
            PhoneActionRow(
                icon = Icons.Rounded.Call,
                label = "اتصال",
                testTag = "preview_phone_call",
                onClick = {}
            )
        }
    }
}
