package com.anindra.messages.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import com.anindra.messages.ui.theme.LocalReduceMotion
import com.anindra.messages.ui.theme.Motion
import com.anindra.messages.ui.theme.motionSpring
import com.anindra.messages.ui.theme.motionTween
import com.anindra.messages.ui.theme.startChatContainer
import com.anindra.messages.ui.theme.startChatContent
import com.anindra.messages.AppViewModel
import com.anindra.messages.R
import com.anindra.messages.hideUrls
import com.anindra.messages.data.Conversation
import com.anindra.messages.data.ConversationListLayout
import com.anindra.messages.data.InboxCategory
import com.anindra.messages.data.ListStyle
import com.anindra.messages.data.ListTimePosition
import com.anindra.messages.data.StarredMessage
import com.anindra.messages.data.ConversationList
import com.anindra.messages.data.SwipeAction
import com.anindra.messages.data.UnreadHighlightStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ConversationsScreen(
    vm: AppViewModel,
    onOpenConversation: (Long, String) -> Unit,
    onNewChat: () -> Unit,
    onNewGroup: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenSavedMessages: () -> Unit = {},
    onOpenStarredMessages: () -> Unit = {},
    onOpenLockedChats: () -> Unit = {},
    onOpenMessage: (conversationId: Long, messageId: Long, conversationLocked: Boolean) -> Unit = { _, _, _ -> },
    /**
     * The list is composed behind the chat even while the chat is showing, so
     * its Back handler would otherwise answer a bubble's Back (and swallow it)
     * when the chat has handed that decision to the platform (#441).
     */
    backHandled: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val conversations by remember(vm) { vm.conversations }.collectAsState(initial = emptyList())
    val scheduledAll by vm.scheduledMessages().collectAsState(initial = emptyList())
    val scheduledPreview = remember(scheduledAll) {
        scheduledAll
            .sortedBy { it.timestamp }
            .associate { it.conversationId to it.body }
    }
    val contacts by remember(vm) { vm.contacts }.collectAsState(initial = emptyList())
    val workNums = remember(contacts) {
        contacts.filter { it.workProfile }.map { phoneKey(it.number) }.toSet()
    }
    // Recreated on empty→loaded so the list opens at the top (no restored offset, no anchor jump).
    val listState = remember(conversations.isNotEmpty()) { LazyListState(0, 0) }
    // GM behavior: the stringResource(R.string.access_start_chat) pill collapses to an icon-only FAB as soon as
    // the list scrolls away from the top, and re-expands when it returns.
    val fabExpanded = remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }.value
    // Past a screen or two of rows, a shortcut back to the top earns its place.
    val backToTop = remember(listState) {
        derivedStateOf { BackToTop.visible(listState.firstVisibleItemIndex) }
    }.value
    val scope = rememberCoroutineScope()
    var surfacedUnread by remember { mutableStateOf<Map<Long, Int>>(emptyMap()) }
    var userScrolledAway by remember { mutableStateOf(false) }
    var unreadSeeded by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var searchScope by remember { mutableStateOf(SearchScope.All) }
    var showArchived by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val openConversationFromSearch = remember(focusManager, keyboardController, onOpenConversation) {
        SearchFocusRelease(focusManager, keyboardController, onOpenConversation)
    }
    val syncDone by vm.initialSyncDone.collectAsState()
    val syncProgress by vm.initialSyncProgress.collectAsState()
    // live SMS access state (re-checked on resume)
    var readSmsAllowed by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            readSmsAllowed =
                context.checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // Relative list timestamps ("Now", "5 min") must age while the screen is
    // visible; tick every 30s (and immediately on resume) to recompose them.
    var nowTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            nowTick = System.currentTimeMillis()
            while (true) {
                kotlinx.coroutines.delay(30_000L)
                nowTick = System.currentTimeMillis()
            }
        }
    }
    val readSmsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        readSmsAllowed = granted
        if (granted) vm.requeryFromSystem()
    }
    var minSkeletonShown by rememberSaveable {
        mutableStateOf(vm.hasLoadedOnce || vm.settings.firstImportDone)
    }
    // skeleton stays while importing; denied SMS access ends it (panel takes over)
    // "First import done" is persisted, so an update that re-imports (or a
    // migration that rewrites threads) still starts with it true: trusting the
    // flag alone skipped the skeleton and left a blank list on screen while the
    // work ran. A sync in flight keeps the skeleton and its progress bar.
    // The list shows the moment there is anything to show. The skeleton is for
    // an inbox that is still being filled for the first time — not for the
    // background re-sync every launch runs, which used to hold a full inbox
    // behind a skeleton for as long as the import took.
    val loaded = minSkeletonShown &&
        (conversations.isNotEmpty() || !readSmsAllowed || (syncDone && syncProgress == null))
    var sheetConvoId by remember { mutableLongStateOf(-1L) }
    var lockNotifDialogTargetId by remember { mutableLongStateOf(-1L) }
    val sheetConvo = conversations.find { it.id == sheetConvoId }
    // The owner's own picture, behind a long press on the top bar's avatar.
    var ownerSheetOpen by remember { mutableStateOf(false) }
    var showNewChatChoice by remember { mutableStateOf(false) }
    val ownerStore = remember { com.anindra.messages.data.OwnerAvatarStore.forContext(context) }
    val ownerRevision = ownerStore.revision
    val deviceProfilePhoto by produceState<String?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { resolveOwnerPhotoUri(context) }
    }
    val ownerPhoto = remember(ownerRevision) { ownerStore.custom() }
    val ownerAvatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { picked ->
        if (picked != null) {
            ownerStore.set(picked) { context.contentResolver.openInputStream(it) }
        }
        ownerSheetOpen = false
    }
    // #340: long-press starts a multi-conversation selection so several threads
    // can be deleted in one go, like the message-level selection inside a chat.
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val selectionActive = ConversationSelection.isActive(selectedIds)
    var permanentDeleteTarget by remember { mutableStateOf<Conversation?>(null) }
    var trashSwipeTarget by remember { mutableStateOf<Conversation?>(null) }
    // Recompute row-level settings whenever any setting changes (SettingsStore is a
    // singleton, so keying on the object would freeze these at first composition).
    val settingsRevision by vm.settings.revision.collectAsState()
    val customCategories = remember(settingsRevision) { vm.settings.customCategories }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val listStyle = remember(settingsRevision, isDarkTheme) { vm.settings.listStyleFor(isDarkTheme) }
    var showAdvancedSearch by remember { mutableStateOf(false) }
    var assignCategoryConvoIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val leftSwipe = vm.settings.swipeLeftAction != SwipeAction.OFF
    val rightSwipe = vm.settings.swipeRightAction != SwipeAction.OFF
    val rowSettings = remember(settingsRevision) {
        RowSettings(
            pinnedEnabled = vm.settings.pinnedEnabled,
            draftsEnabled = vm.settings.draftsEnabled,
            archivingEnabled = vm.settings.archivingEnabled,
            blockingEnabled = vm.settings.blockingEnabled,
            swipeEnabled = leftSwipe || rightSwipe,
            swipeLeftAction = vm.settings.swipeLeftAction,
            swipeRightAction = vm.settings.swipeRightAction,
            hideLinks = vm.settings.hideLinks
        )
    }

    LaunchedEffect(Unit) {
        if (!minSkeletonShown) {
            kotlinx.coroutines.delay(400)
            minSkeletonShown = true
        }
    }
    LaunchedEffect(loaded) {
        if (loaded && !vm.hasLoadedOnce) vm.hasLoadedOnce = true
    }
    // Only a real scroll gesture counts; idle anchor shifts must not flip this.
    LaunchedEffect(listState) {
        snapshotFlow {
            Triple(
                listState.isScrollInProgress,
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset
            )
        }.collect { (scrolling, index, offset) ->
            if (scrolling) userScrolledAway = !(index == 0 && offset == 0)
        }
    }
    BackHandler(enabled = backHandled && selectionActive) {
        selectedIds = emptySet()
    }
    BackHandler(enabled = backHandled && !selectionActive && searching) {
        searching = false
        query = ""
    }
    BackHandler(enabled = backHandled && !selectionActive && !searching && showArchived) {
        showArchived = false
    }
    // One Back from the inbox closes the app: no "press again to exit", which
    // only ever made the first press look like it did nothing.
    BackHandler(enabled = backHandled && !selectionActive && !searching && !showArchived) {
        (context as? Activity)?.finish()
    }

    // #374: one snackbar, LIFO. Queuing showSnackbar per swipe showed the oldest
    // action's Undo and restored the wrong chat; only the newest entry is shown,
    // and closing the snackbar closes the whole undo window.
    val undoStack = remember { UndoStack<UndoEntry>() }
    val undoRequests = remember { Channel<Unit>(Channel.CONFLATED) }
    val undoLabel = context.getString(R.string.action_undo)
    LaunchedEffect(undoRequests) {
        var showing: Job? = null
        while (true) {
            undoRequests.receive()
            showing?.cancelAndJoin()
            val entry = undoStack.peek() ?: continue
            showing = launch {
                val undo = entry.undo
                val result = snackbarHostState.showSnackbar(
                    message = entry.message,
                    actionLabel = if (undo == null) null else undoLabel,
                    duration = SnackbarDuration.Long
                )
                if (undo != null && result == SnackbarResult.ActionPerformed) {
                    undoStack.pop()
                    undo()
                    // Reveal the next entry so repeated Undo keeps walking back.
                    undoRequests.trySend(Unit)
                } else {
                    undoStack.clear()
                }
            }
        }
    }

    fun showUndo(message: String, undo: () -> Unit) {
        undoStack.push(UndoEntry(message, undo))
        undoRequests.trySend(Unit)
    }

    /** Reports a result that has nothing to undo, so no action button is drawn. */
    fun showNotice(message: String) {
        undoStack.push(UndoEntry(message, null))
        undoRequests.trySend(Unit)
    }

    fun moveToTrash(convo: Conversation) {
        if (vm.settings.permanentDeleteEnabled) {
            if (vm.settings.permanentDeleteWarn) {
                permanentDeleteTarget = convo
            } else {
                vm.deleteConversation(convo.id)
            }
            return
        }
        vm.deleteConversation(convo.id)
        showUndo(context.getString(R.string.convo_moved_to_trash)) { vm.restoreFromTrash(convo.id) }
    }

    fun archiveWithUndo(convo: Conversation) {
        vm.archiveConversation(convo.id)
        showUndo(context.getString(R.string.convo_archived)) { vm.unarchiveConversation(convo.id) }
    }

    fun markReadWithUndo(convo: Conversation) {
        val wasUnread = convo.unreadCount > 0
        if (wasUnread) vm.markRead(convo.id) else vm.markUnread(convo.id)
        showUndo(
            context.getString(if (wasUnread) R.string.convo_marked_read else R.string.convo_marked_unread)
        ) { vm.setRead(convo.id, !wasUnread) }
    }

    fun pinWithUndo(convo: Conversation) {
        val wasPinned = convo.pinned
        if (wasPinned) vm.unpin(convo.id) else vm.togglePin(convo.id)
        showUndo(
            context.getString(if (wasPinned) R.string.convo_unpinned else R.string.convo_pinned)
        ) { vm.setPinned(convo.id, !wasPinned) }
    }

    fun favoriteWithUndo(convo: Conversation) {
        val wasFavorite = convo.isFavorite
        vm.setConversationFavorite(convo.id, !wasFavorite)
        showUndo(
            context.getString(if (wasFavorite) R.string.convo_unfavorited else R.string.convo_favorited)
        ) { vm.setConversationFavorite(convo.id, wasFavorite) }
    }

    fun blockWithUndo(convo: Conversation) {
        vm.blockNumber(convo.address)
        showUndo(context.getString(R.string.convo_blocked)) { vm.unblockNumber(convo.address) }
    }

    val showArchiving = vm.settings.archivingEnabled
    val unreadAtTop = vm.settings.unreadAtTopEnabled

    val resolved = rememberSearchQueryFilters(query, vm.settings.calendarSystem)

    val starredHits by remember(resolved, rowSettings.hideLinks) {
        vm.starredMessages(resolved.text, rowSettings.hideLinks, resolved.messageFilters)
    }.collectAsState(initial = emptyList())

    val messageMatchIds = rememberMessageMatchIds(vm, resolved)

    val displayed = rememberSearchResults(
        conversations, showArchived, resolved, unreadAtTop, rowSettings.hideLinks, messageMatchIds
    )

    // A thread is classified once, when the list first sees it, and stored; the
    // tab only ever filters what is already there.
    LaunchedEffect(conversations) { vm.classifyInboxCategories(conversations) }
    // One Contacts pass for every row, so no avatar runs its own lookup while
    // composing. Keyed on the addresses: a new message must not re-scan.
    val avatarAddresses = remember(conversations) {
        conversations.flatMap { listOf(it.address) + it.members }
    }
    LaunchedEffect(avatarAddresses) { vm.refreshContactPhotos(avatarAddresses) }
    LaunchedEffect(vm.settings.inboxCategoriesEnabled, customCategories) {
        if (!vm.settings.inboxCategoriesEnabled) {
            vm.inboxCategory = null
            vm.selectedCustomCategoryId = null
        } else if (vm.selectedCustomCategoryId != null &&
            customCategories.none { it.id == vm.selectedCustomCategoryId }
        ) {
            vm.selectedCustomCategoryId = null
        }
    }
    val activeCustomCat = customCategories.firstOrNull { it.id == vm.selectedCustomCategoryId }
    val categorized = when {
        activeCustomCat != null -> displayed.filter { activeCustomCat.matches(it) }
        else -> when (val tab = vm.inboxCategory) {
            null -> displayed
            InboxCategory.FAVORITES -> displayed.filter { it.isFavorite }
            else -> displayed.filter { tab.matchesStoredKey(it.category) }
        }
    }
    val categoryUnreadCounts = remember(displayed) {
        buildMap<InboxCategory?, Int> {
            put(null, displayed.count { it.unreadCount > 0 })
            put(InboxCategory.FAVORITES, displayed.count { it.isFavorite && it.unreadCount > 0 })
            for (cat in InboxCategory.RULE_CATEGORIES) {
                put(cat, displayed.count { cat.matchesStoredKey(it.category) && it.unreadCount > 0 })
            }
        }
    }
    // The conversation-list scopes narrow `displayed`; Starred swaps the list
    // for message rows entirely (see the list branch below). Contacts looks at
    // who the chat is with, Messages at what was said. A `from:` filter has
    // already narrowed `displayed` itself, so the scopes only add their own
    // rule on top of it.
    val scoped = when {
        !searching -> categorized
        searchScope == SearchScope.Unread -> displayed.filter { it.unreadCount > 0 }
        searchScope == SearchScope.Contacts -> displayed.filter {
            it.name.contains(resolved.text, ignoreCase = true) ||
                it.address.contains(resolved.text, ignoreCase = true) ||
                it.display.contains(resolved.text, ignoreCase = true)
        }
        searchScope == SearchScope.Messages -> displayed.filter {
            val snippet = if (rowSettings.hideLinks) hideUrls(it.snippet) else it.snippet
            snippet.contains(resolved.text, ignoreCase = true) || it.id in messageMatchIds
        }
        else -> displayed
    }

    // Reveal a new unread only while the user is still at the top.
    LaunchedEffect(displayed) {
        if (showArchived || query.isNotBlank()) {
            surfacedUnread = displayed.associate { it.id to it.unreadCount }
            unreadSeeded = true
            return@LaunchedEffect
        }
        // Seed on the first real emission; the empty one is just the initial query.
        if (displayed.isEmpty()) return@LaunchedEffect
        val prev = surfacedUnread
        val increased = ConversationList.newlyUnread(displayed, prev)
        surfacedUnread = displayed.associate { it.id to it.unreadCount }
        if (unreadSeeded && increased != null && !userScrolledAway) {
            val idx = displayed.indexOfFirst { it.id == increased.id }
            if (idx >= 0) listState.scrollToItem(idx)
        }
        unreadSeeded = true
    }

    fun toggleSelection(convo: Conversation) {
        selectedIds = ConversationSelection.toggle(selectedIds, convo.id)
    }

    /** The batch follows the permanent-delete setting like any other delete, so
     *  it may only offer an Undo when it really went to Trash (#610). */
    fun trashSelection() {
        val ids = ConversationSelection.trashTargets(selectedIds, displayed.map { it.id })
        if (ids.isEmpty()) return
        selectedIds = emptySet()
        ids.forEach { vm.deleteConversation(it) }
        if (BulkDelete.undoable(vm.settings.permanentDeleteEnabled)) {
            showUndo(context.getString(R.string.convo_moved_to_trash_count, ids.size)) {
                ids.forEach { vm.restoreFromTrash(it) }
            }
        } else {
            showNotice(context.getString(R.string.convo_deleted_count, ids.size))
        }
    }

    fun archiveSelection() {
        val ids = ConversationSelection.trashTargets(selectedIds, displayed.map { it.id })
        if (ids.isEmpty()) return
        selectedIds = emptySet()
        ids.forEach { vm.archiveConversation(it) }
        showUndo(context.getString(R.string.convo_archived_count, ids.size)) {
            ids.forEach { vm.unarchiveConversation(it) }
        }
    }

    // A search, an archive-view switch or a delete can remove rows from under
    // the selection; the bar must only ever count rows that exist on screen.
    LaunchedEffect(displayed) {
        if (selectionActive) {
            selectedIds = ConversationSelection.prune(selectedIds, displayed.map { it.id })
        }
    }

    val revealAtPx = with(LocalDensity.current) { 72.dp.toPx() }
    // A downward drag the list has nothing left to consume means it is already
    // at the top: that is the pull that reveals the tabs.
    val pullToReveal = remember(vm, revealAtPx, vm.settings.inboxCategoriesEnabled) {
        object : NestedScrollConnection {
            private var pulled = 0f
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source != NestedScrollSource.UserInput || vm.inboxCategoriesRevealed ||
                    !vm.settings.inboxCategoriesEnabled
                ) {
                    return Offset.Zero
                }
                if (available.y <= 0f) {
                    pulled = 0f
                    return Offset.Zero
                }
                pulled += available.y
                if (pulled >= revealAtPx) {
                    pulled = 0f
                    vm.inboxCategoriesRevealed = true
                }
                return Offset.Zero
            }
        }
    }

    CompositionLocalProvider(LocalListStyle provides listStyle) {
    Box(Modifier.fillMaxSize()) {
    val pageBgColor = listStyle.pageBgArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.background
    val pageBgEndColor = listStyle.pageBgEndArgb?.let { Color(it) }
    Scaffold(
        containerColor = if (pageBgEndColor != null) Color.Transparent else pageBgColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!showArchived) {
                StartChatFab(expanded = fabExpanded, onClick = { showNewChatChoice = true })
            }
        }
    ) { padding ->
        val cs = MaterialTheme.colorScheme
        Column(
            Modifier
                .then(
                    if (pageBgEndColor != null) {
                        Modifier.background(Brush.verticalGradient(listOf(pageBgColor, pageBgEndColor)))
                    } else Modifier
                )
                .padding(padding)
                .fillMaxSize()
                .nestedScroll(pullToReveal)
                .drawBehind {
                    val isAmoled = cs.background == Color.Black
                    val isLight = cs.background.luminance() > 0.5f
                    if (!isAmoled && listStyle.pageBgArgb == null && listStyle.pageBgEndArgb == null) {
                        val headerAlpha = if (isLight) 0.38f else 0.16f
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    cs.primaryContainer.copy(alpha = headerAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.85f, 0f),
                                radius = size.width * 0.80f
                            )
                        )
                    }
                }
        ) {

            if (selectionActive) {
                ConversationSelectionBar(
                    selectedCount = selectedIds.size,
                    archivingEnabled = rowSettings.archivingEnabled,
                    onClear = { selectedIds = emptySet() },
                    onDelete = { trashSelection() },
                    onArchive = { archiveSelection() },
                    onSelectAll = {
                        selectedIds = ConversationSelection.selectAll(displayed.map { it.id })
                    },
                    onAssignCategory = { assignCategoryConvoIds = selectedIds }
                )
            } else {
            val headerBg = listStyle.headerBgArgb?.let { Color(it) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (headerBg != null) Modifier.background(headerBg) else Modifier)
                    .height(ConversationHeader.HEIGHT)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (searching) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = listStyle.searchBgArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 4.dp)
                        ) {
                            IconButton(onClick = { searching = false; query = "" }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.icon_close_search))
                            }
                            val focusRequester = remember { FocusRequester() }
                            LaunchedEffect(Unit) { focusRequester.requestFocus() }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp)
                                    .focusRequester(focusRequester),
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.CenterStart,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (query.isEmpty()) {
                                            Text(
                                                text = stringResource(R.string.conversations_search),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.testTag("search_clear_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.search_advanced_clear)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (showArchived) {
                        IconButton(onClick = { showArchived = false }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.icon_back_to_inbox))
                        }
                        Text(
                            stringResource(R.string.conversations_archived),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Text(
                            stringResource(R.string.conversations_messages),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        val starHaptics = LocalHapticFeedback.current
                        val starredLabel = stringResource(R.string.starred_messages_title)
                        val lockedChatsLabel = stringResource(R.string.locked_chats_title)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .combinedClickable(
                                    onClick = onOpenStarredMessages,
                                    onLongClickLabel = lockedChatsLabel,
                                    onLongClick = {
                                        starHaptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        verifyForAppLockChange(context) { verdict ->
                                            when (verdict) {
                                                AppLockVerdict.Verified -> onOpenLockedChats()
                                                AppLockVerdict.NoScreenLock -> Toast.makeText(
                                                    context,
                                                    context.getString(R.string.lock_setup_needed),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                AppLockVerdict.Rejected -> Unit
                                            }
                                        }
                                    }
                                )
                                .semantics { contentDescription = starredLabel }
                                .testTag("starred_messages_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.StarBorder,
                                contentDescription = null
                            )
                        }
                        IconButton(onClick = { searching = true }) {
                            Icon(Icons.Outlined.Search, stringResource(R.string.icon_search))
                        }
                        var topMenuOpen by remember { mutableStateOf(false) }
                        Box {
                            IconButton(
                                onClick = { topMenuOpen = true },
                                modifier = Modifier.testTag("inbox_more_button")
                            ) {
                                Icon(Icons.Rounded.MoreVert, stringResource(R.string.icon_more_options))
                            }
                            DropdownMenu(
                                expanded = topMenuOpen,
                                onDismissRequest = { topMenuOpen = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.saved_messages_title)) },
                                    leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                                    onClick = {
                                        topMenuOpen = false
                                        onOpenSavedMessages()
                                    },
                                    modifier = Modifier.testTag("saved_messages_button")
                                )
                                if (showArchiving) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.conversations_archived)) },
                                        leadingIcon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                                        onClick = {
                                            topMenuOpen = false
                                            showArchived = true
                                        },
                                        modifier = Modifier.testTag("archived_messages_button")
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.manual_sync_title)) },
                                    leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                                    onClick = {
                                        topMenuOpen = false
                                        vm.syncFromSystem()
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.manual_sync_started),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.testTag("manual_sync_button")
                                )
                            }
                        }
                        val haptics = LocalHapticFeedback.current
                        val ownerLabel = stringResource(R.string.owner_avatar_title)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .combinedClickable(
                                    onClick = onOpenSettings,
                                    onLongClickLabel = ownerLabel,
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        ownerSheetOpen = true
                                    }
                                )
                                .semantics { contentDescription = ownerLabel },
                            contentAlignment = Alignment.Center
                        ) {
                            OwnerAvatar(
                                size = 32.dp,
                                backgroundColor = MaterialTheme.colorScheme.primary,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
            }

            if (!selectionActive && !searching && !showArchived) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DeveloperCreditPill()
                }
            }

            // Part of the same frame as the header swap on purpose: growing it
            // in afterwards moved the whole list a second time, which read as
            // the screen jumping twice on the way into search.
            if (searching) {
                SearchScopeChips(
                    selected = searchScope,
                    onSelect = { searchScope = it }
                )
                // What the query was understood to filter by, removable with a
                // tap; a plain query draws nothing here.
                SearchFilterChips(
                    resolved = resolved,
                    onRemove = { kind -> query = resolved.parsed.without(kind) },
                    onOpenFilters = { showAdvancedSearch = true }
                )
            }

            // Hidden until the list is pulled down: the tabs are a thing you
            // ask for, and the state lives in the view model, so it survives a
            // trip to a chat or settings and is gone after a restart.
            AnimatedVisibility(
                visible = vm.settings.inboxCategoriesEnabled &&
                    vm.inboxCategoriesRevealed && !searching && !showArchived,
                enter = if (reduceMotion) fadeIn(snap())
                else fadeIn(motionTween(false, Motion.DURATION_SHORT4)) +
                    expandVertically(
                        animationSpec = motionSpring(false),
                        expandFrom = Alignment.Top
                    ),
                exit = if (reduceMotion) fadeOut(snap())
                else fadeOut(motionTween(false, Motion.DURATION_SHORT4)) +
                    shrinkVertically(
                        animationSpec = motionSpring(false),
                        shrinkTowards = Alignment.Top
                    )
            ) {
                Column {
                    InboxCategoryChips(
                        selected = if (activeCustomCat != null) null else vm.inboxCategory,
                        highlightAll = activeCustomCat == null && vm.inboxCategory == null,
                        onSelect = {
                            vm.selectedCustomCategoryId = null
                            vm.inboxCategory = it
                        },
                        unreadCounts = categoryUnreadCounts,
                        onDismiss = {
                            vm.inboxCategory = null
                            vm.selectedCustomCategoryId = null
                            vm.inboxCategoriesRevealed = false
                        }
                    )
                    if (customCategories.isNotEmpty()) {
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .testTag("custom_categories_row")
                        ) {
                            items(customCategories, key = { it.id }) { cat ->
                                val isSel = vm.selectedCustomCategoryId == cat.id
                                val unread = displayed.count { cat.matches(it) && it.unreadCount > 0 }
                                InboxCategoryChip(
                                    label = cat.name,
                                    selected = isSel,
                                    onClick = {
                                        if (isSel) {
                                            vm.selectedCustomCategoryId = null
                                        } else {
                                            vm.inboxCategory = null
                                            vm.selectedCustomCategoryId = cat.id
                                        }
                                    },
                                    icon = customCategoryIcon(cat.iconKey),
                                    unreadCount = unread,
                                    fillWidth = false,
                                    modifier = Modifier.testTag("custom_tab_${cat.id}")
                                )
                            }
                        }
                    }
                }
            }

            syncProgress?.let { progress ->
                LinearWavyProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = context.getString(R.string.access_loading_messages) },
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }

            // Swapped, not cross-faded: this surface holds the whole list, and
            // fading it draws every row twice at partial alpha — which reads as
            // the list blinking when the skeleton is replaced or a chat is
            // closed back into it.
            if (!loaded) {
                ProvideShimmer {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(8, key = { "skeleton_$it" }) { SkeletonConversationRow() }
                        item(key = "spacer") { Spacer(Modifier.height(96.dp)) }
                    }
                }
            } else if (!readSmsAllowed && conversations.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    OwnerAvatar(
                        size = 72.dp,
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        stringResource(R.string.conversations_allow_sms_access),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.conversations_sms_permission),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { readSmsPermissionLauncher.launch(Manifest.permission.READ_SMS) }) {
                        Text(stringResource(R.string.conversations_allow_access))
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { vm.requeryFromSystem() }) {
                        Text(stringResource(R.string.conversations_retry_loading))
                    }
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    }) {
                        Text(stringResource(R.string.conversations_open_settings))
                    }
                }
            } else {
                if (searching && searchScope == SearchScope.Starred) {
                    if (starredHits.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                stringResource(R.string.starred_empty),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.starred_empty_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                            items(starredHits, key = { "star_${it.messageId}" }) { hit ->
                                StarredHitRow(
                                    hit = hit,
                                    now = nowTick,
                                    onClick = {
                                        focusManager.clearFocus(force = true)
                                        keyboardController?.hide()
                                        onOpenMessage(hit.conversationId, hit.messageId, hit.conversationLocked)
                                    }
                                )
                            }
                            item(key = "spacer") { Spacer(Modifier.height(96.dp)) }
                        }
                    }
                } else CompositionLocalProvider(
                    LocalNowTick provides nowTick,
                    LocalScheduledPreview provides scheduledPreview,
                    LocalAutoDeleteConvoIds provides remember(settingsRevision) {
                        vm.settings.activeChatAutoDeleteConfigs().keys
                    }
                ) {
                    if (searching && scoped.isEmpty() &&
                        searchScope != SearchScope.Starred
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                stringResource(
                                    if (searchScope == SearchScope.Unread) {
                                        R.string.search_scope_unread_empty
                                    } else {
                                        R.string.search_scope_no_results
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (!searching && !showArchived && vm.inboxCategory != null &&
                        scoped.isEmpty() && displayed.isNotEmpty()
                    ) {
                        InboxCategoryEmptyState(
                            category = vm.inboxCategory!!,
                            modifier = Modifier.weight(1f)
                        )
                    } else
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = if (
                            listStyle.layout == ConversationListLayout.CARDS ||
                            listStyle.layout == ConversationListLayout.GLASS
                        ) Arrangement.spacedBy(listStyle.cardSpacingDp.dp) else Arrangement.Top
                    ) {
                        itemsIndexed(scoped, key = { _, convo -> convo.id }) { index, convo ->
                            Column {
                                SwipeableConversationItem(
                                    context,
                                    modifier = Modifier
                                        .spreadRow(index)
                                        .animateItem(
                                        fadeInSpec = motionTween(
                                            reduceMotion = reduceMotion,
                                            durationMs = Motion.DURATION_SHORT4
                                        ),
                                        placementSpec = motionSpring(reduceMotion),
                                        fadeOutSpec = motionTween(
                                            reduceMotion = reduceMotion,
                                            durationMs = Motion.DURATION_SHORT4
                                        )
                                    ),
                                    settings = rowSettings,
                                    swipeEnabled = rowSettings.swipeEnabled && !showArchived && !selectionActive,
                                    convo = convo,
                                    workProfile = workNums.contains(phoneKey(convo.address)),
                                    showArchived = showArchived,
                                    selected = convo.id in selectedIds,
                                    selectionMode = selectionActive,
                                    onClick = {
                                        if (selectionActive) {
                                            toggleSelection(convo)
                                        } else {
                                            openConversationFromSearch(
                                                convo.id,
                                                if (searching) ConversationList.handoffQuery(convo, query) else ""
                                            )
                                        }
                                    },
                                    onDelete = {
                                        if (vm.settings.permanentDeleteEnabled) moveToTrash(convo)
                                        else trashSwipeTarget = convo
                                    },
                                    onArchive = { archiveWithUndo(convo) },
                                    onToggleRead = { markReadWithUndo(convo) },
                                    onTogglePin = { pinWithUndo(convo) },
                                    onBlock = { blockWithUndo(convo) },
                                    onLongClick = { sheetConvoId = convo.id }
                                )
                                if (listStyle.showDividers &&
                                    index < scoped.lastIndex &&
                                    (listStyle.layout == ConversationListLayout.CLASSIC || listStyle.layout == ConversationListLayout.COMPACT)
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = if (listStyle.showAvatars) 72.dp else 16.dp),
                                        thickness = 0.5.dp,
                                        color = listStyle.dividerArgb?.let { Color(it) }
                                            ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )
                                }
                            }
                        }
                        item(key = "spacer") { Spacer(Modifier.height(96.dp)) }
                    }
                }
            }
        }
    }

    // Middle of the bottom edge, over the list: the FAB slot would place it at
    // the end and pad it, which is not the middle of the screen.
    AnimatedVisibility(
        visible = backToTop && !showArchived,
        enter = BackToTop.enter(reduceMotion),
        exit = BackToTop.exit(reduceMotion),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = 24.dp)
    ) {
        BackToTopFab(onClick = { scope.launch { listState.animateScrollToItem(0) } })
    }
    }

    if (ownerSheetOpen) {
        OwnerProfileSheet(onDismiss = { ownerSheetOpen = false }) {
            OwnerProfileSheetContent(
                preview = com.anindra.messages.data.OwnerAvatarStore.resolve(
                    custom = ownerPhoto,
                    deviceProfile = deviceProfilePhoto,
                ),
                hasCustom = ownerPhoto != null,
                onAdd = {
                    ownerAvatarPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onRemove = {
                    ownerStore.clear()
                    ownerSheetOpen = false
                },
            )
        }
    }

    if (sheetConvo != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { sheetConvoId = -1L },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = if (sheetConvo.name == sheetConvo.address) BidiText.ltr(sheetConvo.display) else sheetConvo.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                if (showArchived) {
                    SheetActionRow(Icons.Rounded.Archive, stringResource(R.string.sheet_unarchive), MaterialTheme.colorScheme.primary) {
                        sheetConvoId = -1L; vm.unarchiveConversation(sheetConvo.id)
                    }
                } else {
                    SheetActionRow(
                        if (sheetConvo.isFavorite) Icons.Rounded.FavoriteBorder else Icons.Rounded.Favorite,
                        stringResource(
                            if (sheetConvo.isFavorite) R.string.sheet_unfavorite else R.string.sheet_favorite
                        ),
                        MaterialTheme.colorScheme.primary
                    ) {
                        val target = sheetConvo
                        sheetConvoId = -1L
                        favoriteWithUndo(target)
                    }
                    if (rowSettings.pinnedEnabled) {
                        SheetActionRow(
                            Icons.Rounded.PushPin,
                            if (sheetConvo.pinned) stringResource(R.string.sheet_unpin) else stringResource(R.string.sheet_pin),
                            MaterialTheme.colorScheme.primary
                        ) { sheetConvoId = -1L; vm.togglePin(sheetConvo.id) }
                    }
                    if (rowSettings.archivingEnabled) {
                        SheetActionRow(Icons.Rounded.Archive, stringResource(R.string.sheet_archive), MaterialTheme.colorScheme.primary) {
                            sheetConvoId = -1L; archiveWithUndo(sheetConvo)
                        }
                    }
                    val isMuted = com.anindra.messages.data.MuteDuration.isMuted(sheetConvo.mutedUntil)
                    SheetActionRow(
                        if (isMuted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        stringResource(if (isMuted) R.string.mute_off else R.string.mute_always),
                        MaterialTheme.colorScheme.primary
                    ) {
                        val target = sheetConvo
                        sheetConvoId = -1L
                        vm.setConversationMutedUntil(
                            target.id,
                            if (isMuted) 0L else com.anindra.messages.data.MuteDuration.ALWAYS.mutedUntil(System.currentTimeMillis())
                        )
                    }
                    SheetActionRow(
                        if (sheetConvo.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        stringResource(if (sheetConvo.isLocked) R.string.chat_lock_off else R.string.chat_lock_on),
                        MaterialTheme.colorScheme.primary
                    ) {
                        val target = sheetConvo
                        sheetConvoId = -1L
                        val nextLocked = !target.isLocked
                        verifyForAppLockChange(context) { verdict ->
                            when (verdict) {
                                AppLockVerdict.Verified -> {
                                    vm.setConversationLocked(target.id, nextLocked)
                                    if (nextLocked) {
                                        lockNotifDialogTargetId = target.id
                                    }
                                }
                                AppLockVerdict.NoScreenLock -> Toast.makeText(
                                    context,
                                    context.getString(R.string.lock_setup_needed),
                                    Toast.LENGTH_LONG
                                ).show()
                                AppLockVerdict.Rejected -> Unit
                            }
                        }
                    }
                    SheetActionRow(
                        Icons.Rounded.Label,
                        stringResource(R.string.custom_cat_assign_title),
                        MaterialTheme.colorScheme.primary
                    ) {
                        assignCategoryConvoIds = setOf(sheetConvo.id)
                        sheetConvoId = -1L
                    }
                    SheetActionRow(
                        Icons.Rounded.SelectAll,
                        stringResource(R.string.sheet_multi_select),
                        MaterialTheme.colorScheme.primary
                    ) {
                        sheetConvoId = -1L
                        selectedIds = setOf(sheetConvo.id)
                    }
                    SheetActionRow(Icons.Rounded.Delete, stringResource(R.string.sheet_delete), MaterialTheme.colorScheme.error) {
                        sheetConvoId = -1L; moveToTrash(sheetConvo)
                    }
                    if (rowSettings.blockingEnabled) {
                        SheetActionRow(Icons.Rounded.Block, stringResource(R.string.sheet_block), MaterialTheme.colorScheme.error) {
                            sheetConvoId = -1L; vm.blockNumber(sheetConvo.address)
                        }
                    }
                }
            }
        }
    }

    if (showAdvancedSearch) {
        AdvancedSearchDialog(
            initial = resolved.parsed.filters,
            onApply = { built ->
                query = built
                showAdvancedSearch = false
            },
            onDismiss = { showAdvancedSearch = false }
        )
    }

    if (assignCategoryConvoIds.isNotEmpty()) {
        AssignCustomCategoryDialog(
            conversationIds = assignCategoryConvoIds,
            categories = customCategories,
            onToggle = { catId -> vm.settings.toggleConversationsInCustomCategory(catId, assignCategoryConvoIds) },
            onCreateCategory = { created -> vm.settings.saveCustomCategory(created) },
            onDismiss = { assignCategoryConvoIds = emptySet() }
        )
    }

    permanentDeleteTarget?.let { convo ->
        PermanentDeleteConfirmDialog(
            onConfirm = { dontShowAgain ->
                if (dontShowAgain) vm.settings.permanentDeleteWarn = false
                permanentDeleteTarget = null
                vm.deleteConversation(convo.id)
            },
            onDismiss = { permanentDeleteTarget = null }
        )
    }

    trashSwipeTarget?.let { convo ->
        TrashConversationConfirmDialog(
            onConfirm = {
                trashSwipeTarget = null
                moveToTrash(convo)
            },
            onDismiss = { trashSwipeTarget = null }
        )
    }

    if (lockNotifDialogTargetId > 0L) {
        val targetId = lockNotifDialogTargetId
        NotificationDisplayModeDialog(
            title = stringResource(R.string.notif_display_mode_dialog_chat_title),
            selected = null,
            allowDefaultOption = false,
            mandatory = true,
            appDefaultMode = vm.settings.notificationDisplayMode,
            onSelect = { mode ->
                vm.settings.setNotificationDisplayModeFor(targetId, mode)
                lockNotifDialogTargetId = -1L
                showNotice(context.getString(R.string.chat_locked_access_hint))
            },
            onDismiss = {}
        )
    }

    if (showNewChatChoice) {
        NewChatChoiceSheet(
            onSingleChat = {
                showNewChatChoice = false
                onNewChat()
            },
            onGroupMessage = {
                showNewChatChoice = false
                onNewGroup()
            },
            onDismiss = { showNewChatChoice = false }
        )
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NewChatChoiceSheet(
    onSingleChat: () -> Unit,
    onGroupMessage: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = cs.surfaceContainerHigh,
        modifier = Modifier.testTag("new_chat_choice_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.new_chat_choice_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            NewChatChoiceOption(
                icon = Icons.Rounded.Person,
                title = stringResource(R.string.new_chat_choice_single),
                subtitle = stringResource(R.string.new_chat_choice_single_subtitle),
                containerColor = cs.primaryContainer,
                iconTint = cs.onPrimaryContainer,
                testTag = "new_chat_choice_single",
                onClick = onSingleChat
            )
            NewChatChoiceOption(
                icon = Icons.Rounded.Group,
                title = stringResource(R.string.new_chat_choice_group),
                subtitle = stringResource(R.string.new_chat_choice_group_subtitle),
                containerColor = cs.secondaryContainer,
                iconTint = cs.onSecondaryContainer,
                testTag = "new_chat_choice_group",
                onClick = onGroupMessage
            )
        }
    }
}

