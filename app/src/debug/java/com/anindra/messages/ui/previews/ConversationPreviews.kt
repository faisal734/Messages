package com.anindra.messages.ui.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Drafts
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.anindra.messages.data.SwipeAction
import com.anindra.messages.ui.ChangeAffordance
import com.anindra.messages.ui.ConversationRow
import com.anindra.messages.ui.ConversationSelectionBar
import com.anindra.messages.ui.ExpressiveTab
import com.anindra.messages.ui.ExpressiveTabs
import com.anindra.messages.data.StarredMessage
import com.anindra.messages.ui.SearchScope
import com.anindra.messages.data.CategoryRule
import com.anindra.messages.data.InboxCategory
import com.anindra.messages.data.RuleKind
import com.anindra.messages.ui.AddCategoryRuleForm
import com.anindra.messages.ui.RuleSection
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.rounded.Favorite
import com.anindra.messages.ui.InboxCategoryChip
import com.anindra.messages.ui.InboxCategoryChips
import com.anindra.messages.ui.InboxCategoryEmptyState
import com.anindra.messages.ui.SearchScopeChips
import com.anindra.messages.ui.SheetActionRow
import com.anindra.messages.ui.StarredHitRow
import com.anindra.messages.ui.StarredMessageCard
import com.anindra.messages.ui.StarredMessageListContent
import com.anindra.messages.ui.StartChatFab
import com.anindra.messages.ui.SwipeActionDialog
import com.anindra.messages.ui.SwipeActionPreview
import com.anindra.messages.ui.SwipeConversationItem
import com.anindra.messages.ui.SwipeDirection
import com.anindra.messages.data.ChatAutoDeleteAction
import com.anindra.messages.data.ChatAutoDeleteConfig
import com.anindra.messages.data.ChatAutoDeleteDuration
import com.anindra.messages.data.CustomCategory
import com.anindra.messages.data.DelayedSendItem
import com.anindra.messages.data.MessageReminder
import com.anindra.messages.data.NotificationDisplayMode
import com.anindra.messages.data.SearchFilters
import com.anindra.messages.ui.AdvancedSearchDialog
import com.anindra.messages.ui.AssignCustomCategoryDialog
import com.anindra.messages.ui.ChatAutoDeleteDialog
import com.anindra.messages.ui.CustomCategoryForm
import com.anindra.messages.ui.DelayedSendBanner
import com.anindra.messages.ui.DetailTimelineStep
import com.anindra.messages.ui.LockedChatsEmptyState
import com.anindra.messages.ui.MessageReminderDialog
import com.anindra.messages.ui.NotificationDisplayModeDialog
import com.anindra.messages.ui.ReminderPresetRow
import com.anindra.messages.ui.theme.A11yOptions
import com.anindra.messages.ui.theme.MessagesTheme
import com.anindra.messages.R

/** The long-press action sheet, in both the destructive and the neutral tone. */
@PreviewLightDark
@Preview(name = "Conversation action sheet rows", showBackground = true, widthDp = 380)
@Composable
private fun SheetActionRowsPreview() {
    Stage {
        SheetActionRow(Icons.Rounded.PushPin, "Pin", MaterialTheme.colorScheme.onSurface, {})
        SheetActionRow(Icons.Rounded.MarkChatRead, "Mark as read", MaterialTheme.colorScheme.onSurface, {})
        SheetActionRow(Icons.Rounded.Drafts, "Mark as unread", MaterialTheme.colorScheme.onSurface, {})
        SheetActionRow(Icons.Rounded.Archive, "Archive", MaterialTheme.colorScheme.onSurface, {})
        SheetActionRow(Icons.Rounded.Block, "Block", MaterialTheme.colorScheme.error, {})
        SheetActionRow(Icons.Rounded.Delete, "Delete", MaterialTheme.colorScheme.error, {})
    }
}

@PreviewLightDark
@Preview(name = "New chat FAB", showBackground = true, widthDp = 380)
@Composable
private fun StartChatFabPreview() {
    Stage {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            StartChatFab(expanded = false) {}
            StartChatFab(expanded = true) {}
        }
    }
}

