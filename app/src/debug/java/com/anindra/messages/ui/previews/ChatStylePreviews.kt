package com.anindra.messages.ui.previews

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.anindra.messages.data.BubbleShapeStyle
import com.anindra.messages.data.ChatStyle
import com.anindra.messages.data.ChatStylePalette
import com.anindra.messages.data.NotificationIconStyle
import com.anindra.messages.ui.ChatStyleColorRow
import com.anindra.messages.ui.ChatStyleDialog
import com.anindra.messages.ui.ChatStyleSwatch
import com.anindra.messages.ui.NotificationIconTile
import com.anindra.messages.ui.notificationIconLabel
import com.anindra.messages.ui.theme.MessagesTheme
import com.anindra.messages.ui.theme.outgoingBubble

@PreviewLightDark
@Preview(name = "Chat style dialog", showBackground = true, widthDp = 380)
@Composable
private fun ChatStyleDialogPreview() {
    MessagesTheme {
        ChatStyleDialog(
            initialStyle = ChatStyle(
                outgoingKey = "teal",
                incomingKey = "cool_blue",
                accentKey = "teal",
                shape = BubbleShapeStyle.SOFT,
                borderEnabled = true,
                borderKey = "gold",
                textKey = "navy",
                notificationIcon = NotificationIconStyle.HEART
            ),
            onApply = {},
            onReset = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Chat style color row", showBackground = true, widthDp = 380)
@Composable
private fun ChatStyleColorRowPreview() {
    MessagesTheme {
        ChatStyleColorRow(
            title = "Outgoing bubble color",
            presets = ChatStylePalette.outgoingPresets,
            selectedKey = "ocean",
            defaultPreviewColor = MaterialTheme.colorScheme.outgoingBubble,
            accentRingColor = MaterialTheme.colorScheme.primary,
            tagPrefix = "preview",
            onSelect = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Chat style swatch", showBackground = true)
@Composable
private fun ChatStyleSwatchPreview() {
    MessagesTheme {
        ChatStyleSwatch(
            color = MaterialTheme.colorScheme.primary,
            isSelected = true,
            accentRingColor = MaterialTheme.colorScheme.primary,
            contentDesc = "Primary",
            testTag = "swatch_preview",
            onClick = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "App icon tile", showBackground = true)
@Composable
private fun AppIconTilePreview() {
    MessagesTheme {
        com.anindra.messages.ui.AppIconTile(
            style = com.anindra.messages.data.AppIconStyle.GOLD,
            selected = true,
            testTag = "icon_preview",
            onClick = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Message note editor", showBackground = true, widthDp = 360)
@Composable
private fun MessageNoteEditorDialogPreview() {
    MessagesTheme {
        com.anindra.messages.ui.MessageNoteEditorDialog(
            initialNote = "Call back tomorrow at 10 AM",
            onSave = {},
            onDelete = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Notification icon tile", showBackground = true)
@Composable
private fun NotificationIconTilePreview() {
    MessagesTheme {
        NotificationIconTile(
            style = NotificationIconStyle.HEART,
            selected = true,
            accentColor = MaterialTheme.colorScheme.primary,
            testTag = "notif_icon_preview",
            onClick = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Bubble shape label", showBackground = true)
@Composable
private fun BubbleShapeLabelPreview() {
    MessagesTheme {
        androidx.compose.material3.Text(
            text = "${com.anindra.messages.ui.bubbleShapeLabel(BubbleShapeStyle.OUTLINE)} · ${com.anindra.messages.ui.appIconLabel(com.anindra.messages.data.AppIconStyle.GOLD)} · ${notificationIconLabel(NotificationIconStyle.STAR)}"
        )
    }
}