@Composable
private fun NewChatChoiceOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun SwipeableConversationItem(
    context: android.content.Context,
    settings: RowSettings,
    swipeEnabled: Boolean,
    convo: Conversation,
    workProfile: Boolean,
    showArchived: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit = {},
    onToggleRead: () -> Unit = {},
    onTogglePin: () -> Unit = {},
    onBlock: () -> Unit = {},
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
    selectionMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (swipeEnabled) {
        SwipeConversationItem(context, settings, convo, workProfile, onClick, onDelete, onArchive, onToggleRead, onTogglePin, onBlock, onLongClick, modifier, selected, selectionMode)
    } else {
        ConversationRow(
            modifier = modifier,
            context = context,
            settings = settings,
            convo = convo,
            workProfile = workProfile,
            showArchived = showArchived,
            onClick = onClick,
            onDelete = onDelete,
            onArchive = onArchive,
            onLongClick = onLongClick,
            selected = selected,
            selectionMode = selectionMode
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeConversationItem(
    context: android.content.Context,
    settings: RowSettings,
    convo: Conversation,
    workProfile: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit,
    onToggleRead: () -> Unit,
    onTogglePin: () -> Unit,
    onBlock: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    selectionMode: Boolean = false
) {
    var dismissStateRef: SwipeToDismissBoxState? = null
    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { total -> total * SettingsLayout.SWIPE_COMMIT_FRACTION },
        confirmValueChange = { value ->
            value == SwipeToDismissBoxValue.Settled ||
                    (dismissStateRef?.progress ?: 0f) >= SettingsLayout.SWIPE_COMMIT_FRACTION
        }
    )
    dismissStateRef = dismissState
    // Compose's settle values follow the layout's start/end edges, so in RTL
    // StartToEnd is a leftward drag. The configured actions are physical.
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val action = dragSwipeAction(
                direction, settings.swipeLeftAction, settings.swipeRightAction
            )
            val revealed = dragRevealedSide(direction)
            val iconAtPhysicalLeft = revealed == RevealSide.LEFT

            val bgColor by animateColorAsState(
                targetValue = action.background(),
                animationSpec = motionTween(
                    reduceMotion = LocalReduceMotion.current,
                    durationMs = Motion.DURATION_SHORT4
                ),
                label = stringResource(R.string.access_swipe_background)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .padding(horizontal = SettingsLayout.SWIPE_ICON_INSET),
                // Compose's CenterStart/CenterEnd are logical, so the physical
                // side the drag uncovered has to be translated back (#408).
                contentAlignment = when {
                    iconAtPhysicalLeft && isRtl -> Alignment.CenterEnd
                    iconAtPhysicalLeft -> Alignment.CenterStart
                    isRtl -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }
            ) {
                if (action != SwipeAction.OFF) {
                    Icon(
                        imageVector = action.icon(unread = convo.unreadCount > 0),
                        contentDescription = stringResource(action.a11yLabelRes(convo.unreadCount > 0)),
                        tint = action.iconTint()
                    )
                }
            }
        },
        // A direction set to OFF must not be swipeable at all, not just inert.
        enableDismissFromStartToEnd = swipeActionFor(
            travelsRight = SwipeToDismissBoxValue.StartToEnd.travelsRight(isRtl),
            settings.swipeLeftAction, settings.swipeRightAction
        ) != SwipeAction.OFF,
        enableDismissFromEndToStart = swipeActionFor(
            travelsRight = SwipeToDismissBoxValue.EndToStart.travelsRight(isRtl),
            settings.swipeLeftAction, settings.swipeRightAction
        ) != SwipeAction.OFF
    ) {
        ConversationRow(
            context = context,
            settings = settings,
            convo = convo,
            workProfile = workProfile,
            showArchived = false,
            onClick = onClick,
            onDelete = onDelete,
            onArchive = onArchive,
            onLongClick = onLongClick,
            selected = selected,
            selectionMode = selectionMode
        )
    }

    LaunchedEffect(dismissState.currentValue) {
        when (settledSwipeAction(
            dismissState.currentValue, isRtl,
            settings.swipeLeftAction, settings.swipeRightAction
        )) {
            SwipeAction.ARCHIVE -> onArchive()
            SwipeAction.DELETE -> onDelete()
            SwipeAction.MARK_READ_UNREAD -> onToggleRead()
            SwipeAction.PIN -> onTogglePin()
            SwipeAction.BLOCK -> onBlock()
            SwipeAction.OFF -> {}
        }
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
}

@Composable
private fun SwipeAction.background() = when (this) {
    SwipeAction.ARCHIVE -> MaterialTheme.colorScheme.secondaryContainer
    SwipeAction.DELETE -> MaterialTheme.colorScheme.error
    SwipeAction.MARK_READ_UNREAD -> MaterialTheme.colorScheme.primary
    SwipeAction.PIN -> MaterialTheme.colorScheme.tertiaryContainer
    SwipeAction.BLOCK -> MaterialTheme.colorScheme.errorContainer
    SwipeAction.OFF -> Color.Transparent
}

@Composable
private fun SwipeAction.iconTint() = when (this) {
    SwipeAction.ARCHIVE -> MaterialTheme.colorScheme.onSecondaryContainer
    SwipeAction.DELETE -> MaterialTheme.colorScheme.onError
    SwipeAction.MARK_READ_UNREAD -> MaterialTheme.colorScheme.onPrimary
    SwipeAction.PIN -> MaterialTheme.colorScheme.onTertiaryContainer
    SwipeAction.BLOCK -> MaterialTheme.colorScheme.onErrorContainer
    SwipeAction.OFF -> Color.Transparent
}

private fun SwipeAction.icon(unread: Boolean): ImageVector = when (this) {
    SwipeAction.ARCHIVE -> Icons.Rounded.Archive
    SwipeAction.DELETE -> Icons.Rounded.Delete
    // Flips with the row so the icon always says what will happen.
    SwipeAction.MARK_READ_UNREAD ->
        if (unread) Icons.Rounded.MarkEmailUnread else Icons.Rounded.MarkEmailRead
    SwipeAction.PIN -> Icons.Rounded.PushPin
    SwipeAction.BLOCK -> Icons.Rounded.Block
    SwipeAction.OFF -> Icons.Rounded.Archive
}

/**
 * A mock conversation row showing what a swipe in [direction] will look like.
 * Shares [background], [icon] and [iconTint] with the real gesture, so the
 * preview cannot drift from the behaviour it advertises.
 */
@Composable
fun SwipeActionPreview(direction: SwipeDirection, action: SwipeAction) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // The gesture is physical: a leftward finger slides the row left and
    // uncovers its right edge in every layout direction. Logical Start/End
    // placement mirrored this preview in RTL, so it advertised the block on the
    // side the real swipe would *not* reveal, and the action read as swapped.
    val side = direction.revealedSide()
    val blockOnPhysicalRight = side == RevealSide.RIGHT
    // A logical start in this layout: the first child of the Row.
    val blockFirstInRow = blockOnPhysicalRight == isRtl
    val shape = RoundedCornerShape(SettingsLayout.PREVIEW_RADIUS)
    val radius = SettingsLayout.PREVIEW_RADIUS
    // Round only the corners on the physical edge the block hugs.
    val roundStart = blockOnPhysicalRight == isRtl
    val blockShape = if (roundStart) {
        RoundedCornerShape(topStart = radius, bottomStart = radius)
    } else {
        RoundedCornerShape(topEnd = radius, bottomEnd = radius)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(SettingsLayout.PREVIEW_HEIGHT)
            .clip(shape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
    ) {
        if (blockFirstInRow) {
            IconBlock(action, blockShape, onPhysicalRight = blockOnPhysicalRight, isRtl = isRtl)
        }
        // The mock row takes the slack so the colour block always sits flush
        // against the edge the swipe uncovers.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = SettingsLayout.PREVIEW_GAP)
        ) {
            Box(
                Modifier
                    .size(SettingsLayout.PREVIEW_AVATAR)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f))
            )
            Spacer(Modifier.width(SettingsLayout.PREVIEW_GAP))
            Column {
                Box(
                    Modifier
                        .width(128.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .width(96.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        if (!blockFirstInRow) {
            IconBlock(action, blockShape, onPhysicalRight = blockOnPhysicalRight, isRtl = isRtl)
        }
    }
}

/**
 * The revealed colour block with the action's icon. Hidden when there is no
 * action. The icon hugs the row's physical outer edge, matching the real
 * gesture.
 */
@Composable
private fun RowScope.IconBlock(
    action: SwipeAction,
    shape: Shape,
    onPhysicalRight: Boolean,
    isRtl: Boolean
) {
    if (action == SwipeAction.OFF) {
        Spacer(Modifier.width(SettingsLayout.PREVIEW_BLOCK_WIDTH))
        return
    }
    val hugStart = onPhysicalRight == isRtl
    Box(
        modifier = Modifier
            .width(SettingsLayout.PREVIEW_BLOCK_WIDTH)
            .fillMaxHeight()
            .clip(shape)
            .background(action.background()),
        contentAlignment = if (hugStart) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        Icon(
            imageVector = action.icon(unread = false),
            contentDescription = null,
            tint = action.iconTint(),
            modifier = Modifier
                .padding(horizontal = SettingsLayout.SWIPE_ICON_INSET)
                .size(SettingsLayout.SWIPE_ICON_SIZE)
        )
    }
}

/** Spoken label for the action; [unread] picks the read/unread wording. */
fun SwipeAction.labelRes(unread: Boolean = false): Int = when (this) {
    SwipeAction.ARCHIVE -> R.string.access_archive
    // Matches the long-press sheet: this app has no separate trash feature, so
    // the delete action is always labelled "Delete".
    SwipeAction.DELETE -> R.string.sheet_delete
    // Settings name the action, not its current effect on the row, so the
    // summary stays neutral. The swipe background uses a11yLabelRes() instead.
    SwipeAction.MARK_READ_UNREAD -> R.string.swipe_action_mark_read
    SwipeAction.PIN -> R.string.swipe_action_pin
    SwipeAction.BLOCK -> R.string.swipe_action_block
    SwipeAction.OFF -> R.string.swipe_action_off
}

/** Spoken label for a swipe background, which flips with the row's read state. */
fun SwipeAction.a11yLabelRes(unread: Boolean): Int = when (this) {
    SwipeAction.MARK_READ_UNREAD ->
        if (unread) R.string.access_mark_read else R.string.access_mark_unread
    else -> labelRes()
}

internal data class RowSettings(
    val pinnedEnabled: Boolean,
    /** Legacy rows gate on these; the redesigned list treats them as always on. */
    val draftsEnabled: Boolean = true,
    val reverseSwipe: Boolean = false,
    val archivingEnabled: Boolean,
    val blockingEnabled: Boolean,
    val swipeEnabled: Boolean,
    val swipeLeftAction: SwipeAction = SwipeAction.ARCHIVE,
    val swipeRightAction: SwipeAction = SwipeAction.DELETE,
    val hideLinks: Boolean = false
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ConversationRow(
    modifier: Modifier = Modifier,
    context: android.content.Context,
    settings: RowSettings,
    convo: Conversation,
    workProfile: Boolean,
    showArchived: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit = {},
    onArchive: () -> Unit = {},
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
    selectionMode: Boolean = false,
    revealLockedPreview: Boolean = false
) {
    val now = LocalNowTick.current
    val reduceMotion = LocalReduceMotion.current
    val senderLabel = if (com.anindra.messages.data.SavedMessages.isSaved(convo.address)) {
        context.getString(R.string.saved_messages_title)
    } else {
        ContactDetails.listLabel(
            convo.groupTitle, convo.name, convo.address, BidiText.ltr(convo.display)
        )
    }
    val isMuted = com.anindra.messages.data.MuteDuration.isMuted(convo.mutedUntil, now)
    val hideLockedContent = convo.isLocked && !revealLockedPreview
    val hasDraft = !hideLockedContent && settings.draftsEnabled && convo.draft.isNotBlank()
    val scheduledLabel = if (hideLockedContent) null else LocalScheduledPreview.current[convo.id]
    val previewLabel = if (hideLockedContent) {
        context.getString(R.string.chat_locked_preview)
    } else {
        ConversationPreview.text(
            convo,
            settings.hideLinks,
            scheduledLabel,
            context.getString(R.string.chat_draft_prefix),
            context.getString(R.string.chat_scheduled_prefix),
            context.getString(R.string.convo_your_prefix),
            draftsShown = settings.draftsEnabled
        )
    }
    val a11yLabel = A11y.describe(
        senderLabel,
        previewLabel,
        formatListTime(convo.timestamp, now, context),
        if (convo.unreadCount > 0) context.getString(R.string.access_unread, convo.unreadCount) else null,
        if (convo.isFavorite) context.getString(R.string.access_favorite) else null,
        if (convo.pinned && settings.pinnedEnabled) context.getString(R.string.access_pinned) else null,
        if (convo.isLocked) context.getString(R.string.chat_lock_title) else null,
        if (selectionMode && selected) context.getString(R.string.contact_selected) else null
    )
    Box(modifier = modifier.fillMaxWidth()) {
        val cs = MaterialTheme.colorScheme
        val listStyle = LocalListStyle.current
        val isLight = cs.background.luminance() > 0.5f
        val isSelectedRow = selected && selectionMode
        val isPinnedRow = convo.pinned && settings.pinnedEnabled
        val hasUnread = convo.unreadCount > 0
        val isCardLayout = listStyle.layout == ConversationListLayout.CARDS ||
            listStyle.layout == ConversationListLayout.GLASS
        val isCompactLayout = listStyle.layout == ConversationListLayout.COMPACT
        val isGlassLayout = listStyle.layout == ConversationListLayout.GLASS
        val rowAlpha = (listStyle.cardAlphaPercent.coerceIn(60, 100) / 100f)
        val hasCustomBg = listStyle.rowBgArgb != null || listStyle.unreadRowBgArgb != null ||
            listStyle.pinnedRowBgArgb != null || isCardLayout
        val baseRowBg = when {
            isSelectedRow -> cs.secondaryContainer.copy(alpha = 0.72f)
            isPinnedRow -> listStyle.pinnedRowBgArgb?.let { Color(it).copy(alpha = if (isGlassLayout) rowAlpha else 1f) }
                ?: cs.surfaceContainerLow.copy(alpha = if (isGlassLayout) rowAlpha else 1f)
            hasUnread && listStyle.unreadRowBgArgb != null ->
                Color(listStyle.unreadRowBgArgb).copy(alpha = if (isGlassLayout) rowAlpha else 1f)
            isLight && hasUnread && listStyle.rowBgArgb == null -> cs.surfaceContainerLowest
            listStyle.rowBgArgb != null ->
                Color(listStyle.rowBgArgb).copy(alpha = if (isGlassLayout) rowAlpha else 1f)
            isCardLayout -> cs.surfaceContainerLow.copy(alpha = if (isGlassLayout) rowAlpha else 1f)
            else -> cs.background
        }
        val useRoundedRow = isSelectedRow || isCardLayout || isPinnedRow || (hasUnread && isLight)
        val rowCorner = if (isCardLayout) listStyle.cardCornerDp.dp else if (useRoundedRow) 16.dp else 0.dp
        val rowShape = RoundedCornerShape(rowCorner)
        val rowBorder = when {
            isSelectedRow -> BorderStroke(1.dp, cs.primary.copy(alpha = 0.45f))
            listStyle.borderEnabled || isGlassLayout -> BorderStroke(
                width = listStyle.borderWidthDp.coerceAtLeast(0.5f).dp,
                color = listStyle.borderArgb?.let { Color(it).copy(alpha = if (isGlassLayout) 0.55f else 1f) }
                    ?: cs.outlineVariant.copy(alpha = if (isGlassLayout) 0.55f else 0.45f)
            )
            isPinnedRow && isLight -> BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.40f))
            hasUnread && isLight -> BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.32f))
            else -> null
        }
        val outerInset = when {
            isCardLayout -> 12.dp
            useRoundedRow -> 8.dp
            else -> 0.dp
        }
        val verticalPad = when {
            isCompactLayout -> listStyle.cardPaddingV.coerceIn(4, 12).dp
            listStyle.cardPaddingV != ListStyle.DEFAULT.cardPaddingV -> listStyle.cardPaddingV.dp
            else -> LocalListDensity.current.verticalPaddingDp.dp
        }
        val titleBaseColor = listStyle.titleArgb?.let { Color(it) } ?: cs.onSurface
        val snippetBaseColor = listStyle.snippetArgb?.let { Color(it) } ?: cs.onSurfaceVariant
        val timeBaseColor = listStyle.timeArgb?.let { Color(it) } ?: cs.onSurfaceVariant
        val nameStyle = MaterialTheme.typography.bodyLarge.let { base ->
            if (listStyle.nameScalePercent != 100) base.copy(fontSize = base.fontSize * (listStyle.nameScalePercent / 100f))
            else base
        }
        val snippetStyle = MaterialTheme.typography.bodyMedium.let { base ->
            if (listStyle.snippetScalePercent != 100) base.copy(fontSize = base.fontSize * (listStyle.snippetScalePercent / 100f))
            else base
        }
        val unreadBold = hasUnread && (listStyle.unreadHighlight == UnreadHighlightStyle.BOLD || listStyle.unreadHighlight == UnreadHighlightStyle.COLOR)
        val previewMaxLines = if (listStyle.previewLines != ListStyle.DEFAULT.previewLines) {
            listStyle.previewLines.coerceIn(1, 3)
        } else {
            LocalPreviewLines.current
        }
        val timeLabel = formatListTime(convo.timestamp, now, context).inAppNumerals()
        val timeColor = if (hasUnread && listStyle.unreadHighlight == UnreadHighlightStyle.COLOR) {
            listStyle.unreadBadgeBgArgb?.let { Color(it) } ?: cs.primary
        } else if (hasUnread && listStyle.timeArgb == null) {
            cs.primary
        } else {
            timeBaseColor
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = outerInset, vertical = if (!isCardLayout && useRoundedRow) 2.dp else 0.dp)
                .then(
                    if (isCardLayout && !isGlassLayout && listStyle.cardElevationDp > 0) {
                        Modifier.shadow(listStyle.cardElevationDp.coerceAtMost(4).dp, rowShape, clip = false)
                    } else Modifier
                )
                .then(
                    if (rowBorder != null) {
                        Modifier.border(rowBorder, rowShape)
                    } else Modifier
                )
                .clip(rowShape)
                .clearAndSetSemantics {
                    contentDescription = a11yLabel
                    role = Role.Button
                    onClick(label = context.getString(R.string.access_open_conversation)) {
                        onClick()
                        true
                    }
                    onLongClick(label = context.getString(R.string.access_conversation_options)) {
                        onLongClick()
                        true
                    }
                }
                .combinedClickable(
                    onClickLabel = context.getString(R.string.access_open_conversation),
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .background(baseRowBg)
                .padding(horizontal = (16.dp - outerInset.coerceAtMost(4.dp)), vertical = verticalPad),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasUnread && listStyle.unreadHighlight == UnreadHighlightStyle.ACCENT_BAR) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(if (isCompactLayout) 28.dp else 36.dp)
                        .clip(CircleShape)
                        .background(listStyle.unreadBadgeBgArgb?.let { Color(it) } ?: cs.primary)
                )
                Spacer(Modifier.width(8.dp))
            }
            if (listStyle.showAvatars) {
                ConversationAvatar(
                    name = convo.name,
                    address = convo.address,
                    groupTitle = convo.groupTitle,
                    photoModel = convo.groupAvatar.takeIf { it.isNotBlank() },
                    memberAddresses = convo.members,
                    size = if (isCompactLayout) 38.dp else LocalListDensity.current.avatarSizeDp.dp
                )
                Spacer(Modifier.width(if (isCompactLayout) 10.dp else 14.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = senderLabel,
                        style = nameStyle,
                        color = if (hasUnread && listStyle.unreadHighlight == UnreadHighlightStyle.COLOR) {
                            listStyle.unreadBadgeBgArgb?.let { Color(it) } ?: cs.primary
                        } else titleBaseColor,
                        fontWeight = if (unreadBold || listStyle.boldNames) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (listStyle.timePosition == ListTimePosition.INLINE) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = timeColor,
                            maxLines = 1
                        )
                    }
                    AnimatedVisibility(
                        visible = convo.isFavorite,
                        enter = if (reduceMotion) fadeIn(snap())
                        else scaleIn(motionSpring(false)) + fadeIn(motionTween(false, Motion.DURATION_SHORT4)),
                        exit = if (reduceMotion) fadeOut(snap())
                        else scaleOut(motionSpring(false)) + fadeOut(motionTween(false, Motion.DURATION_SHORT4))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                Icons.Rounded.Favorite,
                                contentDescription = stringResource(R.string.access_favorite),
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (convo.isLocked) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = stringResource(R.string.chat_lock_title),
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (convo.id in LocalAutoDeleteConvoIds.current) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.AutoDelete,
                            contentDescription = stringResource(R.string.chat_auto_delete_title),
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (isMuted) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.NotificationsOff,
                            contentDescription = stringResource(R.string.mute_dialog_title),
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (convo.pinned && settings.pinnedEnabled) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = stringResource(R.string.access_pinned),
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (workProfile) {
                        Spacer(Modifier.width(4.dp))
                        WorkProfileBadge()
                    }
                }
                Spacer(Modifier.height(if (isCompactLayout) 1.dp else LocalListDensity.current.rowGapDp.dp))
                if (hasDraft) {
                    Text(
                        text = previewLabel,
                        style = snippetStyle,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = previewMaxLines,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = previewLabel,
                        style = snippetStyle,
                        fontWeight = if (hasUnread) FontWeight.Medium else FontWeight.Normal,
                        color = when {
                            hideLockedContent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                            hasUnread && listStyle.snippetArgb == null -> cs.onSurface
                            else -> snippetBaseColor
                        },
                        maxLines = previewMaxLines,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (listStyle.timePosition == ListTimePosition.TOP_END) {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Normal,
                        color = timeColor
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (listStyle.showMessageCount && convo.messageCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.testTag("conversation_message_count")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Chat,
                                    contentDescription = stringResource(R.string.chat_message_count, convo.messageCount),
                                    modifier = Modifier.size(11.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = convo.messageCount.toString().inAppNumerals(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                    if (hasUnread) {
                        if (listStyle.unreadHighlight == UnreadHighlightStyle.DOT) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(listStyle.unreadBadgeBgArgb?.let { Color(it) } ?: cs.primary)
                            )
                        } else {
                            UnreadBadge(convo.unreadCount)
                        }
                    } else if (convo.messageCount == 0) {
                        Spacer(Modifier.height(20.dp))
                    }
                }
                if (listStyle.timePosition == ListTimePosition.BOTTOM_END) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Normal,
                        color = timeColor
                    )
                }
            }
            if (selectionMode) {
                Spacer(Modifier.width(12.dp))
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

private enum class ConversationAction {
    Pin, Unpin, Archive, Unarchive, Delete, Block
}

@Composable
internal fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(20.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}

/**
 * GM-style stringResource(R.string.access_start_chat) button: an extended pill while the list is at the top,
 * morphing to an icon-only rounded square as soon as the list scrolls away.
 * The label never wraps: it is clipped by the shrinking width, so "chat"
 * disappears first and "Start" last.
 */
@Composable
internal fun StartChatFab(
    expanded: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val collapsedSize = 56.dp
    // Natural expanded-pill width, captured from the first layout pass (px).
    var naturalWidthPx by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(if (expanded) 1f else 0f) }
    val reduceMotion = LocalReduceMotion.current
    LaunchedEffect(expanded) {
        progress.animateTo(
            if (expanded) 1f else 0f,
            if (reduceMotion) snap()
            else spring(
                dampingRatio = Motion.SPATIAL_DAMPING_NO_BOUNCY,
                stiffness = Motion.SPATIAL_STIFFNESS_MEDIUM
            )
        )
    }
    val p = progress.value
    val naturalWidthDp = with(LocalDensity.current) { naturalWidthPx.toDp() }
    val listStyle = LocalListStyle.current
    val fabBg = listStyle.fabBgArgb?.let { Color(it) } ?: cs.startChatContainer
    val fabInk = listStyle.fabIconArgb?.let { Color(it) } ?: cs.startChatContent
    Row(
        modifier = Modifier
            .height(collapsedSize)
            .then(
                if (naturalWidthPx <= 0) Modifier.widthIn(min = collapsedSize)
                else Modifier.width(lerp(collapsedSize, naturalWidthDp, p))
            )
            .onSizeChanged { if (naturalWidthPx <= 0) naturalWidthPx = it.width }
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(18.dp), clip = false)
            .then(
                if (cs.background.luminance() > 0.5f && listStyle.fabBgArgb == null) {
                    Modifier.border(BorderStroke(0.75.dp, cs.primary.copy(alpha = 0.22f)), RoundedCornerShape(18.dp))
                } else Modifier
            )
            .clip(RoundedCornerShape(18.dp))
            .background(fabBg)
            .clickable(onClick = onClick)
            .semantics { contentDescription = context.getString(R.string.access_start_chat) }
            // Padding, not spacers: a spacer can be squeezed to zero while the
            // pill animates, leaving the label flush against the clipped edge
            // (the RTL report showed the text touching the pill's end). At the
            // collapsed 56dp width this leaves exactly the 24dp icon.
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.AutoMirrored.Outlined.Chat, contentDescription = null, tint = fabInk)
        if (p > 0.01f) {
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.access_start_chat),
                style = MaterialTheme.typography.labelLarge,
                // The pill is a secondary container, so its content has to be
                // the matching "on" role: primary on secondaryContainer is not a
                // pair Material defines, and a wallpaper palette can make the
                // two nearly the same darkness (the FAB read as black).
                color = fabInk,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}


