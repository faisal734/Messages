package com.anindra.messages.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anindra.messages.AppViewModel
import com.anindra.messages.R
import com.anindra.messages.data.Conversation
import com.anindra.messages.data.SwipeAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockedChatsScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onOpenConversation: (Long) -> Unit
) {
    val context = LocalContext.current
    val conversations by remember(vm) { vm.conversations }.collectAsState(initial = emptyList())
    val contacts by remember(vm) { vm.contacts }.collectAsState(initial = emptyList())
    val scheduledAll by vm.scheduledMessages().collectAsState(initial = emptyList())
    val settingsRevision by vm.settings.revision.collectAsState()

    val workNums = remember(contacts) {
        contacts.filter { it.workProfile }.map { phoneKey(it.number) }.toSet()
    }
    val scheduledPreview = remember(scheduledAll) {
        scheduledAll.sortedBy { it.timestamp }.associate { it.conversationId to it.body }
    }
    val rowSettings = remember(settingsRevision) {
        RowSettings(
            pinnedEnabled = vm.settings.pinnedEnabled,
            draftsEnabled = vm.settings.draftsEnabled,
            archivingEnabled = vm.settings.archivingEnabled,
            blockingEnabled = vm.settings.blockingEnabled,
            swipeEnabled = false,
            swipeLeftAction = SwipeAction.OFF,
            swipeRightAction = SwipeAction.OFF,
            hideLinks = vm.settings.hideLinks
        )
    }

    val lockedConversations = remember(conversations) {
        conversations
            .filter { it.isLocked && !it.blocked && it.deletedAt == 0L }
            .sortedWith(compareBy({ !it.pinned }, { -it.timestamp }))
    }

    LaunchedEffect(lockedConversations) {
        val addrs = lockedConversations.flatMap { listOf(it.address) + it.members }
        if (addrs.isNotEmpty()) vm.refreshContactPhotos(addrs)
    }

    var sheetConvoId by remember { mutableLongStateOf(-1L) }
    val sheetConvo = lockedConversations.find { it.id == sheetConvoId }
    var notifDialogConvoId by remember { mutableLongStateOf(-1L) }
    var permanentDeleteTarget by remember { mutableStateOf<Conversation?>(null) }
    val nowTick = remember { System.currentTimeMillis() }

    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text(stringResource(R.string.locked_chats_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("locked_chats_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.icon_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (lockedConversations.isEmpty()) {
            LockedChatsEmptyState(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            )
        } else {
            CompositionLocalProvider(
                LocalNowTick provides nowTick,
                LocalScheduledPreview provides scheduledPreview,
                LocalAutoDeleteConvoIds provides remember(settingsRevision) {
                    vm.settings.activeChatAutoDeleteConfigs().keys
                }
            ) {
                LazyColumn(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .testTag("locked_chats_list")
                ) {
                    items(lockedConversations, key = { it.id }) { convo ->
                        ConversationRow(
                            context = context,
                            settings = rowSettings,
                            convo = convo,
                            workProfile = workNums.contains(phoneKey(convo.address)),
                            showArchived = false,
                            onClick = { onOpenConversation(convo.id) },
                            onLongClick = { sheetConvoId = convo.id },
                            revealLockedPreview = true
                        )
                    }
                    item(key = "spacer") { Spacer(Modifier.height(24.dp)) }
                }
            }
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
                    text = if (sheetConvo.name == sheetConvo.address) {
                        BidiText.ltr(sheetConvo.display)
                    } else {
                        sheetConvo.name
                    },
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
                SheetActionRow(
                    Icons.Rounded.NotificationsActive,
                    stringResource(R.string.notif_display_mode_title),
                    MaterialTheme.colorScheme.primary
                ) {
                    val target = sheetConvo
                    sheetConvoId = -1L
                    notifDialogConvoId = target.id
                }
                SheetActionRow(
                    Icons.Rounded.LockOpen,
                    stringResource(R.string.locked_chats_unlock_action),
                    MaterialTheme.colorScheme.primary
                ) {
                    val target = sheetConvo
                    sheetConvoId = -1L
                    verifyForAppLockChange(context) { verdict ->
                        when (verdict) {
                            AppLockVerdict.Verified -> vm.setConversationLocked(target.id, false)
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
                    Icons.Rounded.Delete,
                    stringResource(R.string.sheet_delete),
                    MaterialTheme.colorScheme.error
                ) {
                    val target = sheetConvo
                    sheetConvoId = -1L
                    if (vm.settings.permanentDeleteEnabled && vm.settings.permanentDeleteWarn) {
                        permanentDeleteTarget = target
                    } else {
                        vm.deleteConversation(target.id)
                    }
                }
            }
        }
    }

    if (notifDialogConvoId > 0L) {
        val targetId = notifDialogConvoId
        NotificationDisplayModeDialog(
            title = stringResource(R.string.notif_display_mode_dialog_chat_title),
            selected = vm.settings.notificationDisplayModeFor(targetId),
            allowDefaultOption = true,
            appDefaultMode = vm.settings.notificationDisplayMode,
            onSelect = { mode ->
                vm.settings.setNotificationDisplayModeFor(targetId, mode)
                notifDialogConvoId = -1L
            },
            onDismiss = { notifDialogConvoId = -1L }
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
}

@Composable
internal fun LockedChatsEmptyState(modifier: Modifier = Modifier) {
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
                .size(72.dp)
                .clip(CircleShape)
                .background(cs.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = cs.onPrimaryContainer,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.locked_chats_empty),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.locked_chats_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