@PreviewLightDark
@Preview(name = "New chat choice sheet", showBackground = true, widthDp = 380)
@Composable
private fun NewChatChoiceSheetPreview() {
    Stage {
        com.anindra.messages.ui.NewChatChoiceSheet(
            onSingleChat = {},
            onGroupMessage = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Conversation rows", showBackground = true, widthDp = 380)
@Composable
private fun ConversationRowsPreview() {
    Stage {
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(1, "Priya Raman", "Are we still on for tomorrow?", unreadCount = 2),
            workProfile = false,
            showArchived = false,
            onClick = {}
        )
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(2, "+15551239999", "Ok sounds good 👍", isMe = true),
            workProfile = false,
            showArchived = false,
            onClick = {}
        )
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(3, "Work group", "Ana: pushed the fix", groupTitle = "Ana, Ben, Chi"),
            workProfile = true,
            showArchived = false,
            onClick = {}
        )
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(4, "Draft thread", "last message", draft = "typing a reply"),
            workProfile = false,
            showArchived = false,
            onClick = {}
        )
    }
}

/** The multi-select bar and the selected/unselected rows it drives (#340). */
@PreviewLightDark
@Preview(name = "Conversation selection", showBackground = true, widthDp = 380)
@Composable
private fun ConversationSelectionPreview() {
    Stage {
        ConversationSelectionBar(
            selectedCount = 2,
            archivingEnabled = true,
            onClear = {},
            onDelete = {},
            onArchive = {},
            onSelectAll = {}
        )
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(5, "Priya Raman", "Are we still on for tomorrow?", unreadCount = 2),
            workProfile = false,
            showArchived = false,
            onClick = {},
            selectionMode = true,
            selected = true
        )
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(6, "+15551239999", "Ok sounds good 👍"),
            workProfile = false,
            showArchived = false,
            onClick = {},
            selectionMode = true,
            selected = false
        )
    }
}