/** One inbox result; [undo] is null when the action cannot be taken back. */
private class UndoEntry(val message: String, val undo: (() -> Unit)?)


/** Home-search scopes (#394). All/Unread filter conversations; Starred lists
 *  the bookmarked messages themselves. More scopes (Links, Images) slot in
 *  here without touching the row. */
internal enum class SearchScope(val labelRes: Int) {
    All(R.string.search_scope_all),
    Contacts(R.string.search_scope_contacts),
    Messages(R.string.search_scope_messages),
    Unread(R.string.search_scope_unread),
    Starred(R.string.search_scope_starred)
}

/** Connected pill category bar with a smoothly sliding active indicator. */
@Composable
internal fun InboxCategoryChips(
    selected: InboxCategory?,
    onSelect: (InboxCategory?) -> Unit,
    onDismiss: () -> Unit = {},
    unreadCounts: Map<InboxCategory?, Int> = emptyMap(),
    highlightAll: Boolean = selected == null
) {
    val density = LocalDensity.current
    val dismissAtPx = with(density) { CategoryRowDismiss.THRESHOLD.toPx() }
    val reduceMotion = LocalReduceMotion.current
    val tabs = remember { listOf<InboxCategory?>(null) + InboxCategory.INBOX_TABS }
    val selectedIndex = remember(selected, highlightAll) {
        if (selected == null && !highlightAll) -1 else tabs.indexOf(selected).coerceAtLeast(0)
    }
    val tabBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    var indicatorReady by remember { mutableStateOf(false) }

    val targetBounds = if (selectedIndex >= 0) tabBounds[selectedIndex] else null
    val hasTarget = targetBounds != null && targetBounds.second > 0f
    LaunchedEffect(hasTarget) {
        if (hasTarget && !indicatorReady) {
            withFrameNanos {}
            indicatorReady = true
        }
    }

    val pillSpec = if (reduceMotion || !indicatorReady) snap<Float>()
    else spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
    val animatedX by animateFloatAsState(
        targetValue = targetBounds?.first ?: 0f,
        animationSpec = pillSpec,
        label = "category_pill_x"
    )
    val animatedW by animateFloatAsState(
        targetValue = targetBounds?.second ?: 0f,
        animationSpec = pillSpec,
        label = "category_pill_w"
    )
    val cs = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(onDismiss) {
                var dragged = 0f
                var dismissed = false
                detectVerticalDragGestures(
                    onDragStart = { dragged = 0f },
                    onDragEnd = { dragged = 0f },
                    onDragCancel = { dragged = 0f }
                ) { _, dragAmount ->
                    dragged += dragAmount
                    if (!dismissed && CategoryRowDismiss.reached(dragged, dismissAtPx)) {
                        dismissed = true
                        onDismiss()
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("inbox_category_bar")
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            // Outer connected capsule sits slightly inset vertically so each tab keeps a full 48dp touch target.
            Surface(
                modifier = Modifier
                    .matchParentSize()
                    .padding(vertical = 2.dp),
                shape = CircleShape,
                color = cs.surfaceContainerLow,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f))
            ) {}

            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                if (hasTarget) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(vertical = 6.dp)
                            .layout { measurable, constraints ->
                                val w = animatedW.roundToInt().coerceIn(0, constraints.maxWidth)
                                val h = constraints.maxHeight.coerceAtLeast(0)
                                val placeable = measurable.measure(Constraints.fixed(w, h))
                                // Physical coords from positionInParent(): return full width and call
                                // place() (not placeRelative()) so RTL never double-mirrors the pill.
                                layout(constraints.maxWidth, constraints.maxHeight) {
                                    placeable.place(animatedX.roundToInt(), 0)
                                }
                            }
                            .shadow(elevation = 1.dp, shape = CircleShape, clip = false)
                            .clip(CircleShape)
                            .background(cs.primary)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, category ->
                        val isSelected = if (category == null) highlightAll else selected == category
                        val label = stringResource(
                            category?.labelRes ?: R.string.inbox_category_all
                        )
                        val icon = category.tabIcon(isSelected)
                        InboxCategoryChip(
                            label = label,
                            selected = isSelected,
                            onClick = { onSelect(category) },
                            icon = icon,
                            unreadCount = unreadCounts[category] ?: 0,
                            drawContainer = false,
                            bounceIcon = category == InboxCategory.FAVORITES,
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { coords ->
                                    val x = coords.positionInParent().x
                                    val w = coords.size.width.toFloat()
                                    val prev = tabBounds[index]
                                    if (prev == null || prev.first != x || prev.second != w) {
                                        tabBounds[index] = x to w
                                    }
                                }
                                .testTag("inbox_tab_${category?.key ?: "all"}")
                        )
                    }
                }
            }
        }
    }
}

