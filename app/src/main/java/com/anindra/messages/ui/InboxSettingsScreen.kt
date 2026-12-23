package com.anindra.messages.ui

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Drafts
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.ForwardToInbox
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Button
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import com.anindra.messages.data.CategoryRule
import com.anindra.messages.data.CustomCategory
import com.anindra.messages.data.InboxCategory
import com.anindra.messages.data.InboxCategoryRules
import com.anindra.messages.data.RuleKind
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.AppViewModel
import com.anindra.messages.R
import com.anindra.messages.data.SwipeAction


/**
 * Trailing hint that the whole row opens the picker. The row already looks
 * tappable and the row's own click handler does the work, so this is a label
 * rather than a second control.
 */
@Composable
internal fun ChangeAffordance() {
    Text(
        text = stringResource(R.string.settings_swipe_actions_change),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * Per-conversation behaviour, split out of General settings so the top level
 * stays short. Every row is a switch with no description, matching the rest of
 * the settings list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxSettingsScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onOpenRules: () -> Unit,
    scrollState: ScrollState = rememberScrollState()
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val revision by vm.settings.revision.collectAsState()

    var archiving by remember(revision) { mutableStateOf(vm.settings.archivingEnabled) }
    var pinned by remember(revision) { mutableStateOf(vm.settings.pinnedEnabled) }
    var leftAction by remember(revision) { mutableStateOf(vm.settings.swipeLeftAction) }
    var rightAction by remember(revision) { mutableStateOf(vm.settings.swipeRightAction) }
    var showSwipeActions by remember { mutableStateOf(false) }
    var deliveryReports by remember(revision) { mutableStateOf(vm.settings.deliveryReportsEnabled) }
    var deliveryIndicatorStyle by remember(revision) { mutableStateOf(vm.settings.deliveryIndicatorStyle) }
    var showDeliveryStyleDialog by remember { mutableStateOf(false) }
    var bubbleMetaDisplay by remember(revision) { mutableStateOf(vm.settings.bubbleMetaDisplay) }
    var showBubbleMetaDialog by remember { mutableStateOf(false) }
    var chatWallpaperStyle by remember(revision) { mutableStateOf(vm.settings.chatWallpaperStyle) }
    var showWallpaperDialog by remember { mutableStateOf(false) }
    val lastSyncAt = remember(revision) { vm.settings.lastSyncCompletedAt }
    var drafts by remember(revision) { mutableStateOf(vm.settings.draftsEnabled) }
    var simIndicator by remember(revision) { mutableStateOf(vm.settings.showSimIndicator) }
    var unreadAtTop by remember(revision) { mutableStateOf(vm.settings.unreadAtTopEnabled) }
    var emojiButton by remember(revision) { mutableStateOf(vm.settings.emojiButtonEnabled) }
    var forwarding by remember(revision) { mutableStateOf(vm.settings.forwardingEnabled) }
    var delayedSending by remember(revision) { mutableStateOf(vm.settings.delayedSendingEnabled) }
    var delaySeconds by remember(revision) { mutableIntStateOf(vm.settings.delaySeconds) }
    var delayDialog by remember { mutableStateOf(false) }
    var calendarDialog by remember { mutableStateOf(false) }
    var showBlocked by remember { mutableStateOf(false) }
    val blockedNumbers by vm.blockedNumbers().collectAsState(initial = emptyList())

    if (showSwipeActions) {
        val msgSwipeEnabled = remember(revision) { vm.settings.messageSwipeEnabled }
        val msgLeftAction = remember(revision) { vm.settings.messageSwipeLeftAction }
        val msgRightAction = remember(revision) { vm.settings.messageSwipeRightAction }
        val msgHaptics = remember(revision) { vm.settings.messageSwipeHapticsEnabled }
        val msgTrayTrash = remember(revision) { vm.settings.messageSwipeTrayTrash }
        val msgTrayForever = remember(revision) { vm.settings.messageSwipeTrayDeleteForever }
        val msgTrayNote = remember(revision) { vm.settings.messageSwipeTrayNote }
        SwipeActionsScreen(
            leftAction = leftAction,
            rightAction = rightAction,
            onLeftChange = { picked ->
                leftAction = picked
                vm.settings.swipeLeftAction = picked
            },
            onRightChange = { picked ->
                rightAction = picked
                vm.settings.swipeRightAction = picked
            },
            onBack = { showSwipeActions = false },
            messageSwipeEnabled = msgSwipeEnabled,
            messageLeftAction = msgLeftAction,
            messageRightAction = msgRightAction,
            messageHapticsEnabled = msgHaptics,
            showTrayTrash = msgTrayTrash,
            showTrayDeleteForever = msgTrayForever,
            showTrayNote = msgTrayNote,
            onMessageSwipeEnabledChange = { vm.settings.messageSwipeEnabled = it },
            onMessageLeftChange = { vm.settings.messageSwipeLeftAction = it },
            onMessageRightChange = { vm.settings.messageSwipeRightAction = it },
            onMessageHapticsChange = { vm.settings.messageSwipeHapticsEnabled = it },
            onTrayTrashChange = { vm.settings.messageSwipeTrayTrash = it },
            onTrayDeleteForeverChange = { vm.settings.messageSwipeTrayDeleteForever = it },
            onTrayNoteChange = { vm.settings.messageSwipeTrayNote = it },
            onResetMessageDefaults = { vm.settings.resetMessageSwipeDefaults() }
        )
        return
    }

    Scaffold(
        // Same sheet as General settings: page and app bar are surfaceContainer,
        // rows are inset at the page background.
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = { Text(stringResource(R.string.settings_inbox_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.icon_back))
                    }
                }
            )
        }
    ) { padding ->
        ProvideSettingsSearchJump(scrollState) {
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = SettingsLayout.SCREEN_PADDING)
        ) {
            Spacer(Modifier.height(SettingsLayout.TOP_GAP))

            SettingsSectionHeader(stringResource(R.string.settings_section_chat_appearance))
            SearchableSettingsCard(0) {
                SettingsRow(
                    position = RowPosition.FIRST,
                    title = stringResource(R.string.settings_wallpaper_style_title),
                    subtitle = stringResource(chatWallpaperStyle.labelRes()),
                    onClick = { showWallpaperDialog = true },
                    leadingIcon = Icons.Rounded.Wallpaper,
                    showChevron = true
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_bubble_meta_title),
                    subtitle = stringResource(bubbleMetaDisplay.labelRes()),
                    onClick = { showBubbleMetaDialog = true },
                    leadingIcon = Icons.Rounded.Schedule,
                    showChevron = true
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_delivery_style_title),
                    subtitle = stringResource(deliveryIndicatorStyle.labelRes()),
                    onClick = { showDeliveryStyleDialog = true },
                    leadingIcon = Icons.Rounded.DoneAll,
                    showChevron = true
                )
                SettingsRow(
                    position = RowPosition.LAST,
                    title = stringResource(R.string.settings_pinch_zoom_title),
                    checked = vm.settings.pinchZoomEnabled,
                    onChecked = { vm.settings.pinchZoomEnabled = it },
                    leadingIcon = Icons.Rounded.ZoomIn
                )
            }

            Spacer(Modifier.height(SettingsLayout.GROUP_GAP))
            SettingsSectionHeader(stringResource(R.string.settings_section_sending))
            SearchableSettingsCard(1) {
                SettingsRow(
                    position = RowPosition.FIRST,
                    title = stringResource(R.string.settings_delivery_reports_title),
                    subtitle = stringResource(R.string.settings_delivery_reports_subtitle),
                    checked = deliveryReports,
                    onChecked = {
                        deliveryReports = it
                        vm.settings.deliveryReportsEnabled = it
                    },
                    leadingIcon = Icons.Rounded.MarkChatRead
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_delayed_title),
                    subtitle = stringResource(R.string.settings_delayed_subtitle),
                    checked = delayedSending,
                    onChecked = {
                        delayedSending = it
                        vm.settings.delayedSendingEnabled = it
                    },
                    leadingIcon = Icons.Rounded.Timer
                )
                if (delayedSending) {
                    SettingsRow(
                        position = RowPosition.MIDDLE,
                        title = stringResource(R.string.settings_delay_secs_title),
                        subtitle = stringResource(R.string.settings_delay_with_value, delaySeconds),
                        onClick = { delayDialog = true },
                        leadingIcon = Icons.Rounded.HourglassBottom,
                        showChevron = true
                    )
                }
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_forwarding_title),
                    checked = forwarding,
                    onChecked = { forwarding = it; vm.settings.forwardingEnabled = it },
                    leadingIcon = Icons.Rounded.ForwardToInbox
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_advanced_emoji_button),
                    checked = emojiButton,
                    onChecked = { emojiButton = it; vm.settings.emojiButtonEnabled = it },
                    leadingIcon = Icons.Rounded.EmojiEmotions
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_drafts_title),
                    subtitle = stringResource(R.string.settings_drafts_subtitle),
                    checked = drafts,
                    onChecked = { drafts = it; vm.settings.draftsEnabled = it },
                    leadingIcon = Icons.Rounded.Drafts
                )
                SettingsRow(
                    position = RowPosition.LAST,
                    title = stringResource(R.string.settings_sim_indicator),
                    subtitle = stringResource(R.string.settings_sim_indicator_desc),
                    checked = simIndicator,
                    onChecked = { simIndicator = it; vm.settings.showSimIndicator = it },
                    leadingIcon = Icons.Rounded.SimCard
                )
            }

            Spacer(Modifier.height(SettingsLayout.GROUP_GAP))
            SettingsSectionHeader(stringResource(R.string.settings_section_inbox_org))
            SearchableSettingsCard(2) {
                SettingsRow(
                    position = RowPosition.FIRST,
                    title = stringResource(R.string.settings_inbox_rules_title),
                    subtitle = stringResource(R.string.settings_inbox_rules_subtitle),
                    onClick = onOpenRules,
                    leadingIcon = Icons.Rounded.FilterList,
                    showChevron = true
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_calendar_title),
                    subtitle = calendarLabel(
                        vm.settings.calendarChoice,
                        vm.settings.calendarSystem,
                        context
                    ),
                    onClick = { calendarDialog = true },
                    leadingIcon = Icons.Rounded.CalendarMonth,
                    showChevron = true
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_archiving_title),
                    checked = archiving,
                    onChecked = { archiving = it; vm.settings.archivingEnabled = it },
                    leadingIcon = Icons.Rounded.Archive
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_pinned_title),
                    checked = pinned,
                    onChecked = { pinned = it; vm.settings.pinnedEnabled = it; if (!it) vm.unpinAll() },
                    leadingIcon = Icons.Rounded.PushPin
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_swipe_actions_title),
                    trailing = { ChangeAffordance() },
                    onClick = { showSwipeActions = true },
                    leadingIcon = Icons.Rounded.Swipe
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_unread_top_title),
                    checked = unreadAtTop,
                    onChecked = { unreadAtTop = it; vm.settings.unreadAtTopEnabled = it },
                    leadingIcon = Icons.Rounded.MarkEmailUnread
                )
                SettingsRow(
                    position = RowPosition.MIDDLE,
                    title = stringResource(R.string.settings_blocking_title),
                    subtitle = context.getString(
                        R.string.settings_blocked_numbers_count, blockedNumbers.size
                    ),
                    onClick = { showBlocked = true },
                    leadingIcon = Icons.Rounded.Block,
                    showChevron = true
                )
                SettingsRow(
                    position = RowPosition.LAST,
                    title = stringResource(R.string.manual_sync_title),
                    subtitle = if (lastSyncAt > 0L) {
                        val timeText = formatDateTime(
                            lastSyncAt,
                            DateStyle.Day,
                            is24HourFormat(context),
                            com.anindra.messages.data.SettingsStore.calendarSystemOf(context)
                        )
                        context.getString(R.string.manual_sync_last, timeText)
                    } else {
                        stringResource(R.string.manual_sync_never)
                    },
                    onClick = {
                        vm.syncFromSystem()
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.manual_sync_started),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    },
                    leadingIcon = Icons.Rounded.Sync,
                    showChevron = true
                )
            }

            SettingsFooter(stringResource(R.string.settings_inbox_footer))
        }
        }
    }

    if (delayDialog) {
        val cs = MaterialTheme.colorScheme
        val options = listOf(2, 3, 5, 10, 15, 30)
        AlertDialog(
            onDismissRequest = { delayDialog = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(cs.primaryContainer, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HourglassBottom,
                        contentDescription = null,
                        tint = cs.onPrimaryContainer
                    )
                }
            },
            title = { Text(stringResource(R.string.settings_pin_delay)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.settings_choose_delay),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    options.forEach { secs ->
                        val selected = delaySeconds == secs
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) cs.primaryContainer else cs.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = A11y.MIN_TOUCH_DP.dp)
                                .selectable(
                                    selected = selected,
                                    onClick = {
                                        delaySeconds = secs
                                        vm.settings.delaySeconds = secs
                                        delayDialog = false
                                    }
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                RadioButton(selected = selected, onClick = null)
                                Text(
                                    text = stringResource(R.string.settings_delay_with_value, secs),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) cs.onPrimaryContainer else cs.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { delayDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    if (showBlocked) {
        BlockedNumbersDialog(
            blockedNumbers = blockedNumbers,
            onUnblock = vm::unblockNumber,
            onDismiss = { showBlocked = false }
        )
    }

    if (calendarDialog) {
        CalendarPickerDialog(
            choice = vm.settings.calendarChoice,
            onChoose = { vm.settings.calendarChoice = it },
            onDismiss = { calendarDialog = false }
        )
    }

    if (showDeliveryStyleDialog) {
        DeliveryIndicatorPickerDialog(
            current = deliveryIndicatorStyle,
            onPick = { picked ->
                deliveryIndicatorStyle = picked
                vm.settings.deliveryIndicatorStyle = picked
            },
            onDismiss = { showDeliveryStyleDialog = false }
        )
    }

    if (showBubbleMetaDialog) {
        BubbleMetaPickerDialog(
            current = bubbleMetaDisplay,
            onPick = { picked ->
                bubbleMetaDisplay = picked
                vm.settings.bubbleMetaDisplay = picked
            },
            onDismiss = { showBubbleMetaDialog = false }
        )
    }

    if (showWallpaperDialog) {
        ChatWallpaperPickerDialog(
            current = chatWallpaperStyle,
            onPick = { picked ->
                chatWallpaperStyle = picked
                vm.settings.chatWallpaperStyle = picked
            },
            onDismiss = { showWallpaperDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeActionDialog(
    current: SwipeAction,
    onPick: (SwipeAction) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val options = SwipeAction.entries
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(cs.primaryContainer, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Swipe,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // OFF is always offered: it is how a direction gets disabled now
                // that there is no separate master switch.
                options.forEach { option ->
                    val selected = current == option
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) cs.primaryContainer else cs.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = A11y.MIN_TOUCH_DP.dp)
                            // The whole row is the choice, not just the radio, so
                            // tapping the label works.
                            .selectable(
                                selected = selected,
                                onClick = { onPick(option) }
                            )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Text(
                                text = stringResource(option.labelRes()),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) cs.onPrimaryContainer else cs.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) }
        }
    )
}

/** A word — or a sender — the user routes to one of the inbox tabs.
 *
 *  Rules are consulted before the app's own guesses, so "anything from
 *  AD-AMAZON is Spam" means exactly that. Saving or deleting a rule re-files the
 *  threads it matches straight away instead of waiting for their next message.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InboxCategoryRulesScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    scrollState: ScrollState = rememberScrollState()
) {
    BackHandler(onBack = onBack)
    val revision by vm.settings.revision.collectAsState()
    val rules by vm.categoryRules.collectAsState()
    var categories by remember(revision) { mutableStateOf(vm.settings.inboxCategoriesEnabled) }
    val customCategories = remember(revision) { vm.settings.customCategories }
    var adding by remember { mutableStateOf(false) }
    var editingCustomCat by remember { mutableStateOf<CustomCategory?>(null) }
    var creatingCustomCat by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = { Text(stringResource(R.string.settings_inbox_rules_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.icon_back))
                    }
                },
                actions = {
                    IconButton(onClick = { adding = true }) {
                        Icon(Icons.Rounded.Add, stringResource(R.string.inbox_rules_add))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = SettingsLayout.SCREEN_PADDING)
        ) {
            Spacer(Modifier.height(SettingsLayout.TOP_GAP))
            SearchableSettingsCard(0) {
                SettingsRow(
                    position = RowPosition.SINGLE,
                    title = stringResource(R.string.settings_inbox_categories_title),
                    subtitle = stringResource(R.string.settings_inbox_categories_subtitle),
                    checked = categories,
                    onChecked = { on ->
                        categories = on
                        vm.settings.inboxCategoriesEnabled = on
                        if (!on) vm.inboxCategory = null
                    }
                )
            }
            Spacer(Modifier.height(SettingsLayout.GROUP_GAP))
            SettingsSectionHeader(stringResource(R.string.custom_cat_section_title))
            SettingsGroup {
                customCategories.forEach { cat ->
                    SettingsRow(
                        position = RowPosition.FIRST,
                        title = cat.name,
                        subtitle = buildString {
                            val parts = buildList {
                                if (cat.keywords.isNotEmpty()) add(cat.keywords.joinToString(", "))
                                if (cat.senders.isNotEmpty()) add(cat.senders.joinToString(", "))
                            }
                            append(parts.joinToString(" • ").ifBlank {
                                stringResource(R.string.custom_cat_manual_only)
                            })
                        },
                        leadingIcon = customCategoryIcon(cat.iconKey),
                        onClick = { editingCustomCat = cat },
                        trailing = {
                            IconButton(onClick = {
                                if (vm.selectedCustomCategoryId == cat.id) vm.selectedCustomCategoryId = null
                                vm.settings.deleteCustomCategory(cat.id)
                            }) {
                                Icon(Icons.Rounded.Close, stringResource(R.string.access_delete))
                            }
                        }
                    )
                }
                SettingsRow(
                    position = if (customCategories.isEmpty()) RowPosition.SINGLE else RowPosition.LAST,
                    title = stringResource(R.string.custom_cat_create_title),
                    leadingIcon = Icons.Rounded.Add,
                    onClick = { creatingCustomCat = true },
                    showChevron = true
                )
            }
            Spacer(Modifier.height(SettingsLayout.GROUP_GAP))
            // Nothing is drawn until the table has been read once: an empty
            // "no rules yet" under every tab was mistaken for rules going missing.
            val sections = remember(rules) {
                rules?.let { InboxCategoryRules.group(it).entries.toList() }
            }
            sections?.forEachIndexed { index, (category, inTab) ->
                RuleSection(
                    category = category,
                    rules = inTab,
                    onDelete = { vm.deleteCategoryRule(it) }
                )
                // Only between sections: a spacer after the last one stacked
                // with the footer's own gap and left a band above the note.
                if (index != sections.lastIndex) Spacer(Modifier.height(12.dp))
            }
            SettingsFooter(stringResource(R.string.settings_inbox_rules_footer))
        }
    }

    if (creatingCustomCat || editingCustomCat != null) {
        ModalBottomSheet(
            onDismissRequest = { creatingCustomCat = false; editingCustomCat = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            CustomCategoryForm(
                existing = editingCustomCat,
                onCancel = { creatingCustomCat = false; editingCustomCat = null },
                onSave = { saved ->
                    vm.settings.saveCustomCategory(saved)
                    creatingCustomCat = false
                    editingCustomCat = null
                }
            )
        }
    }

    if (adding) {
        ModalBottomSheet(
            onDismissRequest = { adding = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            AddCategoryRuleForm(
                onCancel = { adding = false },
                onAdd = { kind, pattern, category ->
                    vm.addCategoryRule(kind, pattern, category)
                    adding = false
                }
            )
        }
    }
}

/** The new-rule form: how to match at the top, the word in the field, the four
 *  tabs at the bottom — the order the questions are asked in, and the whole form
 *  stays above the keyboard while the word is typed. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddCategoryRuleForm(
    onCancel: () -> Unit,
    onAdd: (RuleKind, String, InboxCategory) -> Unit
) {
    var pattern by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(RuleKind.KEYWORD) }
    var category by remember { mutableStateOf(InboxCategory.SPAM) }
    val formScroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(formScroll)
            .padding(horizontal = 24.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.inbox_rules_add),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onCancel) { Text(stringResource(R.string.chat_cancel)) }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            RuleKind.entries.forEachIndexed { index, candidate ->
                SegmentedButton(
                    selected = kind == candidate,
                    onClick = { kind = candidate },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = RuleKind.entries.size
                    )
                ) {
                    Text(
                        stringResource(
                            if (candidate == RuleKind.KEYWORD) {
                                R.string.inbox_rules_kind_keyword
                            } else {
                                R.string.inbox_rules_kind_sender
                            }
                        )
                    )
                }
            }
        }
        OutlinedTextField(
            value = pattern,
            onValueChange = { pattern = it },
            label = { Text(stringResource(R.string.inbox_rules_pattern_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        SettingsGroup {
            val targets = InboxCategory.RULE_CATEGORIES
            targets.forEachIndexed { index, candidate ->
                SettingsRow(
                    position = when {
                        targets.size == 1 -> RowPosition.SINGLE
                        index == 0 -> RowPosition.FIRST
                        index == targets.lastIndex -> RowPosition.LAST
                        else -> RowPosition.MIDDLE
                    },
                    title = stringResource(candidate.labelRes),
                    onClick = { category = candidate },
                    trailing = {
                        RadioButton(selected = category == candidate, onClick = null)
                    }
                )
            }
        }
        Button(
            onClick = { onAdd(kind, pattern, category) },
            enabled = pattern.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) { Text(stringResource(R.string.action_add)) }
    }
}


/** One tab's rules, drawn as the settings rows every other page uses: the tab
 *  is the first row of its own group and its rules follow, so the page reads
 *  like the rest of the settings instead of a bespoke list. */
@Composable
internal fun RuleSection(
    category: InboxCategory,
    rules: List<CategoryRule>,
    onDelete: (Long) -> Unit
) {
    SettingsGroup {
        SettingsRow(
            position = if (rules.isEmpty()) RowPosition.SINGLE else RowPosition.FIRST,
            title = stringResource(category.labelRes),
            subtitle = if (rules.isEmpty()) stringResource(R.string.inbox_rules_empty) else null
        )
        rules.forEachIndexed { index, rule ->
            SettingsRow(
                position = if (index == rules.lastIndex) RowPosition.LAST else RowPosition.MIDDLE,
                title = rule.pattern,
                subtitle = stringResource(
                    if (rule.kind == RuleKind.KEYWORD) {
                        R.string.inbox_rules_kind_keyword
                    } else {
                        R.string.inbox_rules_kind_sender
                    }
                ),
                trailing = {
                    IconButton(onClick = { onDelete(rule.id) }) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.access_delete))
                    }
                }
            )
        }
    }
}