@PreviewLightDark
@Preview(name = "Conversation row (archived, pinned, blocked)", showBackground = true, widthDp = 380)
@Composable
private fun ConversationRowFlagsPreview() {
    // The flag badges share a row, so they are previewed together rather than
    // one at a time; an overlap only shows up when they coexist.
    Stage {
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(5, "Pinned thread", "stuck to the top", pinned = true),
            workProfile = false,
            showArchived = false,
            onClick = {}
        )
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(6, "Archived thread", "moved out of the inbox", archived = true),
            workProfile = false,
            showArchived = true,
            onClick = {}
        )
        ConversationRow(
            context = androidx.compose.ui.platform.LocalContext.current,
            settings = fullRowSettings,
            convo = sampleConversation(7, "Spam sender", "WIN A PRIZE", blocked = true, unreadCount = 9),
            workProfile = false,
            showArchived = false,
            onClick = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Swipe action dialog", showBackground = true, widthDp = 380)
@Composable
private fun SwipeActionDialogPreview() {
    Stage {
        SwipeActionDialog(current = SwipeAction.DELETE, onPick = {}, onDismiss = {})
    }
}

@PreviewLightDark
@Preview(name = "Change affordance label", showBackground = true, widthDp = 380)
@Composable
private fun ChangeAffordancePreview() {
    // The section heading above the swipe action pickers.
    Stage { ChangeAffordance() }
}

@PreviewLightDark
@Preview(name = "Connected tabs", showBackground = true, widthDp = 380)
@Composable
private fun ExpressiveTabsPreview() {
    Stage {
        ExpressiveTabs(
            tabs = listOf(
                ExpressiveTab(R.string.trash_tab_conversations, Icons.Rounded.ChatBubble),
                ExpressiveTab(R.string.trash_tab_messages, Icons.AutoMirrored.Rounded.Chat)
            ),
            selected = 0,
            onSelect = {}
        )
        ExpressiveTabs(
            tabs = listOf(
                ExpressiveTab(R.string.spam_tab_conversations, Icons.Rounded.ChatBubble),
                ExpressiveTab(R.string.spam_tab_messages, Icons.AutoMirrored.Rounded.Chat)
            ),
            selected = 1,
            onSelect = {}
        )
    }
}


@PreviewLightDark
@Preview(name = "Search scopes", showBackground = true, widthDp = 380)
@Composable
private fun SearchScopeChipsPreview() {
    Stage {
        SearchScopeChips(selected = SearchScope.Starred, onSelect = {})
        SearchScopeChips(selected = SearchScope.All, onSelect = {})
    }
}

@PreviewLightDark
@Preview(name = "Search filter chips", showBackground = true, widthDp = 380)
@Composable
private fun SearchFilterChipsPreview() {
    val resolved = com.anindra.messages.ui.rememberSearchQueryFilters(
        "from:\"Kami 0910\" has:attachment before:2026/11/1 invoices",
        com.anindra.messages.data.CalendarSystem.GREGORIAN
    )
    Stage {
        com.anindra.messages.ui.SearchFilterChips(resolved, onRemove = {})
    }
}

@PreviewLightDark
@Preview(name = "Add category rule", showBackground = true, widthDp = 380)
@Composable
private fun AddCategoryRuleFormPreview() {
    Stage {
        AddCategoryRuleForm(onCancel = {}, onAdd = { _, _, _ -> })
    }
}

@PreviewLightDark
@Preview(name = "Rule sections", showBackground = true, widthDp = 380)
@Composable
private fun RuleSectionPreview() {
    Stage {
        RuleSection(
            category = InboxCategory.SPAM,
            rules = listOf(
                CategoryRule(1, RuleKind.KEYWORD, "gift card", InboxCategory.SPAM),
                CategoryRule(2, RuleKind.SENDER, "HDFCBK", InboxCategory.SPAM)
            ),
            onDelete = {}
        )
        RuleSection(category = InboxCategory.TRANSACTIONS, rules = emptyList(), onDelete = {})
    }
}

@PreviewLightDark
@Preview(name = "Inbox categories", showBackground = true, widthDp = 380)
@Composable
private fun InboxCategoryChipsPreview() {
    Stage {
        InboxCategoryChips(
            selected = null,
            onSelect = {},
            unreadCounts = mapOf(null to 5, InboxCategory.FAVORITES to 2, InboxCategory.TRANSACTIONS to 3)
        )
        InboxCategoryChips(selected = InboxCategory.FAVORITES, onSelect = {})
        InboxCategoryChips(selected = InboxCategory.TRANSACTIONS, onSelect = {})
        InboxCategoryChip(
            label = "Favorites",
            selected = true,
            onClick = {},
            icon = Icons.Rounded.Favorite,
            unreadCount = 2
        )
    }
}

@PreviewLightDark
@Preview(name = "Inbox category empty states", showBackground = true, widthDp = 380)
@Composable
private fun InboxCategoryEmptyStatePreview() {
    Stage {
        InboxCategoryEmptyState(category = InboxCategory.FAVORITES, modifier = Modifier.padding(vertical = 24.dp))
        InboxCategoryEmptyState(category = InboxCategory.TRANSACTIONS, modifier = Modifier.padding(vertical = 24.dp))
    }
}

@PreviewLightDark
@Preview(name = "Starred hit (RTL + LTR)", showBackground = true, widthDp = 380)
@Composable
private fun StarredHitRowPreview() {
    Stage {
        StarredHitRow(
            hit = StarredMessage(
                messageId = 1,
                conversationId = 1,
                body = "🎁ام هر ماه، هدیه ویژه همراه اول برای 8",
                timestamp = 1_790_000_000_000,
                isMe = false,
                chatName = "MCI Offers",
                address = "+9830000",
                locked = false
            ),
            now = 1_790_000_600_000,
            onClick = {}
        )
        StarredHitRow(
            hit = StarredMessage(
                messageId = 2,
                conversationId = 2,
                body = "Booked the table for seven, see you there",
                timestamp = 1_790_000_000_000,
                isMe = true,
                chatName = "Sara",
                address = "+989120001111",
                locked = false
            ),
            now = 1_790_000_600_000,
            onClick = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Starred messages list and card", showBackground = true, widthDp = 380)
@Composable
private fun StarredMessagesListPreview() {
    val sample = listOf(
        StarredMessage(
            messageId = 10,
            conversationId = 1,
            body = "Gate closes at 7:30 PM, don't forget your passport.",
            timestamp = 1_790_000_000_000,
            isMe = false,
            chatName = "Omar",
            address = "+966500000001",
            locked = false
        ),
        StarredMessage(
            messageId = 11,
            conversationId = 2,
            body = "Hidden body",
            timestamp = 1_790_000_300_000,
            isMe = false,
            chatName = "Private",
            address = "+966500000002",
            locked = false,
            conversationLocked = true
        )
    )
    Stage {
        StarredMessageCard(
            hit = sample.first(),
            now = 1_790_000_600_000,
            hideLinks = false,
            showSender = true,
            onClick = {},
            onUnstar = {}
        )
        StarredMessageListContent(
            items = sample,
            now = 1_790_000_600_000,
            hideLinks = false,
            showSender = false,
            hasQuery = false,
            onOpen = {},
            onUnstar = {},
            modifier = Modifier.height(220.dp)
        )
        StarredMessageListContent(
            items = emptyList(),
            now = 1_790_000_600_000,
            hideLinks = false,
            showSender = true,
            hasQuery = false,
            onOpen = {},
            onUnstar = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Locked chats empty state", showBackground = true, widthDp = 380)
@Composable
private fun LockedChatsEmptyStatePreview() {
    Stage {
        LockedChatsEmptyState(modifier = Modifier.padding(vertical = 32.dp))
    }
}

@PreviewLightDark
@Preview(name = "Notification display mode dialog", showBackground = true, widthDp = 380)
@Composable
private fun NotificationDisplayModeDialogPreview() {
    Stage {
        NotificationDisplayModeDialog(
            title = "Notification display",
            selected = NotificationDisplayMode.SENDER_ONLY,
            allowDefaultOption = true,
            appDefaultMode = NotificationDisplayMode.SENDER_AND_BODY,
            onSelect = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Chat auto-delete dialog", showBackground = true, widthDp = 380)
@Composable
private fun ChatAutoDeleteDialogPreview() {
    Stage {
        ChatAutoDeleteDialog(
            initial = ChatAutoDeleteConfig(
                duration = ChatAutoDeleteDuration.SEVEN_DAYS,
                action = ChatAutoDeleteAction.TRASH,
                enabledAt = 1_790_000_000_000L
            ),
            onSave = { _, _ -> },
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Delayed send banner", showBackground = true, widthDp = 380)
@Composable
private fun DelayedSendBannerPreview() {
    Stage {
        DelayedSendBanner(
            item = DelayedSendItem(
                conversationId = 1L,
                body = "I will arrive in ten minutes, see you there.",
                subId = -1,
                totalSeconds = 10,
                remainingSeconds = 6
            ),
            onSendNow = {},
            onCancel = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Message reminder dialog", showBackground = true, widthDp = 380)
@Composable
private fun MessageReminderDialogPreview() {
    Stage {
        MessageReminderDialog(
            existing = MessageReminder(
                id = 1L,
                conversationId = 1L,
                messageId = 10L,
                address = "+15550001234",
                senderName = "Priya Raman",
                snippet = "Bring the signed contract",
                triggerAtMillis = 1_790_003_600_000L
            ),
            onSchedule = {},
            onRemove = {},
            onPickCustom = {},
            onDismiss = {}
        )
        ReminderPresetRow(
            icon = Icons.Rounded.Drafts,
            label = "In 1 hour",
            tag = "preview_reminder_preset",
            onClick = {}
        )
        DetailTimelineStep(
            icon = Icons.Rounded.MarkChatRead,
            label = "Delivered",
            value = "Today, 12:30 PM"
        )
    }
}

@PreviewLightDark
@Preview(name = "Advanced search dialog", showBackground = true, widthDp = 380)
@Composable
private fun AdvancedSearchDialogPreview() {
    Stage {
        AdvancedSearchDialog(
            initial = SearchFilters.SearchFiltersData(
                from = "Priya",
                hasAttachment = true,
                hasLink = true,
                direction = SearchFilters.Direction.RECEIVED
            ),
            onApply = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Custom category form", showBackground = true, widthDp = 380)
@Composable
private fun CustomCategoryFormPreview() {
    Stage {
        CustomCategoryForm(
            existing = CustomCategory(
                id = "work-1",
                name = "Work",
                iconKey = "work",
                keywords = listOf("invoice", "deploy"),
                senders = listOf("HR")
            ),
            onCancel = {},
            onSave = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Assign custom category dialog", showBackground = true, widthDp = 380)
@Composable
private fun AssignCustomCategoryDialogPreview() {
    Stage {
        AssignCustomCategoryDialog(
            conversationId = 42L,
            categories = listOf(
                CustomCategory("c1", "Work", "work", convoIds = setOf(42L)),
                CustomCategory("c2", "Family", "family")
            ),
            onToggle = {},
            onDismiss = {}
        )
    }
}