internal val InboxCategory.labelRes: Int
    get() = when (this) {
        InboxCategory.FAVORITES -> R.string.inbox_category_favorites
        InboxCategory.PERSONAL -> R.string.inbox_category_personal
        InboxCategory.TRANSACTIONS -> R.string.inbox_category_transactions
        InboxCategory.OTP -> R.string.inbox_category_otp
        InboxCategory.SPAM -> R.string.inbox_category_spam
    }

private fun InboxCategory?.tabIcon(selected: Boolean): ImageVector = when (this) {
    null -> if (selected) Icons.Rounded.Forum else Icons.Outlined.Forum
    InboxCategory.FAVORITES -> if (selected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder
    InboxCategory.TRANSACTIONS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    InboxCategory.OTP -> if (selected) Icons.Rounded.Key else Icons.Outlined.Key
    InboxCategory.SPAM -> if (selected) Icons.Rounded.Report else Icons.Outlined.Report
    InboxCategory.PERSONAL -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}

@Composable
internal fun InboxCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    unreadCount: Int = 0,
    modifier: Modifier = Modifier,
    drawContainer: Boolean = true,
    bounceIcon: Boolean = false,
    fillWidth: Boolean = true
) {
    val cs = MaterialTheme.colorScheme
    val reduceMotion = LocalReduceMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "category_tab_press"
    )
    val iconBounce = remember { Animatable(1f) }
    var wasSelected by remember { mutableStateOf(selected) }
    LaunchedEffect(selected, bounceIcon, reduceMotion) {
        if (selected && !wasSelected && bounceIcon && !reduceMotion) {
            iconBounce.snapTo(1f)
            iconBounce.animateTo(1.25f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
            iconBounce.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
        }
        wasSelected = selected
    }
    val contentColor by animateColorAsState(
        targetValue = if (selected) cs.onPrimary else cs.onSurfaceVariant,
        animationSpec = motionTween(reduceMotion, Motion.DURATION_SHORT4),
        label = "category_tab_content"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (selected) cs.onPrimary.copy(alpha = 0.22f) else cs.secondaryContainer,
        animationSpec = motionTween(reduceMotion, Motion.DURATION_SHORT4),
        label = "category_badge_bg"
    )
    val badgeFg by animateColorAsState(
        targetValue = if (selected) cs.onPrimary else cs.onSecondaryContainer,
        animationSpec = motionTween(reduceMotion, Motion.DURATION_SHORT4),
        label = "category_badge_fg"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .selectable(
                selected = selected,
                role = Role.Tab,
                interactionSource = interaction,
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        val widthMod = if (fillWidth) Modifier.fillMaxWidth() else Modifier.wrapContentWidth()
        val pillModifier = if (drawContainer) {
            widthMod
                .height(36.dp)
                .clip(CircleShape)
                .background(if (selected) cs.primary else cs.surfaceContainerLow)
                .then(
                    if (!fillWidth) {
                        Modifier.border(
                            width = 1.dp,
                            color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                    } else Modifier
                )
        } else {
            widthMod.height(36.dp)
        }
        Row(
            modifier = pillModifier.padding(horizontal = if (fillWidth) 6.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            scaleX = iconBounce.value
                            scaleY = iconBounce.value
                        }
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = if (fillWidth) Modifier.weight(1f, fill = false) else Modifier
            )
            AnimatedVisibility(
                visible = unreadCount > 0,
                enter = if (reduceMotion) fadeIn(snap())
                else scaleIn(motionSpring(false)) + fadeIn(motionTween(false, Motion.DURATION_SHORT4)),
                exit = if (reduceMotion) fadeOut(snap())
                else scaleOut(motionSpring(false)) + fadeOut(motionTween(false, Motion.DURATION_SHORT4))
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
internal fun InboxCategoryEmptyState(
    category: InboxCategory,
    modifier: Modifier = Modifier
) {
    val isFavorites = category == InboxCategory.FAVORITES
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (isFavorites) cs.primaryContainer else cs.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFavorites) Icons.Rounded.FavoriteBorder else category.tabIcon(false),
                contentDescription = null,
                tint = if (isFavorites) cs.onPrimaryContainer else cs.onSurfaceVariant,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(
                if (isFavorites) R.string.favorites_empty else R.string.inbox_category_empty
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        if (isFavorites) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.favorites_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Material 3 filter chips: one row, single select, 32dp tall. */
@Composable
internal fun SearchScopeChips(selected: SearchScope, onSelect: (SearchScope) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SearchScope.entries.forEach { scope ->
            FilterChip(
                selected = scope == selected,
                onClick = { onSelect(scope) },
                label = { Text(stringResource(scope.labelRes)) },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
        }
    }
}

/** One bookmarked message under the Starred scope: who, what, and when. */
@Composable
internal fun StarredHitRow(hit: StarredMessage, now: Long, onClick: () -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PersonAvatar(hit.address, size = 40.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = hit.chatName,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatListTime(hit.timestamp, now, context),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val preview = when {
                    hit.locked -> "\u2022\u2022\u2022\u2022"
                    hit.conversationLocked -> stringResource(R.string.chat_locked_preview)
                    else -> hit.body
                }
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hit.conversationLocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Filled.Star,
                    contentDescription = stringResource(R.string.chat_message_starred),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
