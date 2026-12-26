package com.anindra.messages.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import com.anindra.messages.R
import com.anindra.messages.AppViewModel
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import com.anindra.messages.data.ConversationTextExporter
import com.anindra.messages.data.MuteDuration
import com.anindra.messages.data.SavedContact
import com.anindra.messages.data.ContactLookup
import com.anindra.messages.data.SimCards
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailsTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = {},
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.icon_back))
            }
        }
    )
}

/**
 * The page while the participant table is still answering: the real app bar,
 * so Back works and the tap does not land on a dead window, but no body. The
 * body depends on whether this is a group, and guessing that from the primary
 * address painted one member's 1:1 page first.
 */
@Composable
internal fun DetailsLoading(onBack: () -> Unit) {
    Scaffold(topBar = { DetailsTopBar(onBack) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsScreen(
    vm: AppViewModel,
    conversationId: Long,
onBack: () -> Unit,
    onAddPeople: () -> Unit = {},
    onOpenStarredMessage: (Long) -> Unit = {},
    scrollState: ScrollState = rememberScrollState()
) {
    val context = LocalContext.current
    val copyNumber = remember(context) {
        NumberCopy(
            write = { number ->
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                clipboard?.setPrimaryClip(
                    ClipData.newPlainText(context.getString(R.string.icon_copy), number)
                )
            },
            notify = {
                Toast.makeText(
                    context,
                    context.getString(R.string.chat_copied),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
    val convo by vm.conversationById(conversationId).collectAsState(initial = null)
    val vmContacts by remember(vm) { vm.contacts }.collectAsState(initial = emptyList())
    val workNums = remember(vmContacts) {
        vmContacts.filter { it.workProfile }.map { phoneKey(it.number) }.toSet()
    }
    if (convo == null) {
        DetailsLoading(onBack)
        return
    }
    val address = convo!!.address
    val name = convo!!.name
    val display = BidiText.ltr(convo!!.display)
    val workProfile = phoneKey(address).let { it.isNotEmpty() && it in workNums }

    // A chat's own channel exists only if the user asked for it, and Android
    // keeps that channel's sound — so the switch mirrors the channel rather than
    // a stored copy of the setting. Re-read on resume: the user may have removed
    // it from system settings while this screen was in the background.
    var channelOn by remember(conversationId) {
        mutableStateOf(vm.conversationCustomChannel(conversationId))
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, conversationId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                channelOn = vm.conversationCustomChannel(conversationId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showMuteDialog by remember { mutableStateOf(false) }
    var showSimDialog by remember { mutableStateOf(false) }
    var showStarredSheet by remember { mutableStateOf(false) }
    val starredMessages by remember(conversationId, vm.settings.hideLinks) {
        vm.starredMessages("", vm.settings.hideLinks, conversationId = conversationId)
    }.collectAsState(initial = emptyList())
    val sims = remember(context) { SimCards.load(context).filter { it.slotIndex >= 0 }.sortedBy { it.slotIndex } }
    val exportScope = rememberCoroutineScope()
    val bubbleRevision by vm.settings.revision.collectAsState()
    var bubbleEnabled by remember(bubbleRevision) {
        mutableStateOf(vm.settings.bubblesFor(conversationId))
    }
    var showNotifStyleDialog by remember { mutableStateOf(false) }
    var showAutoDeleteDialog by remember { mutableStateOf(false) }
    var showAssignCategoryDialog by remember { mutableStateOf(false) }
    var showChatStyleDialog by remember { mutableStateOf(false) }
    var lockingPromptActive by remember { mutableStateOf(false) }
    val customCategories = remember(bubbleRevision) { vm.settings.customCategories }
    val appNotifMode = remember(bubbleRevision) { vm.settings.notificationDisplayMode }
    val convoNotifMode = remember(bubbleRevision) { vm.settings.notificationDisplayModeFor(conversationId) }
    val autoDeleteConfig = remember(bubbleRevision, conversationId) { vm.settings.chatAutoDeleteFor(conversationId) }
    val hasCustomStyle = remember(bubbleRevision, conversationId) { vm.settings.hasCustomChatStyle(conversationId) }
    val effectiveChatStyle = remember(bubbleRevision, conversationId) { vm.settings.effectiveChatStyleFor(conversationId) }
    val currentConvo = convo!!
    val isChatMuted = remember(currentConvo.mutedUntil) { MuteDuration.isMuted(currentConvo.mutedUntil) }
    val isChatLocked = currentConvo.isLocked
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            exportScope.launch(Dispatchers.IO) {
                val ok = runCatching {
                    val msgs = vm.messages(conversationId).first()
                    val text = ConversationTextExporter.format(
                        title = name.ifBlank { address },
                        address = address,
                        messages = msgs,
                        meLabel = context.getString(R.string.export_me_label)
                    )
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(text.toByteArray(Charsets.UTF_8))
                    } ?: error("no stream")
                }.isSuccess
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        context.getString(if (ok) R.string.export_txt_success else R.string.export_txt_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    val isSavedMessages = com.anindra.messages.data.SavedMessages.isSaved(address)
    var numberIsBlocked by remember { mutableStateOf(false) }
    LaunchedEffect(address) {
        numberIsBlocked = if (isSavedMessages) false else vm.isNumberBlocked(address)
    }

    val membershipRevision by vm.membershipRevision.collectAsState()
    // Null until the participant table has answered. Seeding this with the
    // conversation's primary address made a group render as that one person's
    // 1:1 page for the first frame — avatar, number, Call/Contact, Block —
    // before the real member list arrived and swapped the page.
    var members by remember(conversationId, address) { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(conversationId, address, membershipRevision) {
        members = vm.conversationRecipients(conversationId).ifEmpty { listOf(address) }
    }
    val recipients = members
    // Already in Contacts? Then the action opens that person instead of
    // offering to add them a second time. Asked alongside the participant query,
    // and the page waits for both: painting the body first meant drawing
    // "Contact" — the add action — for a saved contact until the answer landed.
    var savedContact by remember(address) { mutableStateOf<SavedContact?>(null) }
    var contactsLoaded by remember(address) { mutableStateOf(false) }
    LaunchedEffect(address) {
        savedContact = withContext(Dispatchers.IO) { ContactLookup.find(context, address) }
        contactsLoaded = true
    }

    if (recipients == null || !contactsLoaded) {
        DetailsLoading(onBack)
        return
    }
    val isGroup = recipients.size > 1
    LaunchedEffect(conversationId, isGroup, recipients.size) {
        android.util.Log.d(
            "ContactDetails",
            "conversation=$conversationId recipients=${recipients.size} group=$isGroup"
        )
    }
    val groupTitle = if (isSavedMessages) {
        stringResource(R.string.saved_messages_title)
    } else if (isGroup) {
        vm.conversationGroupTitle(conversationId)
            .ifBlank { ContactDetails.title(name, address, display) }
    } else {
        ContactDetails.title(name, address, display)
    }
    // The name as painted; the raw value is what the editor loads, so the
    // bidi isolates never end up in a name the user types.
    val groupTitleDisplay = if (isGroup) BidiText.groupTitle(groupTitle) else groupTitle
    // The group's own picture, when it has one. Reloaded when the membership
    // revision moves, which is also what a new picture bumps.
    val groupAvatar = if (isGroup) {
        remember(conversationId, membershipRevision) { vm.conversationGroupAvatar(conversationId) }
    } else {
        ""
    }
    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { picked ->
        if (picked != null) vm.setGroupAvatar(conversationId, picked)
    }

    // Edited in place. The pencil sits below the name rather than beside it: a
    // long group name would read an icon next to it as part of the name.
    var renaming by remember { mutableStateOf(false) }
    // The caret lands at the end, not the start: the name here is a generated
    // default the user almost always replaces wholesale, and offset 0 means
    // typing inserts into the middle of it.
    var draft by remember { mutableStateOf(TextFieldValue("")) }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            DetailsTopBar(onBack)
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Spacer(Modifier.height(8.dp))

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    ConversationAvatar(
                        // The conversation's own name, not the title painted
                        // below it: for an alphanumeric sender the title is the
                        // formatted address, which reads as a different string
                        // and yields an initial ("V" for VK-HDFC-T) where the
                        // list and the chat header draw the silhouette.
                        name = name,
                        address = address,
                        groupTitle = if (isGroup) groupTitle else "",
                        size = 96.dp,
                        photoModel = groupAvatar.takeIf { it.isNotBlank() },
                        memberAddresses = recipients
                    )
                    // Only a group can carry a picture; a 1:1 already draws the
                    // contact's own photo and Contacts owns that.
                    if (isGroup) {
                        Box(
                            modifier = Modifier
                                .offset(x = 2.dp, y = 2.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.PhotoCamera,
                                contentDescription = stringResource(R.string.contact_group_photo),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Inline editing: the name turns into a field in place rather than
                // opening a dialog over the screen.
                if (renaming) {
                    val focusRequester = remember { FocusRequester() }
                    // onFocusChanged emits an initial isFocused=false the moment
                    // the field composes, before requestFocus() has run. Committing
                    // on that would close the field the instant it opened, so only
                    // a blur after it has genuinely held focus counts.
                    var hadFocus by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { focusRequester.requestFocus() }
                    fun commit() {
                        if (!renaming) return
                        renaming = false
                        // Blank clears the override, restoring the derived name.
                        vm.setGroupTitle(conversationId, draft.text)
                    }
                    // Borderless and centred: an outlined box in the middle of the
                    // header reads as a separate dialog-ish thing, and a
                    // left-aligned name would jump when the field takes over.
                    TextField(
                        value = draft,
                        onValueChange = { draft = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { commit() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .focusRequester(focusRequester)
                            .onFocusChanged {
                                if (it.isFocused) hadFocus = true else if (hadFocus) commit()
                            }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = groupTitleDisplay,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            textDecoration = if (isGroup) TextDecoration.Underline else null
                        )
                        // Only a group has an editable name; a 1:1's title is the
                        // contact's own name and is not ours to change.
                        if (isGroup) {
                            IconButton(onClick = {
                                draft = TextFieldValue(groupTitle, TextRange(groupTitle.length))
                                renaming = true
                            }) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    stringResource(R.string.contact_group_name),
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                // A group has no single number to show. One member's number under a
                // group name reads as though the whole thread belongs to them.
                if (!isGroup) {
                    ContactDetails.subtitle(name, address, display)?.let { number ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = number,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(number) {
                                    detectTapGestures(onLongPress = { copyNumber(address) })
                                }
                                .semantics {
                                    onLongClick(label = context.getString(R.string.icon_copy)) {
                                        copyNumber(address)
                                        true
                                    }
                                }
                        )
                    }
                }
                if (workProfile) {
                    Spacer(Modifier.height(4.dp))
                    WorkProfileBadge()
                }

                Spacer(Modifier.height(16.dp))

                // A group has no single person to call, view or block: the thread is
                // the unit, not any one member. Saved Messages is local-only.
                if (!isGroup && !isSavedMessages) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DetailActionButton(
                            icon = Icons.Rounded.Call,
                            label = stringResource(R.string.action_call),
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$address"))
                                )
                            }
                        )
                        Spacer(Modifier.width(32.dp))
                        // Saved contacts get a plain profile icon and an "Info"
                        // label, matching Google Messages: the person already
                        // exists, so there is nothing to add.
                        when {
                            savedContact != null -> DetailActionButton(
                                icon = Icons.Rounded.Person,
                                label = stringResource(R.string.action_info),
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, savedContact!!.viewUri())
                                    )
                                }
                            )
                            else -> DetailActionButton(
                                // Same plain profile icon as the saved case: only the
                                // label says whether this adds or opens the contact.
                                icon = Icons.Rounded.Person,
                                label = stringResource(R.string.action_contact),
                                onClick = {
                                    context.startActivity(
                                        Intent(ContactsContract.Intents.Insert.ACTION).apply {
                                            type = ContactsContract.RawContacts.CONTENT_TYPE
                                            putExtra(ContactsContract.Intents.Insert.PHONE, address)
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // One card, not two: notifications and blocking are the same block of
            // per-conversation controls, split by a hairline like Google's.
            GroupedRowList(Modifier.padding(horizontal = SettingsLayout.SCREEN_PADDING)) {
                DetailCardRow(
                    icon = Icons.Rounded.Star,
                    iconColor = if (starredMessages.isNotEmpty()) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    title = stringResource(R.string.starred_messages_title),
                    subtitle = if (starredMessages.isNotEmpty()) {
                        context.getString(R.string.starred_messages_count, starredMessages.size)
                    } else {
                        stringResource(R.string.starred_messages_count_none)
                    },
                    drillIn = true,
                    onClick = { showStarredSheet = true }
                )
                if (!isSavedMessages) {
                    val assignedNames = remember(customCategories, conversationId) {
                        customCategories.filter { conversationId in it.convoIds }.joinToString(", ") { it.name }
                    }
                    DetailCardRow(
                        icon = Icons.Rounded.Label,
                        iconColor = if (assignedNames.isNotEmpty()) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        title = stringResource(R.string.custom_cat_assign_title),
                        subtitle = assignedNames.ifBlank { null },
                        drillIn = true,
                        onClick = { showAssignCategoryDialog = true }
                    )
                }
                DetailCardRow(
                    icon = Icons.Rounded.Palette,
                    iconColor = if (hasCustomStyle) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    title = stringResource(R.string.contact_chat_style_title),
                    subtitle = stringResource(
                        if (hasCustomStyle) R.string.contact_chat_style_custom else R.string.contact_chat_style_default
                    ),
                    drillIn = true,
                    onClick = { showChatStyleDialog = true }
                )
                DetailCardRow(
                    icon = Icons.Rounded.Lock,
                    title = stringResource(R.string.chat_lock_title),
                    subtitle = stringResource(
                        if (isChatLocked) R.string.chat_lock_on else R.string.chat_lock_off
                    ),
                    trailing = {
                        Switch(
                            checked = isChatLocked,
                            onCheckedChange = { enable ->
                                verifyForAppLockChange(context) { verdict ->
                                    when (verdict) {
                                        AppLockVerdict.Verified -> {
                                            vm.setConversationLocked(conversationId, enable)
                                            if (enable) {
                                                lockingPromptActive = true
                                                showNotifStyleDialog = true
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
                        )
                    }
                )
                if (!isSavedMessages) {
                    DetailCardRow(
                        icon = if (isChatMuted) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
                        title = stringResource(R.string.mute_dialog_title),
                        subtitle = if (isChatMuted) {
                            if (currentConvo.mutedUntil == Long.MAX_VALUE) {
                                stringResource(R.string.mute_always)
                            } else {
                                stringResource(R.string.mute_active_until)
                            }
                        } else null,
                        drillIn = true,
                        onClick = { showMuteDialog = true }
                    )
                    if (sims.size > 1) {
                        val preferredSimLabel = sims.firstOrNull { it.subscriptionId == currentConvo.preferredSubId }
                            ?.let { sim ->
                                val label = sim.displayName?.takeIf { it.isNotBlank() }
                                    ?: sim.carrierName?.takeIf { it.isNotBlank() }
                                    ?: "SIM ${sim.slotIndex + 1}"
                                "$label (SIM ${sim.slotIndex + 1})"
                            } ?: stringResource(R.string.settings_sim_default)
                        DetailCardRow(
                            icon = Icons.Rounded.SimCard,
                            title = stringResource(R.string.preferred_sim_title),
                            subtitle = preferredSimLabel,
                            drillIn = true,
                            onClick = { showSimDialog = true }
                        )
                    }
                }
                DetailCardRow(
                    icon = Icons.Rounded.Description,
                    title = stringResource(R.string.export_txt_title),
                    subtitle = stringResource(R.string.export_txt_subtitle),
                    drillIn = true,
                    onClick = {
                        val safeName = (name.ifBlank { address }).replace(Regex("[^a-zA-Z0-9._-]"), "_").take(40)
                        exportLauncher.launch("chat_$safeName.txt")
                    }
                )
                if (!isSavedMessages) {
                    val notifStyleSubtitle = if (convoNotifMode == null) {
                        context.getString(
                            R.string.notif_display_mode_default,
                            notificationDisplayModeLabel(appNotifMode, context)
                        )
                    } else {
                        notificationDisplayModeLabel(convoNotifMode, context)
                    }
                    DetailCardRow(
                        icon = Icons.Rounded.Notifications,
                        title = stringResource(R.string.notif_display_mode_title),
                        subtitle = notifStyleSubtitle,
                        drillIn = true,
                        onClick = {
                            lockingPromptActive = false
                            showNotifStyleDialog = true
                        }
                    )
                    DetailCardRow(
                        icon = Icons.Rounded.AutoDelete,
                        title = stringResource(R.string.chat_auto_delete_title),
                        subtitle = chatAutoDeleteSummary(autoDeleteConfig, context),
                        drillIn = true,
                        onClick = { showAutoDeleteDialog = true }
                    )
                    // One control per chat (#421): the switch says whether the chat
                    // owns a channel of its own, and the label opens Android's page
                    // for it — off, silent, sound and vibration. The label is inert
                    // while off because there is no channel page to open yet.
                    DetailCardRow(
                        icon = Icons.Rounded.Notifications,
                        title = stringResource(R.string.contact_notification_profile),
                        drillIn = channelOn,
                        trailing = {
                            Switch(
                                checked = channelOn,
                                onCheckedChange = {
                                    channelOn = it
                                    vm.setConversationCustomChannel(conversationId, it)
                                },
                            )
                        },
                        onClick = if (channelOn) {
                            { vm.openConversationChannelSettings(conversationId) }
                        } else {
                            null
                        }
                    )
                    val systemBubblesAllowed = remember(context, bubbleRevision) {
                        com.anindra.messages.sms.NotificationHelper.bubblesAllowed(context)
                    }
                    DetailCardRow(
                        icon = Icons.Rounded.ChatBubble,
                        title = stringResource(R.string.contact_bubble_conversation),
                        subtitle = if (bubbleEnabled && !systemBubblesAllowed) {
                            "الفقاعات متوقفة من إعدادات النظام — اضغط للفتح"
                        } else null,
                        onClick = if (bubbleEnabled && !systemBubblesAllowed) {
                            {
                                runCatching {
                                    context.startActivity(
                                        Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                    )
                                }
                            }
                        } else null,
                        trailing = {
                            Switch(
                                checked = bubbleEnabled,
                                onCheckedChange = {
                                    bubbleEnabled = it
                                    vm.settings.setBubblesFor(conversationId, it)
                                },
                            )
                        }
                    )
                }
                // Blocking one member would block the whole thread, so a group has
                // nothing here to block. Saved Messages is local-only.
                if (!isGroup && !isSavedMessages) {
                    DetailCardRow(
                        icon = Icons.Rounded.Block,
                        title = stringResource(R.string.contact_block_report),
                        titleColor = MaterialTheme.colorScheme.error,
                        iconColor = MaterialTheme.colorScheme.error,
                        onClick = { showBlockDialog = true }
                    )
                }
            }

            if (!isSavedMessages) {
                Spacer(Modifier.height(12.dp))

                // The participant count and the participant list are one block too.
                GroupedRowList(Modifier.padding(horizontal = SettingsLayout.SCREEN_PADDING)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = SettingsLayout.ROW_CONTENT_PADDING,
                            vertical = 12.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isGroup) {
                            context.getString(R.string.contact_people_count, recipients.size)
                        } else {
                            stringResource(R.string.contact_one_person)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                    // A group lists who is in it. A 1:1 does not: the single member
                    // is already named and numbered above, so listing them again
                    // was pure duplication. This also carries the only UI for
                    // removeParticipant.
                    if (isGroup) {
                        recipients.forEachIndexed { index, member ->
                            val memberName = vm.contactNameFor(member)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = SettingsLayout.ROW_CONTENT_PADDING,
                                        vertical = 12.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PersonAvatar(member, size = 40.dp)
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        memberName ?: formatPhoneNumber(member),
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (memberName != null) {
                                        Text(
                                            formatPhoneNumber(member),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
        }
        // The last recipient is the conversation itself, so
        // it cannot be removed.
        if (index > 0) {
            IconButton(onClick = { vm.removeParticipant(conversationId, member) }) {
                Icon(
                    Icons.Rounded.Close,
                    stringResource(R.string.contact_remove_people),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showStarredSheet) {
        StarredMessagesSheet(
            vm = vm,
            conversationId = conversationId,
            title = groupTitleDisplay,
            onDismiss = { showStarredSheet = false },
            onSelectMessage = { msgId ->
                showStarredSheet = false
                onOpenStarredMessage(msgId)
            }
        )
    }

    if (showNotifStyleDialog) {
        NotificationDisplayModeDialog(
            title = stringResource(R.string.notif_display_mode_dialog_chat_title),
            selected = if (lockingPromptActive) null else convoNotifMode,
            allowDefaultOption = !lockingPromptActive,
            mandatory = lockingPromptActive,
            appDefaultMode = appNotifMode,
            onSelect = { picked ->
                vm.settings.setNotificationDisplayModeFor(conversationId, picked)
                showNotifStyleDialog = false
                if (lockingPromptActive) {
                    lockingPromptActive = false
                    Toast.makeText(
                        context,
                        context.getString(R.string.chat_locked_access_hint),
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            onDismiss = {
                if (!lockingPromptActive) {
                    showNotifStyleDialog = false
                }
            }
        )
    }

    if (showChatStyleDialog) {
        val templatesRevision by vm.settings.templatesRevision.collectAsState()
        val savedTemplates = remember(templatesRevision) { vm.settings.savedChatTemplates }
        val hasCopied = remember(templatesRevision) { vm.settings.copiedChatStyleJson.isNotBlank() }
        ChatStyleDialog(
            initialStyle = effectiveChatStyle,
            onApply = {
                vm.settings.setChatStyle(conversationId, it)
                showChatStyleDialog = false
            },
            onReset = {
                vm.settings.clearChatStyle(conversationId)
                showChatStyleDialog = false
            },
            onDismiss = { showChatStyleDialog = false },
            wallpaperScopeKey = "chat_$conversationId",
            isPerChat = true,
            hasCopiedStyle = hasCopied,
            savedTemplates = savedTemplates,
            onCopyStyle = { vm.settings.copiedChatStyleJson = it.toExtendedJson() },
            onPasteStyle = {
                val raw = vm.settings.copiedChatStyleJson
                if (raw.isBlank()) null else effectiveChatStyle.mergeExtendedJson(raw)
            },
            onSaveTemplate = { name, style ->
                val list = vm.settings.savedChatTemplates.toMutableList()
                list.add(
                    com.anindra.messages.data.SavedStyleTemplate(
                        id = System.currentTimeMillis().toString(),
                        name = name,
                        payload = style.toExtendedJson()
                    )
                )
                vm.settings.savedChatTemplates = list
            },
            onDeleteTemplate = { id ->
                vm.settings.savedChatTemplates = vm.settings.savedChatTemplates.filterNot { it.id == id }
            }
        )
    }

    if (showAutoDeleteDialog) {
        ChatAutoDeleteDialog(
            initial = autoDeleteConfig,
            onSave = { duration, action ->
                vm.setChatAutoDelete(conversationId, duration, action)
                showAutoDeleteDialog = false
                Toast.makeText(
                    context,
                    context.getString(R.string.chat_auto_delete_saved),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showAutoDeleteDialog = false }
        )
    }

    if (showAssignCategoryDialog) {
        AssignCustomCategoryDialog(
            conversationId = conversationId,
            categories = customCategories,
            onToggle = { catId -> vm.settings.toggleConversationInCustomCategory(catId, conversationId) },
            onCreateCategory = { created -> vm.settings.saveCustomCategory(created) },
            onDismiss = { showAssignCategoryDialog = false }
        )
    }

    if (showMuteDialog) {
        MuteConversationDialog(
            currentlyMuted = isChatMuted,
            onPick = { duration ->
                vm.setConversationMutedUntil(conversationId, duration.mutedUntil())
            },
            onDismiss = { showMuteDialog = false }
        )
    }

    if (showSimDialog) {
        PreferredSimDialog(
            sims = sims,
            currentSubId = currentConvo.preferredSubId,
            onPick = { subId -> vm.setConversationPreferredSubId(conversationId, subId) },
            onDismiss = { showSimDialog = false }
        )
    }

    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            title = { Text(stringResource(R.string.contact_block_report)) },
            text = { DialogText(context.getString(R.string.contact_block_confirm, formatPhoneNumber(address))) },
            confirmButton = {
                TextButton(onClick = {
                    showBlockDialog = false
                    vm.blockNumber(address)
                    numberIsBlocked = true
                }) { Text(stringResource(R.string.contact_block)) }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }
}

@Composable
internal fun DetailActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            // A label wider than the icon must not widen the button: the two
            // actions sit in a centred row, so any width change moves both
            // icons (Contact vs Info, or a label that arrives late).
            modifier = Modifier.wrapContentWidth(
                Alignment.CenterHorizontally,
                unbounded = true
            )
        )
    }
}

@Composable
internal fun DetailCardRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    titleColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    iconColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    drillIn: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = iconColor
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (drillIn) {
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Spacer(Modifier.width(6.dp))
            }
        }
        trailing?.invoke()
    }
}
