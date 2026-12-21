package com.anindra.messages.ui.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.anindra.messages.data.BubbleMetaDisplay
import com.anindra.messages.data.ChatWallpaperStyle
import com.anindra.messages.data.DeliveryIndicatorStyle
import com.anindra.messages.data.Message
import com.anindra.messages.data.MuteDuration
import com.anindra.messages.data.SimCard
import com.anindra.messages.ui.BubbleMetaPickerDialog
import com.anindra.messages.ui.ChatWallpaperPickerDialog
import com.anindra.messages.ui.DeliveryIndicator
import com.anindra.messages.ui.DeliveryIndicatorPickerDialog
import com.anindra.messages.ui.ExpandableMessageDetailsCard
import com.anindra.messages.ui.InlineDetailLine
import com.anindra.messages.ui.MuteConversationDialog
import com.anindra.messages.ui.PreferredSimDialog
import com.anindra.messages.ui.QuickTemplatesSheet
import com.anindra.messages.ui.RowPosition
import com.anindra.messages.ui.SettingsAppearanceHeroCard
import com.anindra.messages.ui.SettingsGroup
import com.anindra.messages.ui.SettingsQuickSearchBar
import com.anindra.messages.ui.SettingsRow
import com.anindra.messages.ui.SettingsSectionHeader
import com.anindra.messages.ui.WhatsAppWallpaperBackground
import com.anindra.messages.data.SettingsStore
import com.anindra.messages.ui.theme.MessagesTheme
import com.anindra.messages.ui.theme.waCheckMuted

@PreviewLightDark
@Composable
fun WhatsAppWallpaperPreview() {
    MessagesTheme {
        Box(Modifier.fillMaxWidth().height(160.dp)) {
            WhatsAppWallpaperBackground(Modifier.fillMaxWidth().height(160.dp))
        }
    }
}

@PreviewLightDark
@Composable
fun DeliveryIndicatorPreview() {
    MessagesTheme {
        Box(Modifier.padding(12.dp)) {
            DeliveryIndicator(
                rawStatus = "delivered",
                deliveryReports = true,
                style = DeliveryIndicatorStyle.COLORED_CHECKS,
                textColor = androidx.compose.material3.MaterialTheme.colorScheme.waCheckMuted
            )
        }
    }
}

@PreviewLightDark
@Composable
fun ExpandableMessageDetailsCardPreview() {
    MessagesTheme {
        ExpandableMessageDetailsCard(
            msg = Message(
                id = 1L,
                conversationId = 1L,
                body = "Hello",
                timestamp = 1_700_000_000_000L,
                sentAt = 1_699_999_990_000L,
                deliveredAt = 1_700_000_005_000L,
                isMe = true,
                status = "delivered"
            ),
            visible = true,
            deliveryReports = true
        )
    }
}

@PreviewLightDark
@Composable
fun DeliveryIndicatorPickerDialogPreview() {
    MessagesTheme {
        DeliveryIndicatorPickerDialog(
            current = DeliveryIndicatorStyle.TEXT,
            onPick = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun InlineDetailLinePreview() {
    MessagesTheme {
        Box(Modifier.padding(12.dp)) {
            InlineDetailLine(
                title = "Sent",
                dateTime = "14:25 · 12/05/2026",
                status = "Delivered",
                statusColor = androidx.compose.material3.MaterialTheme.colorScheme.waCheckMuted
            )
        }
    }
}

@PreviewLightDark
@Composable
fun BubbleMetaPickerDialogPreview() {
    MessagesTheme {
        BubbleMetaPickerDialog(
            current = BubbleMetaDisplay.TIME_AND_STATUS,
            onPick = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun ChatWallpaperPickerDialogPreview() {
    MessagesTheme {
        ChatWallpaperPickerDialog(
            current = ChatWallpaperStyle.PATTERN,
            onPick = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun MuteConversationDialogPreview() {
    MessagesTheme {
        MuteConversationDialog(
            currentlyMuted = false,
            onPick = { _: MuteDuration -> },
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun PreferredSimDialogPreview() {
    MessagesTheme {
        PreferredSimDialog(
            sims = listOf(
                SimCard(
                    subscriptionId = 1,
                    slotIndex = 0,
                    carrierName = "SIM 1",
                    displayName = "SIM 1",
                    mccMnc = "42001",
                    countryIso = "SA",
                    embedded = false
                )
            ),
            currentSubId = -1,
            onPick = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun QuickTemplatesSheetPreview() {
    MessagesTheme {
        QuickTemplatesSheet(
            templates = listOf("On my way", "Call you later"),
            onSelect = {},
            onUpdateTemplates = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun SettingsSectionHeaderPreview() {
    MessagesTheme {
        Column(Modifier.padding(12.dp)) {
            SettingsQuickSearchBar(
                query = "",
                onQueryChange = {},
                modifier = Modifier.padding(bottom = 12.dp)
            )
            SettingsAppearanceHeroCard(
                themeLabel = "System default",
                fontKey = SettingsStore.FONT_CAIRO,
                fontLabel = "Cairo",
                onClick = {},
                modifier = Modifier.padding(bottom = 14.dp)
            )
            SettingsSectionHeader("Appearance & display")
            SettingsGroup {
                SettingsRow(
                    position = RowPosition.FIRST,
                    title = "Theme",
                    subtitle = "System default",
                    onClick = {},
                    leadingIcon = Icons.Rounded.Palette,
                    showChevron = true
                )
                SettingsRow(
                    position = RowPosition.LAST,
                    title = "Delayed sending",
                    subtitle = "Wait before sending a message",
                    checked = true,
                    onChecked = {}
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
fun ExpandableMessageDetailsFailedArabicPreview() {
    MessagesTheme {
        ExpandableMessageDetailsCard(
            msg = Message(
                id = 2L,
                conversationId = 1L,
                body = "مرحباً بكم في التطبيق",
                timestamp = 1_700_000_000_000L,
                sentAt = 1_700_000_000_000L,
                deliveredAt = 0L,
                isMe = true,
                status = "failed"
            ),
            visible = true,
            deliveryReports = true
        )
    }
}


