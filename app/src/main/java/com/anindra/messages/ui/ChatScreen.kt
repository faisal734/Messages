package com.anindra.messages.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.telephony.SubscriptionManager
import android.widget.Toast
import android.widget.VideoView
import android.text.SpannableStringBuilder
import android.text.style.URLSpan
import android.text.util.Linkify
import androidx.activity.compose.BackHandler
import androidx.core.app.NotificationManagerCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Deselect
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.StickyNote2

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.anindra.messages.AppViewModel
import kotlin.math.abs
import kotlin.math.roundToInt
import com.anindra.messages.R
import com.anindra.messages.hideUrls
import com.anindra.messages.data.BubbleMetaDisplay
import com.anindra.messages.data.BubbleMetaPlacement
import com.anindra.messages.data.ChatLayoutMode
import com.anindra.messages.data.ChatStyle
import com.anindra.messages.data.ChatStylePalette
import com.anindra.messages.data.ChatWallpaperStyle
import com.anindra.messages.data.ComposerVisualStyle
import com.anindra.messages.data.Conversation
import com.anindra.messages.data.DateDividerStyle
import com.anindra.messages.data.DeliveryIndicatorStyle
import com.anindra.messages.data.Message
import com.anindra.messages.data.MessagePhoneLinks
import com.anindra.messages.data.MessageReplyCodec
import com.anindra.messages.data.MessageSearch
import com.anindra.messages.data.ReplySuggestion
import com.anindra.messages.data.MmsSupport
import com.anindra.messages.data.SavedMessages
import com.anindra.messages.data.SettingsStore
import com.anindra.messages.data.SimCard
import com.anindra.messages.data.SimCards
import com.anindra.messages.data.SimSwitcher
import com.anindra.messages.data.SmsSegmentCounter
import androidx.compose.material.icons.rounded.Quickreply
import com.anindra.messages.voice.VoiceNotePolicy
import com.anindra.messages.voice.VoicePlayback
import com.anindra.messages.voice.VoiceRecorder
import com.anindra.messages.data.MessageLockCrypto
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.anindra.messages.ui.theme.LocalReduceMotion
import com.anindra.messages.ui.theme.Motion
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.anindra.messages.ui.theme.composerAttachDot
import com.anindra.messages.ui.theme.motionSpring
import com.anindra.messages.ui.theme.motionTween
import com.anindra.messages.ui.theme.chatBar
import com.anindra.messages.ui.theme.ChatMetaWeight
import com.anindra.messages.ui.theme.incomingBubble
import com.anindra.messages.ui.theme.inputPill
import com.anindra.messages.ui.theme.onRecordActive
import com.anindra.messages.ui.theme.recordActive
import com.anindra.messages.ui.theme.onSelectedBubble
import com.anindra.messages.ui.theme.waCheckMuted
import com.anindra.messages.ui.theme.waDatePill
import com.anindra.messages.ui.theme.waIncomingBubble
import com.anindra.messages.ui.theme.waOnDatePill
import com.anindra.messages.ui.theme.waOnIncomingBubble
import com.anindra.messages.ui.theme.waOnOutgoingBubble
import com.anindra.messages.ui.theme.waOutgoingBubble
import com.anindra.messages.ui.theme.waWallpaper
import com.anindra.messages.ui.theme.outgoingBubble
import com.anindra.messages.ui.theme.selectedBubble
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

import androidx.compose.runtime.mutableStateListOf


private val EMOJIS = MessageReactions.EMOJI

/**
 * What the list needs to know about its own bottom: whether the *last* row is on
 * screen, and where its bottom edge sits.
 *
 * Comparing a row's bottom with the viewport is not enough — a row clipped by the
 * fold has its bottom on the fold too. Only the last row of the list can prove
 * the list has reached its end.
 */
private data class BottomSnapshot(
    val totalItems: Int,
    val lastRowShown: Boolean,
    val bottomEdge: Int
)

private fun LazyListState.bottomSnapshot(): BottomSnapshot {
    val info = layoutInfo
    val lastRow = info.visibleItemsInfo.lastOrNull()
    return BottomSnapshot(
        totalItems = info.totalItemsCount,
        lastRowShown = lastRow != null && lastRow.index == info.totalItemsCount - 1,
        bottomEdge = if (lastRow == null) Int.MAX_VALUE else lastRow.offset + lastRow.size
    )
}

/**
 * The draft to put back in the composer, or null when there is nothing to
 * restore.
 *
 * The restore used to be a bare `{ … }` lambda literal that was never invoked, so
 * a saved draft silently vanished on re-open ("one Draft message I open in chat
 * Text field I cant see them it disappere"). Keeping the decision as a function
 * is what makes it testable off-device: an empty or already-loaded draft restores
 * nothing, and anything else is put back exactly once.
 */
internal fun restoredDraft(saved: String?, alreadyLoaded: Boolean): String? =
    when {
        alreadyLoaded -> null
        saved.isNullOrBlank() -> null
        else -> saved
    }

/** The visible rows in the shape [ChatZoom.anchorAt] takes. */
private fun LazyListState.zoomItems(): List<ChatZoom.Item> =
    layoutInfo.visibleItemsInfo.map { ChatZoom.Item(it.index, it.offset, it.size) }

/** Partial-text copy (#231). The message text is shown in a dialog inside a
 *  SelectionContainer: the system handles and the Copy/Share toolbar then work
 *  normally, and the chat keeps its own long-press behaviour instead of losing
 *  every contextual option. */
@Composable
internal fun TextCopyDialog(
    body: String,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_select_text)) },
        text = {
            // Plain selectable text, no outlined-field chrome: the platform
            // still raises its own handles/Copy toolbar inside the dialog.
            SelectionContainer {
                Text(body, style = MaterialTheme.typography.bodyLarge)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.chat_close)) }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ChatBubble(
    msg: Message,
    /**
     * Every picture the message carries. More than one draws a grid inside the
     * single bubble a multi-picture MMS gets (#398); one or none keeps the
     * ordinary [ImageBubble].
     */
    albumMessages: List<Message> = emptyList(),
    showTime: Boolean,
    senderName: String? = null,
    onTap: () -> Unit,
    onImageTap: (Message) -> Unit = {},
    onVideoTap: (Message) -> Unit = {},
    onContactTap: (Message) -> Unit = {},
    deliveryReports: Boolean,
    highlightLinks: Boolean,
    linkWarningEnabled: Boolean,
    hideLinks: Boolean,
    isUnlocked: Boolean,
    showSimIndicator: Boolean,
    /** The SIM the message went out on, when it can still be resolved. */
    simCard: SimCard? = null,
    isSelected: Boolean = false,
    animateIn: Boolean = false,
    position: BubblePosition = BubblePosition.SINGLE,
    onEntranceStart: () -> Unit = {},
    onLongPress: () -> Unit = {},
    onRetry: () -> Unit = {},
    onReact: (String) -> Unit = {},
    showReactionBar: Boolean = false,
    searchQuery: String? = null,
    isSearchFocus: Boolean = false,
    searchHighlightAlpha: Float = 0f,
    chatStyle: ChatStyle = ChatStyle.DEFAULT,
    deliveryIndicatorStyle: DeliveryIndicatorStyle = DeliveryIndicatorStyle.TEXT,
    bubbleMetaDisplay: BubbleMetaDisplay = BubbleMetaDisplay.TIME_AND_STATUS,
    showDetails: Boolean = false,
    onPhoneClick: (String, String) -> Unit = { _, _ -> },
    onQuoteClick: (String) -> Unit = {},
    note: String = "",
    onEditNote: () -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val outgoingBg = chatStyle.outgoingArgb?.let { Color(it) } ?: cs.waOutgoingBubble
    val outgoingInk = chatStyle.resolvedOutgoingTextArgb()?.let { Color(it) } ?: cs.waOnOutgoingBubble
    val incomingBg = chatStyle.incomingArgb?.let { Color(it) } ?: cs.waIncomingBubble
    val incomingInk = chatStyle.resolvedIncomingTextArgb()?.let { Color(it) } ?: cs.waOnIncomingBubble
    val baseFill = if (isSelected) cs.selectedBubble else if (msg.isMe) outgoingBg else incomingBg
    val isOutlinedBubble = chatStyle.shape.isOutlined && !isSelected
    val isGlassBubble = chatStyle.layoutMode == ChatLayoutMode.GLASS && !isSelected
    val isAccentBarBubble = chatStyle.layoutMode == ChatLayoutMode.ACCENT_BAR && !isSelected
    val bubbleAlpha = when {
        isSelected -> 1f
        isGlassBubble -> (chatStyle.bubbleAlphaPercent.coerceIn(45, 92) / 100f)
        else -> (chatStyle.bubbleAlphaPercent.coerceIn(45, 100) / 100f)
    }
    val customGradEnd = if (msg.isMe) chatStyle.outgoingGradientEndArgb else chatStyle.incomingGradientEndArgb
    val useGradientBubble = !isSelected && !isOutlinedBubble &&
        (customGradEnd != null || ((chatStyle.gradientBubbles || LocalGradientBubbles.current) && msg.isMe))
    val gradientPartnerColor = customGradEnd?.let { Color(it) } ?: baseFill.gradientPartner()
    val bubbleFill = when {
        isOutlinedBubble -> baseFill.copy(alpha = if (msg.isMe) 0.2f else 0.14f)
        bubbleAlpha < 0.99f -> baseFill.copy(alpha = bubbleAlpha)
        else -> baseFill
    }
    val explicitPerSideText = if (msg.isMe) chatStyle.outgoingTextCustomArgb != null || chatStyle.textArgb != null
    else chatStyle.incomingTextCustomArgb != null || chatStyle.textArgb != null
    val bubbleInk = when {
        isSelected -> cs.onSelectedBubble
        explicitPerSideText -> if (msg.isMe) outgoingInk else incomingInk
        isOutlinedBubble -> cs.onSurface
        useGradientBubble -> contrastInkForColors(baseFill, gradientPartnerColor)
        msg.isMe -> outgoingInk
        else -> incomingInk
    }
    val bubbleMetaInk = when {
        isSelected -> cs.onSelectedBubble.copy(alpha = 0.8f)
        chatStyle.metaCustomArgb != null -> Color(chatStyle.metaCustomArgb)
        else -> bubbleInk.copy(alpha = 0.68f)
    }
    val bubbleAccent = chatStyle.accentArgb?.let { Color(it) } ?: cs.primary
    val customBorderColor = chatStyle.borderArgb?.let { Color(it) } ?: bubbleAccent
    val context = LocalContext.current
    var pendingUrl by remember { mutableStateOf<String?>(null) }
    val isLockedAndHidden = msg.locked && !isUnlocked
    val displayBody = if (isLockedAndHidden) "@Lock" else msg.body
    // The bubble is aligned by logical Start/End, so "mine" sits on the physical
    // right in LTR and on the physical left in RTL. The reaction bar has to hug
    // the same outer edge as the bubble or it overflows the screen.
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val searchResultLabel = stringResource(R.string.chat_search_result)
    val slidePx = with(LocalDensity.current) { BubbleEntrance.SLIDE_DP.dp.toPx() }
    val bubbleReduceMotion = LocalReduceMotion.current
    val entrance = remember(msg.id) { Animatable(if (animateIn) 0f else 1f) }
    LaunchedEffect(msg.id) {
        if (animateIn) {
            onEntranceStart()
            android.util.Log.d("BubbleAnim", "entrance id=${msg.id} mine=${msg.isMe}")
            entrance.animateTo(
                1f,
                tween(BubbleEntrance.DURATION_MS, easing = Motion.emphasized(bubbleReduceMotion))
            )
        }
    }
    val parsedReply = remember(displayBody, isLockedAndHidden) {
        if (isLockedAndHidden) null else MessageReplyCodec.parse(displayBody)
    }
    val effectiveBody = parsedReply?.replyBody ?: displayBody
    val bodyText = rememberLinkedText(
        effectiveBody,
        highlightLinks && !isLockedAndHidden,
        hideLinks && !isLockedAndHidden,
        onLinkClick = { pendingUrl = it },
        onPhoneClick = if (isLockedAndHidden) null else onPhoneClick,
        textColor = bubbleInk,
        searchQuery = if (isLockedAndHidden) null else searchQuery,
        searchHighlightAlpha = searchHighlightAlpha,
        linkColorOverride = chatStyle.linkCustomArgb?.let { Color(it) }
    )
    // Content, not a direction computed here: each line is laid out in the
    // direction its own first strong character gives, which is what Google
    // Messages and Fossify do — mixing RTL prose with an LTR "11:24 PM" line
    // in one bubble only works if the base direction is resolved per line.
    // BubbleDirection reports those per-line directions for the regression
    // scripts; the paint itself is the platform's.
    val baseBodyStyle = MaterialTheme.typography.bodyLarge
    val fontScale = (chatStyle.fontScalePercent.coerceIn(75, 145) / 100f)
    val scaledFontSize = baseBodyStyle.fontSize * fontScale
    val lineHeightScale = (chatStyle.lineHeightPercent.coerceIn(100, 180) / 100f)
    val bodyStyle = baseBodyStyle.merge(
        TextStyle(
            color = bubbleInk,
            fontSize = scaledFontSize,
            lineHeight = scaledFontSize * lineHeightScale,
            fontWeight = if (chatStyle.fontWeightBold) FontWeight.SemiBold else baseBodyStyle.fontWeight,
            textDirection = TextDirection.Content
        )
    )
    LaunchedEffect(msg.id, displayBody) {
        val lines = BidiText.lines(displayBody)
            .joinToString(",") { if (it.direction == BidiText.Direction.RTL) "Rtl" else "Ltr" }
        android.util.Log.d("BubbleDirection", "id=${msg.id} dirs=$lines")
    }

    if (senderName != null && !msg.isMe) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
        ) {
            PersonAvatar(
                msg.address.ifBlank { senderName ?: "" },
                size = 18.dp
            )
            Spacer(Modifier.width(6.dp))
            Text(
                senderName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }

    val corners = chatStyle.resolvedCorners(position, msg.isMe)
    LaunchedEffect(msg.id, position) {
        android.util.Log.d(
            "BubbleShape",
            "id=${msg.id} position=$position mine=${msg.isMe} " +
                "topStart=${corners.topStart} topEnd=${corners.topEnd} " +
                "bottomStart=${corners.bottomStart} bottomEnd=${corners.bottomEnd}"
        )
    }

    pendingUrl?.let { url ->
        if (linkWarningEnabled) {
            LinkWarningDialog(
                url = url,
                onDismiss = { pendingUrl = null },
                onOpen = { pendingUrl = null; openUrl(context, url) }
            )
        } else {
            pendingUrl = null
            openUrl(context, url)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = entrance.value
                alpha = BubbleEntrance.alpha(p)
                scaleX = BubbleEntrance.scale(p)
                scaleY = BubbleEntrance.scale(p)
                translationX = BubbleEntrance.translationX(p, msg.isMe, slidePx)
                transformOrigin = TransformOrigin(
                    pivotFractionX = if (msg.isMe) 1f else 0f,
                    pivotFractionY = 1f
                )
            },
        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start
    ) {
        Column(horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start) {
            val barGapPx = with(LocalDensity.current) { 6.dp.roundToPx() }
            Layout(
                content = {
            Box {
                if (msg.mediaType == "video" && msg.mediaUri.isNotBlank()) {
                    VideoBubble(
                        uri = msg.mediaUri,
                        isMe = msg.isMe,
                        onClick = { onVideoTap(msg) },
                        onLongPress = onLongPress
                    )
                } else if (msg.mediaType == "image" && msg.mediaUri.isNotBlank()) {
                    Column(
                        horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start,
                        modifier = Modifier.combinedClickable(
                            // A tap on an image opens the full-screen preview;
                            // `onTap` alone only toggled link reveal, which an
                            // image has none of, so the tap did nothing visible.
                            onClick = { onImageTap(msg) },
                            onLongClick = { onLongPress() }
                        )
                    ) {
                        if (albumMessages.size > 1) {
                            AlbumGrid(
                                messages = albumMessages,
                                isMe = msg.isMe,
                                onImageTap = onImageTap,
                                onLongPress = onLongPress
                            )
                        } else {
                            ImageBubble(uri = msg.mediaUri, isMe = msg.isMe)
                        }
                        if (msg.body.isNotBlank()) {
                            Surface(
                                color = bubbleFill,
                                shape = chatStyle.shape.corners(BubblePosition.SINGLE, msg.isMe).toShape(),
                                border = when {
                                    isSearchFocus -> BorderStroke(2.dp, bubbleAccent.copy(alpha = searchHighlightAlpha))
                                    (chatStyle.borderEnabled || isOutlinedBubble) && !isSelected -> BorderStroke(
                                        1.75.dp,
                                        if (chatStyle.borderArgb != null || msg.isMe) customBorderColor else customBorderColor.copy(alpha = 0.7f)
                                    )
                                    else -> null
                                },
                                tonalElevation = 0.5.dp,
                                shadowElevation = 0.5.dp,
                                modifier = Modifier.widthIn(max = 260.dp).padding(top = 2.dp)
                                    .combinedClickable(
                                        onClick = { onTap() },
                                        onLongClick = { onLongPress() }
                                    )
                            ) {
                                val captionTime = formatTimeOnly(msg.timestamp, is24HourFormat(context)).inAppNumerals()
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    if (parsedReply != null) {
                                        InlineQuotedMessage(
                                            quote = parsedReply.quote,
                                            accentColor = bubbleAccent,
                                            textColor = bubbleInk,
                                            onClick = { onQuoteClick(parsedReply.quote) }
                                        )
                                    }
                                    Text(
                                        text = bodyText,
                                        style = bodyStyle,
                                        modifier = Modifier.semantics {
                                            if (isSearchFocus) contentDescription =
                                                A11y.describe(bodyText.text, searchResultLabel)
                                        }
                                    )
                                    Row(
                                        modifier = Modifier.padding(top = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = captionTime,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.5.sp,
                                                fontWeight = ChatMetaWeight
                                            ),
                                            color = bubbleMetaInk
                                        )
                                        if (msg.isMe) {
                                            DeliveryIndicator(
                                                rawStatus = msg.status,
                                                deliveryReports = deliveryReports,
                                                style = deliveryIndicatorStyle,
                                                textColor = bubbleMetaInk
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (msg.mediaType == MmsSupport.KIND_CONTACT && msg.mediaUri.isNotBlank()) {
                    ContactBubble(
                        uri = msg.mediaUri,
                        isMe = msg.isMe,
                        isSelected = isSelected,
                        onLongPress = onLongPress,
                        onClick = { onContactTap(msg) }
                    )
                } else if (msg.mediaType == "audio" && msg.mediaUri.isNotBlank()) {
                    VoiceBubble(
                        uri = msg.mediaUri,
                        isMe = msg.isMe,
                        isSelected = isSelected,
                        body = bodyText,
                        bodyStyle = bodyStyle,
                        onLongPress = { onLongPress() }
                    )
                } else {
                    val isLight = cs.background.luminance() > 0.5f
                    val useGradient = useGradientBubble
                    val bubbleShape = if (chatStyle.customCornerDp >= 0 || chatStyle.layoutMode == ChatLayoutMode.FLAT) {
                        corners.toShape()
                    } else {
                        chatStyle.shape.composeShape(position, msg.isMe)
                    }
                    val gradientPartner = gradientPartnerColor
                    val gradientMid = androidx.compose.ui.graphics.lerp(baseFill, gradientPartner, 0.48f)
                    val borderW = chatStyle.borderWidthDp.coerceIn(0.5f, 4f).dp
                    val bubbleBorder = when {
                        isSearchFocus -> BorderStroke(2.dp, bubbleAccent.copy(alpha = searchHighlightAlpha))
                        (chatStyle.borderEnabled || isGlassBubble) && !isSelected -> BorderStroke(
                            borderW,
                            if (chatStyle.borderArgb != null || msg.isMe) {
                                customBorderColor.copy(alpha = if (isGlassBubble) 0.55f else 1f)
                            } else {
                                customBorderColor.copy(alpha = if (isGlassBubble) 0.45f else 0.7f)
                            }
                        )
                        isOutlinedBubble -> BorderStroke(
                            borderW,
                            if (chatStyle.borderArgb != null || msg.isMe) customBorderColor else customBorderColor.copy(alpha = 0.55f)
                        )
                        isLight && !isSelected && !msg.isMe -> BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.48f))
                        isLight && !isSelected && msg.isMe -> BorderStroke(0.75.dp, bubbleAccent.copy(alpha = 0.16f))
                        else -> null
                    }
                    val maxBubbleDp = (380f * chatStyle.maxBubbleWidthPercent.coerceIn(55, 95) / 100f).dp
                    val cal = remember(context) { SettingsStore.calendarSystemOf(context) }
                    val inlineTime = (if (bubbleMetaDisplay == BubbleMetaDisplay.DATE_TIME_AND_STATUS) {
                        formatDateTime(msg.timestamp, DateStyle.Day, is24HourFormat(context), cal)
                    } else {
                        formatTimeOnly(msg.timestamp, is24HourFormat(context))
                    }).inAppNumerals()
                    val showStatusIndicator = msg.isMe && bubbleMetaDisplay != BubbleMetaDisplay.TIME_ONLY
                    val padH = chatStyle.bubblePaddingH.coerceIn(8, 22).dp
                    val padV = chatStyle.bubblePaddingV.coerceIn(4, 16).dp
                    val bubbleGradientBrush = remember(useGradient, baseFill, gradientMid, gradientPartner, bubbleAlpha) {
                        if (useGradient) {
                            Brush.linearGradient(
                                colors = listOf(
                                    baseFill.copy(alpha = bubbleAlpha),
                                    gradientMid.copy(alpha = bubbleAlpha),
                                    gradientPartner.copy(alpha = bubbleAlpha)
                                )
                            )
                        } else null
                    }
                    Column(horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start) {
                        Surface(
                            color = if (useGradient) Color.Transparent else bubbleFill,
                            shape = bubbleShape,
                            border = bubbleBorder,
                            tonalElevation = if (useGradient || isOutlinedBubble || isGlassBubble || chatStyle.layoutMode == ChatLayoutMode.FLAT) 0.dp else 0.5.dp,
                            shadowElevation = if (isLight && !isSelected && !isOutlinedBubble && chatStyle.layoutMode != ChatLayoutMode.FLAT) 1.5.dp else 0.dp,
                            modifier = Modifier
                                .widthIn(max = maxBubbleDp)
                                .then(
                                    if (bubbleGradientBrush != null) {
                                        Modifier.background(
                                            brush = bubbleGradientBrush,
                                            shape = bubbleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .combinedClickable(
                                    onClick = { onTap() },
                                    onLongClick = { onLongPress() }
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = if (isAccentBarBubble) Modifier.height(IntrinsicSize.Min) else Modifier
                            ) {
                                if (isAccentBarBubble) {
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 6.dp, top = 6.dp, bottom = 6.dp)
                                            .width(3.dp)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(bubbleAccent)
                                    )
                                }
                                Column(
                                    modifier = Modifier.padding(
                                        start = if (isAccentBarBubble) 8.dp else padH,
                                        end = padH,
                                        top = padV,
                                        bottom = (padV - 2.dp).coerceAtLeast(3.dp)
                                    ),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    if (parsedReply != null) {
                                        InlineQuotedMessage(
                                            quote = parsedReply.quote,
                                            accentColor = bubbleAccent,
                                            textColor = bubbleInk,
                                            backgroundColor = chatStyle.quoteBgCustomArgb?.let { Color(it) },
                                            onClick = { onQuoteClick(parsedReply.quote) }
                                        )
                                    }
                                    Text(
                                        text = bodyText,
                                        style = bodyStyle,
                                        modifier = Modifier.semantics {
                                            if (isSearchFocus) contentDescription =
                                                A11y.describe(bodyText.text, searchResultLabel)
                                        }
                                    )
                                    val showInlineMeta = when (chatStyle.metaPlacement) {
                                        BubbleMetaPlacement.AUTO, BubbleMetaPlacement.INSIDE -> true
                                        BubbleMetaPlacement.TAP_ONLY -> showDetails
                                        BubbleMetaPlacement.BELOW -> false
                                    }
                                    if (showInlineMeta) {
                                        Row(
                                            modifier = Modifier.padding(top = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = inlineTime,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.5.sp,
                                                    fontWeight = ChatMetaWeight
                                                ),
                                                color = bubbleMetaInk
                                            )
                                            if (showStatusIndicator) {
                                                DeliveryIndicator(
                                                    rawStatus = msg.status,
                                                    deliveryReports = deliveryReports,
                                                    style = deliveryIndicatorStyle,
                                                    textColor = bubbleMetaInk
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (chatStyle.metaPlacement == BubbleMetaPlacement.BELOW) {
                            Row(
                                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = inlineTime,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = ChatMetaWeight
                                    ),
                                    color = chatStyle.metaCustomArgb?.let { Color(it) } ?: cs.onSurfaceVariant
                                )
                                if (showStatusIndicator) {
                                    DeliveryIndicator(
                                        rawStatus = msg.status,
                                        deliveryReports = deliveryReports,
                                        style = deliveryIndicatorStyle,
                                        textColor = chatStyle.metaCustomArgb?.let { Color(it) } ?: cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                if (msg.starred) {
                    StarBadge(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                    )
                }

            }

                    AnimatedVisibility(
                        visible = showReactionBar && !isLockedAndHidden,
                        enter = fadeIn(motionTween(bubbleReduceMotion, Motion.DURATION_SHORT4)) +
                            scaleIn(
                                initialScale = 0.85f,
                                animationSpec = motionTween(bubbleReduceMotion, Motion.DURATION_SHORT4)
                            ),
                        exit = fadeOut(motionTween(bubbleReduceMotion, Motion.DURATION_SHORT4)) +
                            scaleOut(
                                targetScale = 0.85f,
                                animationSpec = motionTween(bubbleReduceMotion, Motion.DURATION_SHORT4)
                            )
                    ) {
                        ReactionBar(selected = msg.reactions.keys, onReact = onReact)
                    }
                }
            ) { measurables, constraints ->
                val bubble = measurables[0].measure(constraints)
                val bar = if (measurables.size > 1) measurables[1].measure(constraints) else null
                layout(bubble.width, bubble.height) {
                    bubble.place(0, 0)
                    bar?.let {
                        it.place(
                            reactionBarX(msg.isMe, isRtl, bubble.width, it.width),
                            -it.height - barGapPx
                        )
                    }
                }
            }

            if (!isLockedAndHidden && msg.reactions.isNotEmpty()) {
                ReactionChips(
                    reactions = msg.reactions,
                    modifier = Modifier.offset(y = (-6).dp)
                )
            }

            val isTextStyledBubble =
                !((msg.mediaType == "video" || msg.mediaType == "audio" || msg.mediaType == MmsSupport.KIND_CONTACT) && msg.mediaUri.isNotBlank()) &&
                    !(msg.mediaType == "image" && msg.mediaUri.isNotBlank() && msg.body.isBlank())
            // Keep MessageDetails.meta as the single owner for status resolution.
            val currentMeta = MessageDetails.meta(msg.status, deliveryReports)

            if (msg.status == "failed" && msg.isMe) {
                FailedMessageRow(
                    messageId = msg.id,
                    onRetry = onRetry
                )
            } else if (!isTextStyledBubble && (showTime || currentMeta != MessageDetails.Meta.KIND || msg.isMe)) {
                val time = formatTimeOnly(msg.timestamp, is24HourFormat(context))
                Surface(
                    color = cs.waDatePill,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(top = 3.dp, bottom = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = time,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = ChatMetaWeight
                            ),
                            color = cs.waCheckMuted
                        )
                        if (msg.isMe) {
                            DeliveryIndicator(
                                rawStatus = msg.status,
                                deliveryReports = deliveryReports,
                                style = deliveryIndicatorStyle,
                                textColor = cs.waCheckMuted
                            )
                        }
                    }
                }
            }

            if (!isLockedAndHidden && note.isNotBlank()) {
                val noteShape = if (msg.isMe) {
                    RoundedCornerShape(topStart = 14.dp, topEnd = 4.dp, bottomStart = 14.dp, bottomEnd = 14.dp)
                } else {
                    RoundedCornerShape(topStart = 4.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 14.dp)
                }
                val noteAccent = cs.tertiary
                Surface(
                    onClick = onEditNote,
                    shape = noteShape,
                    color = cs.surfaceContainerHigh,
                    tonalElevation = 1.dp,
                    border = BorderStroke(0.75.dp, noteAccent.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .widthIn(min = 96.dp, max = 272.dp)
                        .testTag("message_note_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .fillMaxHeight()
                                .background(noteAccent)
                        )
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.StickyNote2,
                                contentDescription = stringResource(R.string.chat_note_action),
                                tint = noteAccent,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(14.dp)
                            )
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = cs.onSurface,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


/**
 * X offset of the reaction bar inside the bubble's layout: it hugs the same
 * physical outer edge as the bubble. In LTR that is the right edge for an
 * outgoing bubble and the left edge for an incoming one; RTL is the mirror.
 * Without the mirror the bar kept its left edge on an incoming RTL bubble and
 * ran off the right side of the screen (issue #408).
 */
internal fun reactionBarX(isMe: Boolean, isRtl: Boolean, bubbleWidth: Int, barWidth: Int): Int =
    if (isMe != isRtl) bubbleWidth - barWidth else 0

/**
 * Whether the long-press bar belongs on this bubble.
 *
 * The bar acts on one message, so it is offered only while this bubble is the
 * whole selection: selecting a second message hides it (#5c7e694). A
 * multi-picture MMS is several rows behind one bubble and its long-press
 * selects all of them, so the bubble counts as one message (#364 M6) — asking
 * for a single row instead made albums unable to carry a reaction at all.
 */
internal fun bubbleIsTheWholeSelection(rowIds: List<Long>, selected: Collection<Long>): Boolean =
    rowIds.isNotEmpty() &&
        selected.size == rowIds.size &&
        rowIds.all { it in selected }
/** The tap-to-toggle emoji bar shown on a long-pressed message (issue #188). */
@Composable
internal fun ReactionBar(    selected: Set<String>,
    onReact: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cs.surfaceVariant,
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            MessageReactions.EMOJI.forEach { emoji ->
                val on = emoji in selected
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (on) cs.primaryContainer else Color.Transparent)
                        .clickable { onReact(emoji) }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
            }
        }
    }
}

/**
 * The single aggregate pill that straddles the bubble's bottom edge, the way a
 * reaction should look. A row of separate surfaces below the bubble read as
 * another message instead. Display-only — reactions change from the long-press
 * bar.
 */
@Composable
internal fun ReactionChips(
    reactions: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val ordered = MessageReactions.ordered(reactions)
    val total = ordered.sumOf { it.second }
    Surface(
        shape = RoundedCornerShape(50),
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outlineVariant),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            ordered.take(3).forEach { (emoji, _) ->
                Text(text = emoji, fontSize = 14.sp)
            }
            if (total > 1) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = total.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * #394: the marker on a starred bubble. A framed circle rather than a bare
 * glyph, so it reads as a badge pinned to the bubble's corner instead of
 * another word in the message. The description is on this node, not on the
 * icon inside it, so the badge reports its own size to accessibility.
 */
@Composable
internal fun StarBadge(
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val desc = stringResource(R.string.chat_message_starred)
    Surface(
        shape = CircleShape,
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outlineVariant),
        shadowElevation = 2.dp,
        modifier = modifier
            .size(20.dp)
            .semantics { contentDescription = desc }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    vm: AppViewModel,
    conversationId: Long,
    searchQuery: String? = null,
    focusMessageId: Long? = null,
    focusToken: Int = 0,
    onFocusMessageConsumed: () -> Unit = {},
    initialDraft: String = "",
    initialMedia: List<android.net.Uri> = emptyList(),
    initialStagedMedia: List<android.net.Uri> = emptyList(),
    onBack: () -> Unit,
    /**
     * Whether Back leaves the chat. A bubble whose "Close bubble with Back"
     * setting is off leaves Back to the platform, which collapses the expanded
     * bubble instead of the app swallowing the gesture (#441).
     */
    backHandled: Boolean = true,
    /**
     * Where the toolbar arrow goes in a bubble whose Back is left to the
     * platform. Null keeps the arrow on [onBack].
     */
    onOpenConversationList: (() -> Unit)? = null,
    onOpenDetails: () -> Unit = {},
    onAddPeople: () -> Unit = {},
    onInitialDraftConsumed: () -> Unit = {},
    onInitialMediaConsumed: () -> Unit = {},
    onInitialStagedMediaConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val toolbarFade = motionTween<Float>(reduceMotion, Motion.DURATION_SHORT4)
    val toolbarSlide = motionSpring<IntOffset>(reduceMotion)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    // Seeded from the conversation the list already read, so the header paints
    // the real avatar and name on the first frame. Starting at null showed a
    // placeholder silhouette and an empty title until the by-id flow answered.
    var convo by remember(conversationId) {
        mutableStateOf(vm.cachedConversation(conversationId))
    }
    LaunchedEffect(conversationId) {
        android.util.Log.d(
            "ChatHeader",
            "conversation=$conversationId seeded=${convo != null}"
        )
        vm.purgeExpiredChatMessages()
        vm.conversationById(conversationId).collect { convo = it }
    }
    val membershipRevision by vm.membershipRevision.collectAsState()
    var isGroupConversation by remember(conversationId, membershipRevision) {
        mutableStateOf(false)
    }
    LaunchedEffect(conversationId, membershipRevision) {
        isGroupConversation = vm.isGroup(conversationId)
    }
    val vmContacts by remember(vm) { vm.contacts }.collectAsState(initial = emptyList())
    val workNums = remember(vmContacts) {
        vmContacts.filter { it.workProfile }.map { phoneKey(it.number) }.toSet()
    }
    val listState = rememberLazyListState()
    // #348: pinch scales the message text and lets the bubbles re-lay out. The
    // zoom is remembered per conversation, in settings, so it survives leaving
    // the chat and an app restart.
    var zoom by rememberSaveable(conversationId) {
        mutableFloatStateOf(
            ChatZoom.fontScale(
                vm.debugChatZoom.takeIf { it > 0f } ?: vm.settings.chatZoomFor(conversationId)
            )
        )
    }
    val baseDensity = LocalDensity.current
    val zoomedDensity = remember(baseDensity, zoom) {
        Density(baseDensity.density, baseDensity.fontScale * ChatZoom.fontScale(zoom))
    }
    var anchorJob by remember { mutableStateOf<Job?>(null) }
    // Held outside the gesture handler: Compose restarts a `pointerInput` block
    // whenever its lambda changes, and this chat recomposes on every zoom step.
    val pinch = remember(conversationId) { ChatZoom.Pinch() }
    val pinchZoomEnabled = vm.settings.pinchZoomEnabled
    // Every row changes height when the scale changes, and the list keeps its
    // scroll offset, so the message under the fingers slides away. Re-anchor it:
    // note the row under the touch point, then scroll back so that same point of
    // that row is back under it once the new layout is in place.
    fun zoomAnchored(target: Float, y: Float) {
        if (target == zoom) return
        val anchor = ChatZoom.anchorAt(y, listState.zoomItems())
        zoom = target
        if (anchor == null) return
        anchorJob?.cancel()
        anchorJob = scope.launch {
            withFrameNanos { }
            val item = listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == anchor.index } ?: return@launch
            listState.scrollBy(
                ChatZoom.anchorScroll(
                    y, anchor, ChatZoom.Item(item.index, item.offset, item.size)
                )
            )
        }
    }
    // The pinch is handled here rather than with `Modifier.transformable`: a
    // lazy list's own scroll gesture gets pointer events first and consumes the
    // drag, which cancels a transform gesture for the whole touch sequence. A
    // real pinch almost always starts with one finger landing before the other,
    // so that cancellation was the norm and the chat only zoomed when both
    // fingers landed on the same frame (#348).
    //
    // So: watch in the Initial pass, measure the finger spread from the moment
    // the second finger lands (no zoom is lost to a slop gate), and consume the
    // two-finger events so the list cannot scroll out from under the gesture.
    // Single-finger events are left alone, and a two-finger drag that does not
    // change the spread is not consumed either, so it still scrolls.
    suspend fun PointerInputScope.pinchToZoom() {
        val slop = viewConfiguration.touchSlop
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val pressed = event.changes.filter { it.pressed }
                if (pressed.size != 2) {
                    pinch.clear()
                    continue
                }
                val a = pressed[0].position
                val b = pressed[1].position
                val spread = ChatZoom.spread(b.x - a.x, b.y - a.y)
                if (!pinch.tracking) {
                    pinch.begin(spread, zoom)
                    continue
                }
                if (abs(spread - pinch.startSpread) < slop) continue
                zoomAnchored(pinch.zoomFor(spread), (a.y + b.y) / 2f)
                event.changes.forEach { it.consume() }
            }
        }
    }
    LaunchedEffect(conversationId) {
        snapshotFlow { zoom }.collectLatest { value ->
            delay(400)
            vm.settings.setChatZoomFor(conversationId, ChatZoom.fontScale(value))
        }
    }
    DisposableEffect(conversationId) {
        onDispose { vm.settings.setChatZoomFor(conversationId, ChatZoom.fontScale(zoom)) }
    }
    // The whole thread loads up front. Chunking history made scrolling stop at
    // every page while opening a chat fired a burst of prepends that flickered
    // the list (#406, and the open-flicker report before it).
    var messagesLoaded by remember(conversationId) { mutableStateOf(false) }
    val messagesFlow = remember(conversationId) { vm.messages(conversationId) }
    val messages by messagesFlow.collectAsState(initial = emptyList())
    LaunchedEffect(messagesFlow) {
        messagesFlow.collect { messagesLoaded = true }
    }

    // Scheduled rows live in their own table, so they are merged into the list
    // by send time rather than read back as messages. A message that has not
    // fired yet has no row at all, which is why this cannot come from `messages`.
    val allScheduled by vm.scheduledMessages().collectAsState(initial = emptyList())
    val chatRows = rememberChatRows(messages, allScheduled, conversationId)
    // Row indices and message indices stop agreeing once pending rows are
    // interleaved, so map each row to its position in `messages` (or -1). Without
    // this a scheduled row above a message shifts every tail below it.
    val sentIndexAt = rememberSentIndexAt(chatRows)
    val lastSentRow = remember(chatRows, sentIndexAt) { sentIndexAt.indexOfLast { it >= 0 } }
    // In-chat search (from the overflow menu): matches this conversation only.
    var searchOpen by remember { mutableStateOf(false) }
    var chatQuery by remember { mutableStateOf("") }
    // The query driving the highlight: the in-chat search while it is open,
    // otherwise the query handed over from the home list. `activeSearch` is
    // trimmed so a query of only spaces behaves like no search at all.
    val activeSearch = remember(searchQuery, searchOpen, chatQuery) {
        (if (searchOpen) chatQuery else searchQuery)?.trim()?.takeIf { it.isNotEmpty() }
    }
    // The matches come from the whole thread, which the chat loads in full, so a
    // hit buried deep in its history is reachable from the home list too.
    val hideLinks = vm.settings.hideLinks
    val searchMatches by remember(conversationId, activeSearch, hideLinks) {
        if (activeSearch == null) flowOf(emptyList())
        else vm.messageIdsMatching(conversationId, activeSearch, hideLinks)
    }.collectAsState(initial = emptyList())
    // Which match is in focus: the newest one by default, moved by the
    // previous/next buttons. Stored as an id override rather than an index,
    // because an index shifts whenever the thread changes and the old
    // index-keyed effect snapped the view back to the hit (issue #284).
    var jumpTargetId by remember(conversationId) { mutableStateOf(focusMessageId) }
    var jumpNonce by remember(conversationId) { mutableIntStateOf(0) }
    var lastConsumedFocusToken by remember(conversationId) {
        mutableIntStateOf(if (focusMessageId != null) focusToken else -1)
    }
    var showStarredSheet by remember(conversationId) { mutableStateOf(false) }
    val starredCount = remember(messages) { messages.count { it.starred } }
    var focusedOverrideId by remember(activeSearch) { mutableStateOf<Long?>(null) }
    val focusedSearchId = jumpTargetId ?: focusedOverrideId ?: searchMatches.lastOrNull()
    val focusedMatchIndex = focusedSearchId?.let { searchMatches.indexOf(it) } ?: -1
    // A search hit is always a row already: the whole thread is loaded, so the
    // scroll and flash effects below never wait for older history to arrive.
    val focusedRowLoaded = focusedSearchId != null &&
        chatRows.any { focusedSearchId in it.messageIds() }
    fun navigateMatch(delta: Int) {
        if (searchMatches.isEmpty()) return
        val from = focusedMatchIndex.takeIf { it >= 0 } ?: -1
        focusedOverrideId = searchMatches[MessageSearch.step(from, delta, searchMatches.size)]
    }
    // Highest id already on screen when the chat was opened (or first loaded);
    // only newer arrivals play the entrance animation, so scrolling back and
    // forward never replays it.
    var entranceBaseline by remember(conversationId) { mutableStateOf(-1L) }
    val animatedIds = remember(conversationId) { mutableStateListOf<Long>() }
    LaunchedEffect(messages, messagesLoaded) {
        if (entranceBaseline < 0 && messagesLoaded) {
            entranceBaseline = messages.maxOfOrNull { it.id } ?: 0L
        }
    }
    // Read through the settings revision, not remembered once: a switch flipped
    // in Settings has to reach a chat that is already composed, or the chat
    // keeps saying "SMS" for messages that really were delivered.
    val settingsRevision by vm.settings.revision.collectAsState()
    val deliveryReports = remember(settingsRevision) { vm.deliveryReportsEnabled() }
    val deliveryIndicatorStyle = remember(settingsRevision) { vm.settings.deliveryIndicatorStyle }
    val bubbleMetaDisplay = remember(settingsRevision) { vm.settings.bubbleMetaDisplay }
    val chatWallpaperStyle = remember(settingsRevision) { vm.settings.chatWallpaperStyle }
    val quickTemplates = remember(settingsRevision) { vm.settings.quickTemplates }
    val chatStyle = remember(settingsRevision, conversationId) { vm.settings.effectiveChatStyleFor(conversationId) }
    val autoDeleteConfig = remember(settingsRevision, conversationId) { vm.settings.chatAutoDeleteFor(conversationId) }
    val msgSwipeEnabled = remember(settingsRevision) { vm.settings.messageSwipeEnabled }
    val msgSwipeLeft = remember(settingsRevision) { vm.settings.messageSwipeLeftAction }
    val msgSwipeRight = remember(settingsRevision) { vm.settings.messageSwipeRightAction }
    val msgSwipeHaptics = remember(settingsRevision) { vm.settings.messageSwipeHapticsEnabled }
    val msgTrayTrash = remember(settingsRevision) { vm.settings.messageSwipeTrayTrash }
    val msgTrayForever = remember(settingsRevision) { vm.settings.messageSwipeTrayDeleteForever }
    val msgTrayNote = remember(settingsRevision) { vm.settings.messageSwipeTrayNote }
    val isSavedMessages = remember(convo?.address) { SavedMessages.isSaved(convo?.address) }
    var showTemplatesSheet by remember { mutableStateOf(false) }
    var showChatStyleDialog by remember { mutableStateOf(false) }
    var showAssignCategoryDialog by remember { mutableStateOf(false) }
    var pendingReply by remember(conversationId) { mutableStateOf<PendingReply?>(null) }
    var excerptReplyTarget by remember { mutableStateOf<Message?>(null) }
    var tappedPhone by remember { mutableStateOf<Pair<String, String>?>(null) }
    var failedAlertSeeded by remember(conversationId) { mutableStateOf(false) }
    val seenFailedIds = remember(conversationId) { mutableSetOf<Long>() }
    val retryActionLabel = stringResource(R.string.send_fail_retry_action)
    LaunchedEffect(messages, conversationId) {
        val currentFailed = messages.filter { it.isMe && it.status == "failed" }
        if (!failedAlertSeeded) {
            // Seed with already-failed rows on open so opening an old chat does not spam snackbars.
            currentFailed.forEach { seenFailedIds.add(it.id) }
            failedAlertSeeded = true
            return@LaunchedEffect
        }
        val newlyFailed = currentFailed.firstOrNull { it.id !in seenFailedIds }
        if (newlyFailed != null) {
            currentFailed.forEach { seenFailedIds.add(it.id) }
            val reason = com.anindra.messages.sms.SmsSendTracker.failureReasonOf(context, newlyFailed.id)
                ?: com.anindra.messages.sms.SendFailureReason.GENERIC
            val detail = com.anindra.messages.sms.SmsSendTracker.failureDetailOf(context, newlyFailed.id)
            val reasonText = context.getString(reason.messageRes())
                .let { if (detail.isNotBlank()) "$it ($detail)" else it }
            val result = snackbarHostState.showSnackbar(
                message = context.getString(R.string.send_fail_snackbar, reasonText),
                actionLabel = retryActionLabel,
                duration = androidx.compose.material3.SnackbarDuration.Long
            )
            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                seenFailedIds.remove(newlyFailed.id)
                vm.retryMessage(newlyFailed.id)
            }
        }
    }
    var draft by remember { mutableStateOf("") }
    var draftLoaded by remember { mutableStateOf(false) }
    var showEmoji by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    // The attachment tray takes the keyboard's place rather than covering the
    // chat, so opening it dismisses the IME and closing it gives the field back.
    var attachOpen by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    // The contact card the user tapped, if any: it offers "add to contacts".
    var contactCard by remember { mutableStateOf<Message?>(null) }
    val fieldFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    // The keyboard's height while it is up. The tray takes this slot over, so
    // the composer keeps its place across the swap instead of being pushed by
    // both for a frame. The height comes from ImeGuard, not the raw report: an
    // OEM that overstates the inset would otherwise hand the tray a slot the
    // size of the window.
    val imeBottom = imeBottomDp()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // The keyboard's inset already covers the navigation bar's strip, and the
    // bar's own column pads that separately: without taking one out, the
    // composer floats a navigation bar above the keyboard.
    val keyboardInset = (imeBottom - navBottom).coerceAtLeast(0.dp)
    // Remember how tall this device's keyboard is. The tray replaces that slot,
    // so it is built to the same height and follows a resized keyboard (a taller
    // one in landscape, a different IME, the user's own height setting).
    var keyboardSlot by rememberSaveable { mutableFloatStateOf(0f) }
    // The IME's inset arrives in animation frames — the first ones describe a
    // half-open keyboard — so the height is read again once it has settled.
    // Every open re-reads it, which is what makes the tray follow a resized
    // keyboard instead of remembering the first one it ever saw.
    var imeSeen by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(imeBottom) { imeSeen = imeBottom.value }
    LaunchedEffect(imeBottom > 0.dp) {
        if (imeBottom <= 0.dp) return@LaunchedEffect
        delay(450)
        val settled = imeSeen - navBottom.value
        if (settled > 120f) keyboardSlot = settled
    }
    // Picked media waits here until the user sends it, so a picture can be
    // explained or dropped before it leaves — it is no longer sent on pick.
    val pendingMedia = remember { mutableStateListOf<Uri>() }

    // A voice note is recorded while the finger holds the mic, so the recorder
    // and the microphone grant have to outlive every recomposition of the row.
    val recorder = remember { VoiceRecorder(context) }
    val hasMicrophone = remember {
        context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_MICROPHONE)
    }
    var recordPermission by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }
    val recordPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        recordPermission = granted
        if (!granted) {
            Toast.makeText(
                context, context.getString(R.string.chat_voice_permission_denied), Toast.LENGTH_SHORT
            ).show()
        }
    }
    fun startVoiceNote(): Boolean {
        if (!recordPermission) {
            recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return false
        }
        val started = recorder.start() != null
        if (!started) {
            Toast.makeText(
                context, context.getString(R.string.chat_voice_start_failed), Toast.LENGTH_SHORT
            ).show()
        }
        return started
    }
    var recordingNow by remember { mutableStateOf(false) }
    var voiceLevel by remember { mutableStateOf(0f) }
    LaunchedEffect(recordingNow) {
        if (!recordingNow) {
            voiceLevel = 0f
            return@LaunchedEffect
        }
        // The disc breathes with what the microphone hears; ~12 Hz is enough for
        // a meter and cheap enough to run while a note is being spoken.
        while (true) {
            voiceLevel = recorder.level()
            delay(80)
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            // Leaving the chat must not leave a microphone open or a voice note
            // playing behind the inbox.
            recorder.cancel()
            VoicePlayback.release()
        }
    }

    val selectedMessageIds = remember { mutableStateListOf<Long>() }
    var textCopyMessage by remember { mutableStateOf<Message?>(null) }
    val selectionActive = selectedMessageIds.isNotEmpty()

    var cameraFileUri by remember { mutableStateOf<Uri?>(null) }

    var currentSimId by remember { mutableIntStateOf(vm.settings.simSubscriptionId) }
    var sims by remember { mutableStateOf(emptyList<SimCard>()) }
    // The cap belongs to the line, not to the chat: switching SIM has to
    // re-read the profile instead of keeping the first line's length.
    val voiceMaxSeconds = remember(currentSimId) { vm.voiceNoteMaxSeconds() }

    var numberIsBlocked by remember { mutableStateOf(false) }
    var showBlockedDialog by remember { mutableStateOf(false) }
    // Reactions carry an SMS fallback, so they are only offered where a message
    // could actually be sent: a dialable address that is not blocked. Otherwise
    // an alphanumeric sender ID (or a blocked number) got a reaction whose
    // fallback could never go out.
    val canReact = remember(convo, numberIsBlocked, isSavedMessages) {
        val addr = convo?.address ?: ""
        !isSavedMessages && addr.isNotBlank() && isPhoneNumber(addr) && !numberIsBlocked
    }
    var showPermanentDeleteDialog by remember { mutableStateOf(false) }

    var forwardingMessageIds by remember { mutableStateOf<List<Long>>(emptyList()) }
    var showForwardPicker by remember { mutableStateOf(false) }

    var detailsMessage by remember { mutableStateOf<Message?>(null) }
    var noteTargetMessage by remember { mutableStateOf<Message?>(null) }
    var trashMessageTarget by remember { mutableStateOf<Message?>(null) }
    var permanentDeleteMessageTarget by remember { mutableStateOf<Message?>(null) }
    var swipedMessageId by remember { mutableStateOf<Long?>(null) }
    val hapticFeedback = LocalHapticFeedback.current
    var reminderTargetMessage by remember { mutableStateOf<Message?>(null) }
    var customReminderMessage by remember { mutableStateOf<Message?>(null) }
    // The row the viewer is showing, not just its URI: Save writes the
    // picture through the same message-id path the selection toolbar uses, and
    // each album picture is a row of its own (#398).
    var previewImage by remember { mutableStateOf<Message?>(null) }
    var playingVideo by remember { mutableStateOf<Message?>(null) }

    val delayedSendsMap by vm.delayedSends.collectAsState()
    val delayedSend = delayedSendsMap[conversationId]
    val sendCountdown = delayedSend?.remainingSeconds ?: 0

    var showSchedulePicker by remember { mutableStateOf(false) }
    var scheduleStep by remember { mutableStateOf("date") }
    var scheduledDateMillis by remember { mutableStateOf<Long?>(null) }
    var scheduledHour by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    var scheduledMinute by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MINUTE)) }

    // SIM management
    var retryingMessageId by remember { mutableStateOf(-1L) }
    var showRetrySimPicker by remember { mutableStateOf(false) }

    val phoneStatePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sims = SimCards.load(context).filter { it.slotIndex >= 0 }.sortedBy { it.slotIndex }
            if (sims.isNotEmpty() && sims.none { it.subscriptionId == currentSimId }) {
                currentSimId = sims.first().subscriptionId
                vm.settings.simSubscriptionId = currentSimId
            }
        }
    }

    // Message locking
    var unlockedIds by remember { mutableStateOf(setOf<Long>()) }
    val activity = context as? androidx.fragment.app.FragmentActivity
    val biometricExecutor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { biometricExecutor.shutdown() }
    }
    DisposableEffect(convo?.address) {
        val address = convo?.address
        com.anindra.messages.sms.ForegroundTracker.openConversation(address)
        onDispose { com.anindra.messages.sms.ForegroundTracker.closeConversation(address) }
    }

    fun cycleSim() {
        val next = SimSwitcher.next(currentSimId, sims) ?: return
        currentSimId = next.subscriptionId
        vm.settings.simSubscriptionId = next.subscriptionId
        val name = simName(next)
        val label = if (name != null) String.format("%s · SIM %s", name, next.slotIndex + 1) else String.format(context.getString(R.string.settings_sim_label), next.slotIndex + 1)
        Toast.makeText(context, context.getString(R.string.chat_sending_via, label), Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(Unit, convo?.preferredSubId) {
        sims = SimCards.load(context).filter { it.slotIndex >= 0 }.sortedBy { it.slotIndex }
        val preferred = convo?.preferredSubId ?: -1
        if (preferred != -1 && sims.any { it.subscriptionId == preferred }) {
            currentSimId = preferred
        } else if (sims.isNotEmpty() && sims.none { it.subscriptionId == currentSimId }) {
            currentSimId = sims.first().subscriptionId
            vm.settings.simSubscriptionId = currentSimId
        }
        if (sims.isEmpty() &&
            context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED) {
            phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraFileUri?.let { pendingMedia.add(it) }
        }
    }

    // Each picker is launched with a filter, and each result is checked against
    // it: a provider may ignore the hint, and a tile that says "gallery" must
    // not quietly attach a clip.
    fun accept(uris: List<android.net.Uri>, kind: AttachKind): List<android.net.Uri> {
        val (right, wrong) = uris.partition { uri ->
            kind.accepts(context.contentResolver.getType(uri))
        }
        if (wrong.isNotEmpty()) {
            Toast.makeText(context, context.getString(kind.rejection), Toast.LENGTH_SHORT).show()
        }
        return right
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        accept(uris, AttachKind.IMAGE)
            .filter { it !in pendingMedia }
            .forEach { pendingMedia.add(it) }
    }

    // Video keeps its own launcher: the gallery action is limited to pictures,
    // and a clip travels as a video MMS part (#461).
    val videoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { accept(listOf(it), AttachKind.VIDEO) }
            ?.filter { it !in pendingMedia }
            ?.forEach { pendingMedia.add(it) }
    }

    // Audio files are picked through the document picker: the photo picker only
    // offers images and video, and this has to reach music and recordings.
    val audioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { accept(listOf(it), AttachKind.AUDIO) }
            ?.filter { it !in pendingMedia }
            ?.forEach { pendingMedia.add(it) }
    }

    // A contact leaves as a vCard attachment, so the receiving phone shows a
    // contact it can save. The picker only has to hand back a contact id.
    val contactLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickContact()
    ) { uri ->
        if (uri != null) {
            val picked = ContactShare.read(context, uri)
            val card = picked?.takeIf { ContactShare.isSendable(it.second) }
                ?.let { (name, number) -> ContactShare.writeCard(context, name, number) }
            if (card != null) {
                vm.sendMediaMessage(conversationId, card, "", MmsSupport.KIND_CONTACT)
            } else {
                Toast.makeText(
                    context,
                    context.getString(R.string.chat_contact_unavailable),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // A device without a camera app, a photo picker, a document picker or a
    // contact picker throws instead of opening anything: an unhandled
    // ActivityNotFoundException crashed the chat the moment that tile was
    // tapped, which is how an AVD with the camera package removed behaved.
    fun launchOrExplain(messageRes: Int, launch: () -> Unit) {
        try {
            launch()
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(context, context.getString(messageRes), Toast.LENGTH_SHORT).show()
        }
    }

    fun leaveChat() {
        vm.saveDraftAndMaybeTrash(conversationId, draft.trim())
        onBack()
    }

    /**
     * A bubble that leaves Back to the platform has no system route to the
     * conversation list, so its toolbar arrow opens the list in place (#441).
     */
    fun openConversationList() {
        vm.saveDraftAndMaybeTrash(conversationId, draft.trim())
        val toList = onOpenConversationList
        if (toList != null) toList() else onBack()
    }

    /** Sends the pictures waiting in the composer. The draft rides along as
     *  the first picture's caption, which is how a text+photo message is sent. */
    fun sendPendingMedia() {
        if (pendingMedia.isEmpty()) return
        val addr = convo?.address ?: ""
        if (vm.isNumberBlocked(addr)) {
            showBlockedDialog = true
            return
        }
        if (addr.isBlank()) return
        val caption = draft.trim()
        val awaiting = pendingMedia.toList()
        // One send for all of them: they leave in a single PDU, so the recipient
        // sees one message with several pictures rather than one each (#364).
        vm.sendMediaAlbum(conversationId, awaiting, caption) { stored ->
            // A send that stored nothing leaves the tray and the caption alone,
            // so the user can retry (#364).
            if (stored == 0) return@sendMediaAlbum
            pendingMedia.clear()
            draft = ""
            vm.saveDraft(conversationId, "")
            showEmoji = false
        }
    }

    fun toggleSelection(id: Long) {
        if (id in selectedMessageIds) selectedMessageIds.remove(id) else selectedMessageIds.add(id)
    }

    /** A multi-picture album is one message, so it is selected as a whole. */
    fun toggleRowSelection(ids: List<Long>) {
        if (ids.isEmpty()) return
        if (ids.all { it in selectedMessageIds }) selectedMessageIds.removeAll(ids.toSet())
        else selectedMessageIds.addAll(ids)
    }

    fun clearSelection() {
        selectedMessageIds.clear()
    }

    /**
     * Toggle a local reaction and mirror it to the other side as readable text.
     * SMS cannot carry a reaction, so the recipient sees `Reacted 👍 to "..."`;
     * the emoji on this device is what actually changes.
     */
    fun applyReaction(msg: Message, emoji: String) {
        val wasPresent = msg.reactions.containsKey(emoji)
        vm.setReactions(msg.id, MessageReactions.toggle(msg.reactions, emoji))
        // The fallback is our app-to-app protocol; with no body to quote there is
        // nothing for the other side to attach the reaction to, so it stays local.
        val snippet = MessageReactions.quote(msg.body)
        if (snippet.isNotBlank()) {
            val body = if (wasPresent) {
                com.anindra.messages.data.ReactionFallback.remove(emoji, snippet)
            } else {
                com.anindra.messages.data.ReactionFallback.add(emoji, snippet)
            }
            vm.sendReactionFallback(conversationId, body)
        }
        clearSelection()
    }

    /** Select every unlocked message so bulk actions cannot trash locked ones. */
    fun selectAllMessages() {
        val locked = messages.filter { it.locked }.map { it.id }.toSet()
        selectedMessageIds.clear()
        selectedMessageIds.addAll(
            SelectionToolbar.selectAllCandidates(selectionGroups(messages), locked)
        )
    }

    /** Partial-text copy (#231). A dialog is used instead of turning the bubble
     *  into a selection surface: that mode swallowed the long-press and left the
     *  user with no visible way back. Opening is deferred a frame so the
     *  dropdown's dismiss click cannot land on the new dialog's scrim. */
    fun startTextSelection(id: Long) {
        val msg = messages.firstOrNull { it.id == id } ?: return
        clearSelection()
        scope.launch {
            delay(150)
            textCopyMessage = msg
        }
    }

    fun saveMessageImages(ids: List<Long>) {
        vm.saveMessageImages(ids)
        clearSelection()
    }

    fun selectedText(): String {
        val byId = messages.associateBy { it.id }
        return selectedMessageIds
            .mapNotNull { byId[it] }
            .joinToString("\n") { m ->
                val hidden = MessageLockState.isHidden(m.locked, m.id, unlockedIds)
                when {
                    hidden -> "@Lock"
                    vm.settings.hideLinks -> hideUrls(m.body)
                    else -> m.body
                }
            }
    }

    fun copySelection() {
        val text = selectedText()
        if (text.isNotBlank()) {
            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText(context.getString(R.string.chat_messages_label), text))
            Toast.makeText(context, context.getString(R.string.chat_copied), Toast.LENGTH_SHORT).show()
        }
    }

    fun starSelection() {
        val targets = messages.filter { it.id in selectedMessageIds }
        if (targets.isEmpty()) return
        val star = targets.any { !it.starred }
        vm.setStarred(targets.map { it.id }, star)
        clearSelection()
        Toast.makeText(
            context,
            context.getString(if (star) R.string.chat_starred else R.string.chat_unstarred),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun forwardSelection() {
        val ids = messages.filter { it.id in selectedMessageIds }.map { it.id }
        if (ids.isEmpty()) return
        if (!vm.settings.forwardingEnabled) {
            // The toolbar offers Forward whatever the setting says, so a policy
            // that turns forwarding off has to say so. Swallowing the tap here is
            // what made the button look broken.
            Toast.makeText(context, context.getString(R.string.settings_forwarding_subtitle), Toast.LENGTH_SHORT).show()
            return
        }
        forwardingMessageIds = ids
        showForwardPicker = true
    }

    fun shareSelection() {
        val text = selectedText()
        if (text.isNotBlank()) {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(send, context.getString(R.string.chat_share)))
        }
    }

    fun deleteSelection() {
        val ids = selectedMessageIds.toList()
        if (ids.isEmpty()) return
        clearSelection()
        if (vm.settings.permanentDeleteEnabled) {
            ids.forEach { vm.deleteMessageForever(it) }
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = if (ids.size == 1) context.getString(R.string.chat_message_deleted) else String.format(context.getString(R.string.chat_messages_deleted), ids.size),
                    duration = SnackbarDuration.Short
                )
            }
        } else {
            ids.forEach { vm.deleteMessage(it) }
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = if (ids.size == 1) context.getString(R.string.chat_message_deleted) else String.format(context.getString(R.string.chat_messages_deleted), ids.size),
                    actionLabel = context.getString(R.string.action_undo),
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) {
                    ids.forEach { vm.restoreMessage(it) }
                }
            }
        }
    }

    fun lockUnlockSelection() {
        val targets = messages.filter { it.id in selectedMessageIds }
        if (targets.isEmpty()) return
        if (targets.any { !it.locked }) {
            targets.forEach { vm.setLocked(it.id, true) }
            unlockedIds = MessageLockState.onLock(unlockedIds, targets.map { it.id })
            Toast.makeText(context, context.getString(R.string.chat_locked), Toast.LENGTH_SHORT).show()
            clearSelection()
        } else if (activity != null) {
            val biometricManager = BiometricManager.from(activity)
            val canAuth = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            if (canAuth == BiometricManager.BIOMETRIC_SUCCESS) {
                val authCipher = MessageLockCrypto.newAuthCipher()
                val prompt = BiometricPrompt(activity, biometricExecutor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            // Tie the unlock to the authenticated Keystore key: a
                            // crypto operation with the CryptoObject cipher proves the
                            // user actually authenticated, instead of trusting a
                            // boolean that UI-hooking tools can flip.
                            val cipher = result.cryptoObject?.cipher
                            val authenticated = cipher == null || MessageLockCrypto.proveAuth(cipher)
                            activity.runOnUiThread {
                                if (authenticated) {
                                    targets.forEach { vm.setLocked(it.id, false) }
                                    unlockedIds = MessageLockState.onUnlock(unlockedIds, targets.map { it.id })
                                }
                            }
                        }
                    })
                val info = BiometricPrompt.PromptInfo.Builder()
                    .setTitle(context.getString(R.string.lock_unlock_title))
                    .setSubtitle(context.getString(R.string.lock_auth_subtitle))
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                    .build()
                if (authCipher != null) {
                    prompt.authenticate(info, BiometricPrompt.CryptoObject(authCipher))
                } else {
                    prompt.authenticate(info)
                }
            } else {
                targets.forEach { vm.setLocked(it.id, false) }
                unlockedIds = MessageLockState.onUnlock(unlockedIds, targets.map { it.id })
            }
            clearSelection()
        }
    }

    // Registered last so it is the innermost handler: while the preview is up,
    // back closes it instead of leaving the chat.
    BackHandler(enabled = previewImage != null) { previewImage = null }
    BackHandler(enabled = backHandled, onBack = ::leaveChat)
    // Registered after leave-chat so it wins: the last enabled handler is the
    // one Compose calls, and the tray is a keyboard replacement, not a screen.
    BackHandler(enabled = attachOpen) { attachOpen = false }
    BackHandler(enabled = selectionActive) { clearSelection() }
    BackHandler(enabled = searchOpen) {
        searchOpen = false
        chatQuery = ""
    }

    // Bottom on load + new messages. Int.MAX_VALUE clamps to the last row, so the newest
    // message is brought into view even before layout has counted the freshly added row.
    // A focused search hit wins: the chat opens on it, and next/previous moves it.
    var hasScrolledToBottom by remember(conversationId) { mutableStateOf(false) }
    var scrolledToFocusedId by remember(conversationId) { mutableStateOf<Long?>(null) }
    var userDraggedList by remember(conversationId) { mutableStateOf(false) }
    val newestId = messages.lastOrNull()?.id
    LaunchedEffect(focusMessageId, focusToken) {
        if (focusMessageId != null &&
            (focusMessageId != jumpTargetId || focusToken != lastConsumedFocusToken)
        ) {
            lastConsumedFocusToken = focusToken
            scrolledToFocusedId = null
            jumpTargetId = focusMessageId
            jumpNonce++
        }
    }
    // Keyed on the message id, not its row index: new arrivals shift the index
    // but not the id, so this fires once when a hit takes focus instead of
    // snapping the view back on every later change.
    LaunchedEffect(focusedSearchId, focusedRowLoaded, jumpNonce) {
        val id = focusedSearchId ?: return@LaunchedEffect
        if (scrolledToFocusedId == id) return@LaunchedEffect
        val target = chatRows.indexOfFirst { id in it.messageIds() }
        if (target >= 0) {
            val isJump = jumpTargetId == id
            if (isJump && !reduceMotion && hasScrolledToBottom &&
                abs(target - listState.firstVisibleItemIndex) <= 40
            ) {
                listState.animateScrollToItem(target)
            } else {
                listState.scrollToItem(target)
            }
            hasScrolledToBottom = true
            // Hold position after jumping to a starred message once the flash clears.
            if (isJump) userDraggedList = true
            scrolledToFocusedId = id
        }
    }
    LaunchedEffect(newestId) {
        if (focusedSearchId == null && newestId != null) {
            listState.scrollToItem(Int.MAX_VALUE)
            hasScrolledToBottom = true
        }
    }
    // Retry once if the first scroll raced the layout pass.
    LaunchedEffect(messages.size) {
        if (!hasScrolledToBottom && messages.isNotEmpty() && focusedSearchId == null) {
            delay(80)
            listState.scrollToItem(Int.MAX_VALUE)
            hasScrolledToBottom = true
        }
    }
    // A picture row has no height until Coil decodes it, so the list grows
    // after the scroll above already reached what was then the bottom. Follow
    // that growth, but only while the user is still parked at the bottom.
    // Keyed on newestId so each arrival opens its own window: keying it on the
    // conversation alone meant a picture arriving seconds after the chat
    // settled found every window expired and left only its upper part showing.
    // A reveal grows the row it belongs to; the follow effect below must not
    // read that as "the user left the bottom" (ChatScrollFollow).
    var lastRevealAt by remember(conversationId) { mutableLongStateOf(0L) }
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collect {
            if (it is DragInteraction.Start) userDraggedList = true
        }
    }
    // Park the list on the newest row, and keep it there while the content settles.
    //
    // scrollToItem(Int.MAX_VALUE) is clamped to the rows laid out *so far*, so a
    // first pass over a list that has not composed yet scrolls nowhere. The old
    // version snapped on every layout change for a fixed four seconds, which was
    // a race: a slow first query (300 rows landing on a busy database) outlived
    // the window and the chat opened at the top of the loaded window. It now
    // re-snaps only while the newest row is still off screen, and stops as soon
    // as it is — which also ends the run of snaps that made the list twitch after
    // a picture finished decoding.
    LaunchedEffect(conversationId, newestId, focusedSearchId) {
        if (focusedSearchId != null || newestId == null) return@LaunchedEffect
        withTimeoutOrNull(10_000L) {
            snapshotFlow { listState.bottomSnapshot() }.collect { snapshot ->
                val info = listState.layoutInfo
                if (snapshot.totalItems == 0) return@collect
                val mayFollow = ChatScrollFollow.mayFollowBottom(
                    android.os.SystemClock.uptimeMillis(), lastRevealAt
                )
                if (!mayFollow) {
                    android.util.Log.d(
                        "ChatScroll",
                        "reveal changed the row height; bottom follow held back"
                    )
                }
                if (!userDraggedList && mayFollow) {
                    val inset = info.viewportEndOffset - info.afterContentPadding
                    if (snapshot.lastRowShown && snapshot.bottomEdge <= inset + 1) {
                        hasScrolledToBottom = true
                    } else {
                        listState.scrollToItem(Int.MAX_VALUE)
                    }
                }
            }
        }
    }
    val chatLifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(conversationId, messages.size) {
        if (messages.isNotEmpty() &&
            chatLifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
        ) {
            vm.markRead(conversationId)
            com.anindra.messages.sms.NotificationHelper.clearConversationNotification(
                context, conversationId
            )
        }
    }

    // The search hit flashes like a settings jump: fade in, hold, fade out, so
    // it points at the message without painting it permanently.
    var searchFlashOn by remember(conversationId, activeSearch, jumpTargetId, jumpNonce) { mutableStateOf(false) }
    val searchFlashAlpha by animateFloatAsState(
        targetValue = if (searchFlashOn) 1f else 0f,
        animationSpec = motionTween(
            reduceMotion,
            if (searchFlashOn) Motion.DURATION_MEDIUM2 else Motion.DURATION_LONG1
        ),
        label = "chat-search-flash"
    )
    LaunchedEffect(activeSearch, focusedSearchId, focusedRowLoaded, jumpTargetId, jumpNonce) {
        val isJump = jumpTargetId != null && focusedSearchId == jumpTargetId
        if ((activeSearch == null && !isJump) || focusedSearchId == null || !focusedRowLoaded) {
            searchFlashOn = false
            return@LaunchedEffect
        }
        delay(if (reduceMotion) 0L else 150L)
        searchFlashOn = true
        delay(if (reduceMotion) 3500L else 1900L)
        searchFlashOn = false
        if (isJump) {
            delay(if (reduceMotion) 0L else Motion.DURATION_LONG1.toLong())
            jumpTargetId = null
            onFocusMessageConsumed()
        }
    }
    LaunchedEffect(conversationId) {
        vm.markRead(conversationId)
        vm.setViewedConversation(conversationId)
        com.anindra.messages.sms.NotificationHelper.clearConversationNotification(
            context, conversationId
        )
        draftLoaded = false
    }
    DisposableEffect(conversationId) {
        onDispose {
            // Closes the exit-animation window the script measures: this must happen
            // after the transition, never in the same frame as the route change.
            android.util.Log.d("NavTransition", "chat closed")
            vm.setViewedConversation(0L)
        }
    }
    // Content handed over by an external share, handled in one effect so the text
    // and the media are read from the same composition. Sharing text with an
    // image makes the text that image's caption, not a second message, so it is
    // never also left in the composer. Both are cleared through the consume
    // callbacks, which re-runs this effect with nothing to do.
    LaunchedEffect(conversationId, initialDraft, initialMedia) {
        if (initialMedia.isNotEmpty()) {
            // Several shared pictures are one message with one caption, the same
            // way the composer sends them.
            vm.sendMediaAlbum(conversationId, initialMedia, initialDraft)
            onInitialMediaConsumed()
            onInitialDraftConsumed()
        } else if (initialDraft.isNotBlank()) {
            draft = initialDraft
            onInitialDraftConsumed()
        }
    }
    LaunchedEffect(conversationId, initialStagedMedia) {
        if (initialStagedMedia.isNotEmpty()) {
            initialStagedMedia.filter { it !in pendingMedia }.forEach { pendingMedia.add(it) }
            onInitialStagedMediaConsumed()
        }
    }
    LaunchedEffect(convo) {
        val current = convo
        val restored = restoredDraft(current?.draft, draftLoaded)
        if (restored != null) draft = restored
        if (current != null && !draftLoaded) {
            draftLoaded = true
            numberIsBlocked = vm.isNumberBlocked(current.address)
        }
    }

    // The tray is drawn (or still fading out) and therefore owns the keyboard's
    // slot right now. Read off the animation itself, so the composer keeps
    // clearing nothing until the tray has actually left.
    val tray = remember { MutableTransitionState(false) }
    tray.targetState = attachOpen && !selectionActive
    val trayOnScreen = tray.currentState || tray.targetState
    // The tray just closed to give the field back, and the keyboard is on its
    // way up. Until it arrives the composer holds the slot the tray vacated —
    // without this it drops to the bottom of the window for a frame and climbs
    // back with the keyboard, which is the flicker this is here to stop.
    var keyboardSwap by remember { mutableStateOf(false) }
    LaunchedEffect(imeBottom, keyboardSlot) {
        // Hold the vacated slot until the keyboard has actually arrived. Any
        // positive inset is only the first frame of its animation, and clearing
        // on it dropped the composer to a partial height on a tall tray.
        if (imeBottom > 0.dp && imeBottom.value + 1f >= keyboardSlot) keyboardSwap = false
    }
    LaunchedEffect(keyboardSwap) {
        if (!keyboardSwap) return@LaunchedEffect
        // Focus was asked for but no keyboard ever came: stop holding the slot.
        delay(1200)
        keyboardSwap = false
    }
    // What the composer clears: nothing while the tray holds the slot, the
    // keyboard's own height while it returns, the guarded inset otherwise.
    val composerInset = when {
        trayOnScreen -> 0.dp
        keyboardSwap -> maxOf(keyboardInset, keyboardSlot.dp)
        else -> keyboardInset
    }
    LaunchedEffect(imeBottom, navBottom, keyboardSlot, attachOpen, keyboardSwap) {
        android.util.Log.d(
            "AttachTrayHeight",
            "ime=${imeBottom.value} nav=${navBottom.value} inset=${keyboardInset.value} " +
                "slot=$keyboardSlot composer=${composerInset.value} " +
                "open=$attachOpen swap=$keyboardSwap"
        )
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            val topBarMode = when {
                selectionActive -> "select"
                searchOpen -> "search"
                else -> "normal"
            }
            AnimatedContent(
                targetState = topBarMode,
                transitionSpec = {
                    (fadeIn(toolbarFade) +
                        slideInVertically(
                            animationSpec = toolbarSlide,
                            initialOffsetY = { -it / 4 }
                        )) togetherWith
                        (fadeOut(toolbarFade) +
                            slideOutVertically(
                                animationSpec = toolbarSlide,
                                targetOffsetY = { it / 4 }
                            ))
                },
                label = stringResource(R.string.access_chat_top_bar)
            ) { mode ->
            when (mode) {
            "select" -> {
                val saveTargets = SelectionToolbar.saveTargets(messages, selectedMessageIds)
                val saveTarget = saveTargets.firstOrNull()
                    ?.let { SelectionToolbar.saveTargetFor(it.mediaType) }
                val singleReplyable = messages.singleOrNull { it.id in selectedMessageIds }
                    ?.takeIf { it.body.isNotBlank() && !it.locked }
                val lockedIds = messages.filter { it.locked }.map { it.id }.toSet()
                val selectableIds = SelectionToolbar.selectAllCandidates(selectionGroups(messages), lockedIds)
                val allSelected = SelectionToolbar.isAllSelected(selectedMessageIds, selectableIds)
                MessageSelectionToolbar(
                    count = selectedMessageIds.size,
                    allLocked = messages.filter { it.id in selectedMessageIds }.all { it.locked },
                    allStarred = messages.filter { it.id in selectedMessageIds }
                        .let { sel -> sel.isNotEmpty() && sel.all { it.starred } },
                    totalSelectableCount = selectableIds.size,
                    allSelected = allSelected,
                    onSelectAll = { selectAllMessages() },
                    onDeselectAll = { clearSelection() },
                    onSelectText = messages.firstOrNull { it.id in selectedMessageIds }
                        ?.takeIf { it.body.isNotBlank() }
                        ?.let { m -> { startTextSelection(m.id) } },
                    saveTarget = saveTarget,
                    saveCount = saveTargets.size,
                    onSaveMedia = { saveMessageImages(saveTargets.map { it.id }) },
                    onClose = { clearSelection() },
                    onCopy = { copySelection() },
                    onForward = { forwardSelection() },
                    onToggleStar = { starSelection() },
                    onShare = { shareSelection() },
                    onViewDetails = {
                        detailsMessage = messages.firstOrNull { it.id in selectedMessageIds }
                        clearSelection()
                    },
                    onRemind = {
                        reminderTargetMessage = messages.firstOrNull { it.id in selectedMessageIds }
                        clearSelection()
                    },
                    onNote = messages.singleOrNull { it.id in selectedMessageIds }
                        ?.takeIf { !it.locked }
                        ?.let { target ->
                            {
                                noteTargetMessage = target
                                clearSelection()
                            }
                        },
                    onReply = singleReplyable?.let { target ->
                        {
                            val snippet = MessageReplyCodec.makeSnippet(target.body, isExcerpt = false)
                            if (snippet.isNotEmpty()) {
                                pendingReply = PendingReply(target.id, snippet, isExcerpt = false)
                                fieldFocus.requestFocus()
                            }
                            clearSelection()
                        }
                    },
                    onReplyExcerpt = singleReplyable?.let { target ->
                        {
                            excerptReplyTarget = target
                            clearSelection()
                        }
                    },
                    onDelete = { deleteSelection() },
                    onLockUnlock = { lockUnlockSelection() }
                )
            }
            "search" -> {
                ChatSearchBar(
                    query = chatQuery,
                    onQueryChange = { chatQuery = it },
                    matchIndex = focusedMatchIndex,
                    matchCount = searchMatches.size,
                    onPrevious = { navigateMatch(-1) },
                    onNext = { navigateMatch(1) },
                    onClose = { searchOpen = false; chatQuery = "" }
                )
            }
            else -> {
    val workProfile = convo?.let { c ->
        val key = phoneKey(c.address)
        key.isNotEmpty() && key in workNums
    } ?: false

            ChatTopBar(
                convo = convo,
                workProfile = workProfile,
                sims = sims,
                currentSimId = currentSimId,
                menuOpen = menuOpen,
                numberIsBlocked = numberIsBlocked,
                blockingEnabled = vm.settings.blockingEnabled,
                sendCountdown = sendCountdown,
                isSavedMessages = isSavedMessages,
                isFavorite = convo?.isFavorite == true,
                autoDeleteConfig = autoDeleteConfig,
                starredCount = starredCount,
                messageCount = if (messages.isNotEmpty()) messages.size else (convo?.messageCount ?: 0),
                containerColorOverride = chatStyle.topBarBgCustomArgb?.let { Color(it) },
                onToggleFavorite = if (isSavedMessages) null else {
                    {
                        val next = convo?.isFavorite != true
                        vm.setConversationFavorite(conversationId, next)
                        Toast.makeText(
                            context,
                            context.getString(if (next) R.string.convo_favorited else R.string.convo_unfavorited),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onOpenStarred = { showStarredSheet = true },
                onBack = ::openConversationList,
                onOpenDetails = onOpenDetails,
                onOpenStyle = { showChatStyleDialog = true },
                onAssignCategory = if (isSavedMessages) null else {
                    { showAssignCategoryDialog = true }
                },
                onMenuToggle = { menuOpen = true },
                onMenuDismiss = { menuOpen = false },
                onSimSelect = { simId, label ->
                    currentSimId = simId
                    vm.settings.simSubscriptionId = simId
                    Toast.makeText(context, context.getString(R.string.chat_sending_via, label), Toast.LENGTH_SHORT).show()
                },
                onArchive = {
                    vm.archiveConversation(conversationId)
                    Toast.makeText(context, context.getString(R.string.chat_archived), Toast.LENGTH_SHORT).show()
                    onBack()
                },
                onDelete = {
                    if (vm.settings.permanentDeleteEnabled) {
                        if (vm.settings.permanentDeleteWarn) {
                            showPermanentDeleteDialog = true
                        } else {
                            vm.deleteConversation(conversationId)
                            onBack()
                        }
                    } else {
                        vm.deleteConversation(conversationId)
                        Toast.makeText(context, context.getString(R.string.chat_moved_to_trash), Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                onBlock = {
                    convo?.address?.let { addr ->
                        vm.blockNumber(addr)
                        Toast.makeText(context, context.getString(R.string.chat_moved_to_spam), Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                onUnblock = {
                    convo?.address?.let { addr ->
                        vm.unblockNumber(addr)
                        numberIsBlocked = false
                        Toast.makeText(context, context.getString(R.string.chat_number_unblocked), Toast.LENGTH_SHORT).show()
                    }
                },
                onAddPeople = onAddPeople,
                onSearch = { searchOpen = true; chatQuery = "" }
            )
            }
            }
            }
        },
        bottomBar = {
            val frostedBottom = LocalFrostedBars.current || chatStyle.composerStyle == ComposerVisualStyle.GLASS
            val barCs = MaterialTheme.colorScheme
            val customComposerBg = chatStyle.composerBgCustomArgb?.let { Color(it) }
            val barModifier = when {
                chatStyle.composerStyle == ComposerVisualStyle.TRANSPARENT -> Modifier
                customComposerBg != null -> Modifier.background(
                    if (frostedBottom) customComposerBg.copy(alpha = 0.90f) else customComposerBg
                )
                frostedBottom -> Modifier.background(
                    Brush.verticalGradient(
                        colors = listOf(
                            barCs.chatBar.copy(alpha = 0.96f),
                            barCs.chatBar
                        )
                    )
                )
                else -> Modifier.background(barCs.background)
            }
            val isCompactComposer = chatStyle.composerStyle == ComposerVisualStyle.COMPACT_BAR
            Column(
                barModifier
                    .then(if (isCompactComposer) Modifier.padding(vertical = 0.dp) else Modifier.padding(vertical = 2.dp))
                    .navigationBarsPadding()
            ) {
                if (frostedBottom) {
                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = barCs.outlineVariant.copy(alpha = 0.45f)
                    )
                }
                AnimatedVisibility(
                    visible = showEmoji && !selectionActive,
                    enter = if (reduceMotion) fadeIn(tween(0))
                    else fadeIn(motionTween(false, Motion.DURATION_SHORT4)) +
                        expandVertically(
                            animationSpec = motionSpring(false),
                            expandFrom = Alignment.Top
                        ),
                    exit = if (reduceMotion) fadeOut(tween(0))
                    else fadeOut(motionTween(false, Motion.DURATION_SHORT4)) +
                        shrinkVertically(
                            animationSpec = motionSpring(false),
                            shrinkTowards = Alignment.Top
                        )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        EMOJIS.forEach { e ->
                            Text(
                                e,
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier
                                    .clickable { draft += e }
                                    .padding(6.dp)
                            )
                        }
                    }
                }
                if (pendingMedia.isNotEmpty()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pendingMedia.forEach { uri ->
                            // A clip has no frame to draw without a video
                            // decoder, so it shows a play tile instead of a
                            // blank box.
                            val isVideo = remember(uri) {
                                context.contentResolver.getType(uri)?.startsWith("video/") == true
                            }
                            Box(Modifier.size(72.dp)) {
                                if (isVideo) {
                                    Box(
                                        Modifier
                                            .matchParentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = stringResource(R.string.chat_media_video),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                } else {
                                    coil3.compose.AsyncImage(
                                        model = uri,
                                        contentDescription = stringResource(R.string.access_photo),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Box(
                                    Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f))
                                        .clickable { pendingMedia.remove(uri) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.common_close),
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                val chatAddress = convo?.address ?: ""
                if (SavedMessages.canCompose(chatAddress)) {
                    AnimatedVisibility(
                        visible = delayedSend != null,
                        enter = expandVertically(motionSpring(reduceMotion)) + fadeIn(motionTween(reduceMotion, Motion.DURATION_SHORT4)),
                        exit = shrinkVertically(motionSpring(reduceMotion)) + fadeOut(motionTween(reduceMotion, Motion.DURATION_SHORT4))
                    ) {
                        delayedSend?.let { item ->
                            DelayedSendBanner(
                                item = item,
                                onSendNow = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    vm.sendDelayedNow(conversationId)
                                },
                                onCancel = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val canceled = vm.cancelDelayedSend(conversationId)
                                    if (draft.isBlank() && !canceled.isNullOrEmpty()) {
                                        draft = canceled
                                        vm.saveDraft(conversationId, canceled)
                                    }
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.chat_delayed_canceled_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }
                    pendingReply?.let { reply ->
                        ReplyPreviewBar(
                            reply = reply,
                            onDismiss = { pendingReply = null },
                            accentColorOverride = chatStyle.accentArgb?.let { Color(it) }
                        )
                    }
                    InputBar(
                        draft = draft,
                        placeholder = stringResource(
                            if (isSavedMessages) R.string.saved_messages_placeholder
                            else R.string.text_placeholder
                        ),
                        replyQuotePrefix = pendingReply?.let { "${MessageReplyCodec.PREFIX}${it.snippet}" } ?: "",
                        sims = if (isSavedMessages) emptyList() else sims,
                        currentSimId = currentSimId,
                        onCycleSim = { cycleSim() },
                        onDraftChange = { draft = it },
                        hasAttachments = pendingMedia.isNotEmpty(),
                        onSend = {
                            if (pendingMedia.isNotEmpty()) {
                                sendPendingMedia()
                            } else {
                                val text = draft.trim()
                                if (text.isNotEmpty()) {
                                    val addr = convo?.address ?: ""
                                    if (!isSavedMessages && vm.isNumberBlocked(addr)) {
                                        showBlockedDialog = true
                                        return@InputBar
                                    }
                                    if (addr.isBlank()) return@InputBar
                                    val outgoing = pendingReply?.let {
                                        MessageReplyCodec.encode(it.snippet, text)
                                    } ?: text
                                    if (!isSavedMessages && vm.settings.delayedSendingEnabled && vm.settings.delaySeconds > 0) {
                                        vm.queueDelayedSend(
                                            conversationId = conversationId,
                                            body = outgoing,
                                            subId = currentSimId,
                                            delaySeconds = vm.settings.delaySeconds
                                        )
                                    } else {
                                        vm.send(conversationId, outgoing, currentSimId)
                                    }
                                    pendingReply = null
                                    vm.saveDraft(conversationId, "")
                                    draft = ""
                                    showEmoji = false
                                }
                            }
                        },
                        schedulingEnabled = !isSavedMessages && vm.settings.scheduledMessagesEnabled,
                        onSchedule = {
                            val text = draft.trim()
                            if (text.isNotEmpty()) {
                                val addr = convo?.address ?: ""
                                if (vm.isNumberBlocked(addr)) {
                                    showBlockedDialog = true
                                    return@InputBar
                                }
                                if (addr.isBlank()) return@InputBar
                                scheduleStep = "date"
                                showSchedulePicker = true
                            }
                        },
                        onEmojiToggle = {
                            attachOpen = false
                            showEmoji = !showEmoji
                        },
                        onAttach = {
                            if (attachOpen) {
                                attachOpen = false
                                // The keyboard is coming back, so hold its slot
                                // from the moment the tray starts leaving.
                                keyboardSwap = true
                                fieldFocus.requestFocus()
                            } else {
                                attachOpen = true
                                keyboardSwap = false
                                showEmoji = false
                                // Clearing the whole focus owner, not just this
                                // requester: that is what drops the IME, and the
                                // tray then grows into the space it left.
                                focusManager.clearFocus()
                                keyboard?.hide()
                            }
                        },
                        attachOpen = attachOpen,
                        fieldFocusRequester = fieldFocus,
                        onFieldFocus = {
                            // Tapping the field while the tray is open is the
                            // other way back to typing: close the tray into the
                            // keyboard rather than past it.
                            if (attachOpen) {
                                attachOpen = false
                                keyboardSwap = true
                            }
                        },
                        // While the tray holds the keyboard's slot the composer
                        // must not reserve an inset as well, or the tray lands on
                        // top of it.
                        composerBottomInset = composerInset,
                        // With MMS off the plus has nothing to open, so the
                        // emoji button uses its slot when the setting is on.
                        // The microphone goes with the tray because a voice
                        // note is an MMS attachment.
                        showEmojiButton = vm.settings.emojiButtonEnabled,
                        attachEnabled = false,
                        voiceEnabled = false,
                        onOpenTemplates = { showTemplatesSheet = true },
                        voiceMaxSeconds = voiceMaxSeconds,
                        onVoiceStart = { startVoiceNote() },
                        onVoiceFinish = {
                            when (val finished = recorder.finish()) {
                                is VoiceRecorder.FinishResult.Recorded -> {
                                    val note = finished.note
                                    vm.sendMediaMessage(conversationId, note.uri, "", "audio")
                                    android.util.Log.d(
                                        "VoiceNote",
                                        "sent bytes=${note.bytes} durationMs=${note.durationMs} mime=${VoiceNotePolicy.MIME}"
                                    )
                                }
                                VoiceRecorder.FinishResult.TooShort -> {
                                    android.util.Log.d("VoiceNote", "finish tooShort")
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.chat_voice_too_short),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                VoiceRecorder.FinishResult.Failed -> {
                                    android.util.Log.d("VoiceNote", "finish failed")
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.chat_voice_start_failed),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        onVoiceCancel = { recorder.cancel() },
                        voiceLevel = voiceLevel,
                        onRecordingChanged = { recordingNow = it },
                        suggestions = emptyList(),
                        onSuggestion = {},
                        accentColorOverride = (chatStyle.sendButtonBgCustomArgb ?: chatStyle.accentArgb)?.let { Color(it) }
                    )
                } else {
                    AlphanumericNotice(address = chatAddress)
                }
                AnimatedVisibility(
                    visibleState = tray,
                    // No growth animation: the tray takes the keyboard's height
                    // in the same frame the keyboard's inset is released, so the
                    // composer does not ride up and back down while they swap.
                    // It leaves quickly, before the returning keyboard reaches
                    // it, instead of hanging over the keys for a few frames.
                    enter = if (reduceMotion) fadeIn(tween(0))
                    else fadeIn(motionTween(false, Motion.DURATION_SHORT4)),
                    exit = if (reduceMotion) fadeOut(tween(0))
                    else fadeOut(tween(90))
                ) {
                    AttachTray(
                        cameraLabel = stringResource(R.string.chat_media_camera),
                        cameraIcon = Icons.Rounded.CameraAlt,
                        onCamera = {
                            attachOpen = false
                            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
                            val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
                            cameraFileUri = FileProvider.getUriForFile(
                                context, "${context.packageName}.fileprovider", file
                            )
                            launchOrExplain(R.string.chat_camera_unavailable) {
                                cameraLauncher.launch(cameraFileUri!!)
                            }
                        },
                        keyboardHeight = keyboardSlot.takeIf { it > 0f }?.dp,
                        actions = listOf(
                            AttachAction(
                                label = stringResource(R.string.chat_media_gallery),
                                icon = Icons.Rounded.Image
                            ) {
                                attachOpen = false
                                launchOrExplain(R.string.chat_gallery_unavailable) {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            },
                            AttachAction(
                                label = stringResource(R.string.chat_media_video),
                                icon = Icons.Rounded.Videocam
                            ) {
                                attachOpen = false
                                launchOrExplain(R.string.chat_gallery_unavailable) {
                                    videoLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                }
                            },
                            AttachAction(
                                label = stringResource(R.string.chat_media_audio),
                                icon = Icons.Rounded.Audiotrack
                            ) {
                                attachOpen = false
                                launchOrExplain(R.string.chat_gallery_unavailable) {
                                    audioLauncher.launch(arrayOf("audio/*"))
                                }
                            },
                            AttachAction(
                                label = stringResource(R.string.chat_media_location),
                                icon = Icons.Rounded.LocationOn
                            ) {
                                attachOpen = false
                                showLocationDialog = true
                            },
                            AttachAction(
                                label = stringResource(R.string.chat_media_contact),
                                icon = Icons.Rounded.Person
                            ) {
                                attachOpen = false
                                launchOrExplain(R.string.chat_contact_unavailable) {
                                    contactLauncher.launch(null)
                                }
                            }
                        )
                    )
                }
            }
        }
    ) { padding ->
        val sheetReduceMotion = LocalReduceMotion.current
        val sheetRadius = containerRadius(reduceMotion = sheetReduceMotion)
        val frostedBars = LocalFrostedBars.current
        val globalWallpaper = LocalWallpaperConfig.current
        val effectiveWallpaper = if (chatStyle.wallpaper.hasVisual) chatStyle.wallpaper else globalWallpaper
        val floatingDateEnabled = LocalFloatingDatePill.current
        LaunchedEffect(selectionActive) {
            if (selectionActive) swipedMessageId = null
        }
        LaunchedEffect(listState, swipedMessageId) {
            if (swipedMessageId == null) return@LaunchedEffect
            val startIndex = listState.firstVisibleItemIndex
            val startOffset = listState.firstVisibleItemScrollOffset
            snapshotFlow {
                listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
            }.collect { (idx, off) ->
                if (idx != startIndex || kotlin.math.abs(off - startOffset) > 16) {
                    swipedMessageId = null
                }
            }
        }
        val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
        val listContentPadding = if (frostedBars) {
            PaddingValues(
                start = 12.dp + padding.calculateLeftPadding(layoutDirection),
                end = 12.dp + padding.calculateRightPadding(layoutDirection),
                top = 12.dp + padding.calculateTopPadding(),
                bottom = 12.dp + padding.calculateBottomPadding()
            )
        } else {
            PaddingValues(horizontal = 12.dp, vertical = 12.dp)
        }
        Box(
            Modifier
                .fillMaxSize()
                .then(if (frostedBars) Modifier else Modifier.padding(padding))
                .clip(RoundedCornerShape(sheetRadius))
                .containerRise()
        ) {
            if (effectiveWallpaper.hasVisual) {
                WallpaperLayer(
                    config = effectiveWallpaper,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (chatStyle.bgColorCustomArgb != null || chatStyle.bgGradientEndArgb != null) {
                val bgStart = chatStyle.bgColorCustomArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.background
                val bgEnd = chatStyle.bgGradientEndArgb?.let { Color(it) }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (bgEnd != null) {
                                Modifier.background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
                            } else {
                                Modifier.background(bgStart)
                            }
                        )
                )
            } else {
                WhatsAppWallpaperBackground(
                    modifier = Modifier.fillMaxSize(),
                    style = chatWallpaperStyle
                )
            }
            val revealed = remember { mutableStateListOf<Long>() }
            CompositionLocalProvider(LocalDensity provides zoomedDensity) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    // Off means the handler is not installed, so two fingers
                    // scroll the list instead of being captured by the zoom.
                    .pointerInput(conversationId, pinchZoomEnabled) {
                        if (pinchZoomEnabled) pinchToZoom()
                    }
                    .pointerInput(conversationId) {
                        detectTapGestures(
                            onDoubleTap = { offset ->
                                zoomAnchored(ChatZoom.doubleTapTarget(zoom), offset.y)
                            }
                        )
                    },
                contentPadding = listContentPadding,
                verticalArrangement = Arrangement.spacedBy(chatStyle.messageGapDp.coerceIn(1, 14).dp)
            ) {
                itemsIndexed(chatRows, key = { _, row -> row.key }) { idx, row ->
                    if (row is ChatRow.Pending) {
                        ScheduledBubble(
                            scheduled = row.scheduled,
                            onCancel = { vm.cancelScheduledMessage(row.scheduled.id) },
                            showSimIndicator = vm.settings.showSimIndicator,
                            simCard = sims.firstOrNull {
                                it.subscriptionId == row.scheduled.subId
                            }
                        )
                        return@itemsIndexed
                    }
                    val msg = row.firstMessage() ?: return@itemsIndexed
                    val rowIds = row.messageIds()
                    // A multi-picture MMS is one message stored as a row per
                    // picture; the bubble draws them together (#398).
                    val albumMessages = (row as? ChatRow.Album)?.messages.orEmpty()
                    val prevRow = chatRows.getOrNull(idx - 1)
                    val prev = prevRow?.firstMessage()
                    val groupStart = prev == null || startsNewGroup(prev, msg)
                    val isLastMessage = idx == lastSentRow
                    val isRevealed = rowIds.any { it in revealed }

                    // Bubbles glide into place on send/receive instead of the
                    // list jumping a row.
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .animateItem(
                                placementSpec = motionSpring<IntOffset>(LocalReduceMotion.current)
                            )
                    ) {
                        if (groupStart) {
                            val dateLabel = formatGroupLabel(
                                msg.timestamp,
                                is24HourFormat(context),
                                stringResource(R.string.time_yesterday),
                                SettingsStore.calendarSystemOf(context)
                            ).inAppNumerals()
                            Box(
                                Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when (chatStyle.dateDividerStyle) {
                                    DateDividerStyle.LINE -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                                        ) {
                                            HorizontalDivider(
                                                modifier = Modifier.weight(1f),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                            )
                                            Text(
                                                dateLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = ChatMetaWeight),
                                                color = chatStyle.metaCustomArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            HorizontalDivider(
                                                modifier = Modifier.weight(1f),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                            )
                                        }
                                    }
                                    DateDividerStyle.MINIMAL -> {
                                        Text(
                                            dateLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = ChatMetaWeight),
                                            color = chatStyle.metaCustomArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    else -> {
                                        val isLightChat = MaterialTheme.colorScheme.background.luminance() > 0.5f
                                        Surface(
                                            color = MaterialTheme.colorScheme.waDatePill,
                                            shape = RoundedCornerShape(12.dp),
                                            border = if (isLightChat) {
                                                BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f))
                                            } else null,
                                            shadowElevation = if (isLightChat) 1.5.dp else 0.5.dp
                                        ) {
                                            Text(
                                                dateLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = ChatMetaWeight
                                                ),
                                                color = MaterialTheme.colorScheme.waOnDatePill,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        SwipeableMessageItem(
                            enabled = msgSwipeEnabled && !selectionActive && !msg.locked,
                            isMe = msg.isMe,
                            canReply = msg.body.isNotBlank() && !msg.locked && SavedMessages.canCompose(convo?.address ?: ""),
                            hasBody = msg.body.isNotBlank(),
                            isRevealed = swipedMessageId == msg.id,
                            leftAction = msgSwipeLeft,
                            rightAction = msgSwipeRight,
                            hapticsEnabled = msgSwipeHaptics,
                            showTrayNote = msgTrayNote,
                            showTrayTrash = msgTrayTrash,
                            showTrayDeleteForever = msgTrayForever,
                            onRevealChange = { open ->
                                swipedMessageId = when {
                                    open -> msg.id
                                    swipedMessageId == msg.id -> null
                                    else -> swipedMessageId
                                }
                            },
                            onReply = {
                                val snippet = MessageReplyCodec.makeSnippet(msg.body, isExcerpt = false)
                                if (snippet.isNotEmpty()) {
                                    pendingReply = PendingReply(msg.id, snippet, isExcerpt = false)
                                    fieldFocus.requestFocus()
                                }
                            },
                            onAddNote = { noteTargetMessage = msg },
                            onMoveToTrash = { trashMessageTarget = msg },
                            onDeleteForever = { permanentDeleteMessageTarget = msg },
                            onToggleStar = {
                                val next = !msg.starred
                                vm.setStarred(listOf(msg.id), next)
                                Toast.makeText(
                                    context,
                                    context.getString(if (next) R.string.chat_starred else R.string.chat_unstarred),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onCopy = {
                                val text = if (vm.settings.hideLinks) hideUrls(msg.body) else msg.body
                                if (text.isNotBlank()) {
                                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    cm.setPrimaryClip(android.content.ClipData.newPlainText(context.getString(R.string.chat_messages_label), text))
                                    Toast.makeText(context, context.getString(R.string.chat_copied), Toast.LENGTH_SHORT).show()
                                }
                            },
                            onForward = {
                                if (!vm.settings.forwardingEnabled) {
                                    Toast.makeText(context, context.getString(R.string.settings_forwarding_subtitle), Toast.LENGTH_SHORT).show()
                                } else {
                                    forwardingMessageIds = listOf(msg.id)
                                    showForwardPicker = true
                                }
                            }
                        ) {
                        ChatBubble(
                            msg = msg,
                            albumMessages = albumMessages,
                            showTime = isLastMessage || isRevealed,
                            // Only a group needs a sender: in a 1:1 chat there is
                            // only one other person and the header names them.
                            senderName = if (isGroupConversation && !msg.isMe) {
                                val sender = msg.address.ifBlank { convo?.address ?: "" }
                                vm.contactNameFor(sender) ?: formatPhoneNumber(sender)
                            } else {
                                null
                            },
                            onTap = {
                                if (swipedMessageId != null) {
                                    swipedMessageId = null
                                } else if (selectionActive) {
                                    toggleRowSelection(rowIds)
                                } else {
                                    lastRevealAt = android.os.SystemClock.uptimeMillis()
                                    detailsMessage = msg
                                }
                            },
                            // Selection still wins over the preview, otherwise a
                            // tap while selecting would open a full-screen view
                            // instead of marking the message.
                            onImageTap = { picture ->
                                if (selectionActive) toggleRowSelection(rowIds)
                                else previewImage = picture
                            },
                            onVideoTap = { clip ->
                                if (selectionActive) toggleRowSelection(rowIds)
                                else playingVideo = clip
                            },
                            onContactTap = { card ->
                                if (selectionActive) toggleRowSelection(rowIds)
                                else contactCard = card
                            },
                            deliveryReports = deliveryReports,
                            highlightLinks = vm.settings.highlightLinks,
                            linkWarningEnabled = vm.settings.linkOpenWarningEnabled,
                            hideLinks = vm.settings.hideLinks,
                            isUnlocked = rowIds.any { it in unlockedIds },
                            showSimIndicator = vm.settings.showSimIndicator,
                            simCard = sims.firstOrNull { it.subscriptionId == msg.subId },
                            isSelected = rowIds.all { it in selectedMessageIds },
                            searchQuery = if (msg.id == focusedSearchId) activeSearch else null,
                            isSearchFocus = msg.id == focusedSearchId,
                            searchHighlightAlpha = if (msg.id == focusedSearchId) searchFlashAlpha else 0f,
                            position = run {
                                val sentIdx = sentIndexAt.getOrNull(idx) ?: -1
                                if (sentIdx in messages.indices) bubblePosition(messages, sentIdx)
                                else BubblePosition.SINGLE
                            },
                            animateIn = BubbleEntrance.shouldAnimate(
                                msg.id, entranceBaseline, msg.id in animatedIds,
                                reduceMotion = LocalReduceMotion.current
                            ),
                            onEntranceStart = { if (msg.id !in animatedIds) animatedIds.add(msg.id) },
                            onLongPress = { toggleRowSelection(rowIds) },
                            onReact = { emoji -> applyReaction(msg, emoji) },
                            showReactionBar = canReact &&
                                bubbleIsTheWholeSelection(rowIds, selectedMessageIds),
                            onRetry = { vm.retryMessage(msg.id) },
                            chatStyle = chatStyle,
                            deliveryIndicatorStyle = deliveryIndicatorStyle,
                            bubbleMetaDisplay = bubbleMetaDisplay,
                            showDetails = isRevealed,
                            onPhoneClick = { raw, dialable ->
                                if (selectionActive) toggleRowSelection(rowIds)
                                else tappedPhone = raw to dialable
                            },
                            onQuoteClick = { quote ->
                                val sentIdx = sentIndexAt.getOrNull(idx) ?: -1
                                if (sentIdx in messages.indices) {
                                    val targetIdx = MessageReplyCodec.findTargetIndex(messages, sentIdx, quote)
                                    if (targetIdx in messages.indices) {
                                        scrolledToFocusedId = null
                                        jumpTargetId = messages[targetIdx].id
                                        jumpNonce++
                                    }
                                }
                            },
                            note = remember(settingsRevision, msg.id) { vm.settings.messageNoteFor(msg.id) },
                            onEditNote = { noteTargetMessage = msg }
                        )
                        }
                    }
                }
            }
            }
            // Floating scroll date pill that appears while scrolling and fades out when idle.
            if (floatingDateEnabled && chatRows.isNotEmpty()) {
                var showDatePill by remember { mutableStateOf(false) }
                val firstVisibleIdx by remember { derivedStateOf { listState.firstVisibleItemIndex } }
                val isScrolling = listState.isScrollInProgress
                LaunchedEffect(isScrolling) {
                    if (isScrolling) {
                        showDatePill = true
                    } else if (showDatePill) {
                        delay(1100L)
                        showDatePill = false
                    }
                }
                val activeDateLabel = remember(firstVisibleIdx, chatRows) {
                    val row = chatRows.getOrNull(firstVisibleIdx.coerceIn(0, chatRows.lastIndex))
                    val ts = row?.firstMessage()?.timestamp
                        ?: (row as? ChatRow.Pending)?.scheduled?.timestamp
                        ?: 0L
                    if (ts > 0L) {
                        val cal = SettingsStore.calendarSystemOf(context)
                        formatDate(ts, DateStyle.Day, cal)
                    } else {
                        ""
                    }
                }
                AnimatedVisibility(
                    visible = showDatePill && activeDateLabel.isNotEmpty(),
                    enter = fadeIn(tween(150)) + slideInVertically(initialOffsetY = { -it / 2 }),
                    exit = fadeOut(tween(260)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = (if (frostedBars) padding.calculateTopPadding() else 0.dp) + 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                        tonalElevation = 4.dp,
                        shadowElevation = 2.dp,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = activeDateLabel.inAppNumerals(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            // The pinch has no other feedback, so a pill says where the zoom is
            // and gives one tap back to 100% (a second pinch to undo is the
            // "takes too much work" part).
            if (!ChatZoom.isDefault(zoom)) {
                Surface(
                    onClick = { zoom = ChatZoom.DEFAULT },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 12.dp, top = 8.dp)
                        .semantics {
                            contentDescription = context.getString(
                                R.string.access_zoom_reset, ChatZoom.percent(zoom)
                            )
                        }
                ) {
                    Text(
                        text = "${ChatZoom.percent(zoom)}%",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Back to the newest message, offered only once the view has left
            // it: after opening a search hit, or after reading back.
            val showJumpToLatest by remember {
                derivedStateOf {
                    val info = listState.layoutInfo
                    val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
                    last >= 0 && last < info.totalItemsCount - 2
                }
            }
            AnimatedVisibility(
                visible = showJumpToLatest && !selectionActive,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 12.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = {
                        scope.launch {
                            val last = (chatRows.size - 1).coerceAtLeast(0)
                            if (reduceMotion) listState.scrollToItem(last)
                            else listState.animateScrollToItem(last)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        stringResource(R.string.chat_scroll_to_latest)
                    )
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationDialog(
            onDismiss = { showLocationDialog = false },
            onSend = { link -> vm.send(conversationId, link, currentSimId) }
        )
    }

    contactCard?.let { card ->
        ContactCardDialog(
            uri = card.mediaUri,
            onAddToContacts = { name, number ->
                contactCard = null
                val intent = ContactActions.addIntent(name, number)
                if (intent != null) {
                    launchOrExplain(R.string.chat_contact_save_failed) {
                        context.startActivity(intent)
                    }
                } else {
                    Toast.makeText(
                        context,
                        context.getString(R.string.chat_contact_unavailable),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onSaveFile = {
                contactCard = null
                vm.saveMessageImage(card.id)
            },
            onDismiss = { contactCard = null }
        )
    }

    excerptReplyTarget?.let { target ->
        SelectExcerptReplyDialog(
            messageBody = target.body,
            onConfirmExcerpt = { snippet ->
                pendingReply = PendingReply(target.id, snippet, isExcerpt = true)
                excerptReplyTarget = null
                fieldFocus.requestFocus()
            },
            onDismiss = { excerptReplyTarget = null }
        )
    }

    tappedPhone?.let { (display, dialable) ->
        PhoneNumberActionSheet(
            displayNumber = display,
            dialableNumber = dialable,
            onDismiss = { tappedPhone = null },
            onMessage = { number ->
                tappedPhone = null
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number"))
                            .setPackage(context.packageName)
                    )
                }
            }
        )
    }

    // A device without a camera app, a photo picker, a document picker or a
    // contact picker throws instead of opening anything: an unhandled
    // ActivityNotFoundException crashed the chat the moment that tile was
    // tapped, which is how an AVD with the camera package removed behaved.

    if (showRetrySimPicker && retryingMessageId > 0) {
        SimPickerDialog(
            sims = sims,
            currentSimId = currentSimId,
            onSelect = { simId ->
                showRetrySimPicker = false
                vm.retryMessage(retryingMessageId, simId)
                retryingMessageId = -1
            },
            onDismiss = {
                showRetrySimPicker = false
                retryingMessageId = -1
            }
        )
    }

    if (showBlockedDialog) {
        AlertDialog(
            onDismissRequest = { showBlockedDialog = false },
            title = { Text(stringResource(R.string.chat_number_blocked)) },
            text = { DialogText(stringResource(R.string.chat_blocked_send)) },
            confirmButton = {
                TextButton(onClick = {
                    showBlockedDialog = false
                    convo?.address?.let { addr ->
                        vm.unblockNumber(addr)
                        numberIsBlocked = false
                    }
                }) { Text(stringResource(R.string.chat_unblock)) }
            },
            dismissButton = {
                TextButton(onClick = { showBlockedDialog = false }) { Text(stringResource(R.string.chat_cancel)) }
            }
        )
    }

    if (showPermanentDeleteDialog) {
        PermanentDeleteConfirmDialog(
            onConfirm = { dontShowAgain ->
                if (dontShowAgain) vm.settings.permanentDeleteWarn = false
                showPermanentDeleteDialog = false
                vm.deleteConversation(conversationId)
                onBack()
            },
            onDismiss = { showPermanentDeleteDialog = false }
        )
    }

    trashMessageTarget?.let { target ->
        TrashMessageConfirmDialog(
            onConfirm = {
                trashMessageTarget = null
                vm.deleteMessage(target.id)
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.chat_message_deleted),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        vm.restoreMessage(target.id)
                    }
                }
            },
            onDismiss = { trashMessageTarget = null }
        )
    }

    permanentDeleteMessageTarget?.let { target ->
        PermanentDeleteMessageDialog(
            onConfirm = {
                permanentDeleteMessageTarget = null
                vm.deleteMessageForever(target.id)
            },
            onDismiss = { permanentDeleteMessageTarget = null }
        )
    }

    detailsMessage?.let { detail ->
        val existingNote = remember(settingsRevision, detail.id) {
            vm.settings.messageNoteFor(detail.id)
        }
        MessageDetailsDialog(
            message = detail,
            address = convo?.address ?: "",
            note = existingNote,
            onEditNote = {
                noteTargetMessage = detail
                detailsMessage = null
            },
            onDismiss = { detailsMessage = null }
        )
    }

    noteTargetMessage?.let { target ->
        val existingNote = remember(settingsRevision, target.id) {
            vm.settings.messageNoteFor(target.id)
        }
        MessageNoteEditorDialog(
            initialNote = existingNote,
            onSave = { text ->
                vm.settings.setMessageNote(target.id, text)
                noteTargetMessage = null
            },
            onDelete = if (existingNote.isNotBlank()) {
                {
                    vm.settings.clearMessageNote(target.id)
                    noteTargetMessage = null
                }
            } else null,
            onDismiss = { noteTargetMessage = null }
        )
    }

    reminderTargetMessage?.let { target ->
        val existingReminder = remember(settingsRevision, target.id) {
            vm.settings.reminderForMessage(target.id)
        }
        MessageReminderDialog(
            existing = existingReminder,
            onSchedule = { triggerAt ->
                val sender = convo?.name?.ifBlank { convo?.address.orEmpty() }.orEmpty()
                val snippet = if (target.locked) context.getString(R.string.chat_locked_preview) else target.body
                vm.scheduleMessageReminder(
                    conversationId = conversationId,
                    messageId = target.id,
                    address = convo?.address.orEmpty(),
                    senderName = sender,
                    snippet = snippet,
                    triggerAtMillis = triggerAt
                )
                reminderTargetMessage = null
                val timeText = formatDateTime(
                    triggerAt,
                    DateStyle.Day,
                    is24HourFormat(context),
                    SettingsStore.calendarSystemOf(context)
                )
                Toast.makeText(
                    context,
                    context.getString(R.string.reminder_set_toast, timeText),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onRemove = {
                vm.cancelMessageReminder(target.id)
                reminderTargetMessage = null
                Toast.makeText(
                    context,
                    context.getString(R.string.reminder_removed_toast),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onPickCustom = {
                customReminderMessage = target
                reminderTargetMessage = null
                scheduleStep = "date"
                scheduledDateMillis = null
            },
            onDismiss = { reminderTargetMessage = null }
        )
    }

    customReminderMessage?.let { target ->
        ChatSchedulePicker(
            visible = true,
            step = scheduleStep,
            conversationId = conversationId,
            address = convo?.address ?: "",
            draft = target.body,
            scheduledDateMillis = scheduledDateMillis,
            scheduledHour = scheduledHour,
            scheduledMinute = scheduledMinute,
            onDateSelected = { millis ->
                scheduledDateMillis = millis
                scheduleStep = "time"
            },
            onTimeSelected = { hour, minute ->
                scheduledHour = hour
                scheduledMinute = minute
            },
            onSchedule = { ts ->
                val sender = convo?.name?.ifBlank { convo?.address.orEmpty() }.orEmpty()
                val snippet = if (target.locked) context.getString(R.string.chat_locked_preview) else target.body
                vm.scheduleMessageReminder(
                    conversationId = conversationId,
                    messageId = target.id,
                    address = convo?.address.orEmpty(),
                    senderName = sender,
                    snippet = snippet,
                    triggerAtMillis = ts
                )
                customReminderMessage = null
                val timeText = formatDateTime(
                    ts,
                    DateStyle.Day,
                    is24HourFormat(context),
                    SettingsStore.calendarSystemOf(context)
                )
                Toast.makeText(
                    context,
                    context.getString(R.string.reminder_set_toast, timeText),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { customReminderMessage = null }
        )
    }

    previewImage?.let { picture ->
        ImagePreview(
            uri = picture.mediaUri,
            onSave = { vm.saveMessageImage(picture.id) },
            onDismiss = { previewImage = null }
        )
    }

    playingVideo?.let { clip ->
        VideoPlayerDialog(
            uri = clip.mediaUri,
            onSave = { vm.saveMessageImage(clip.id) },
            onDismiss = { playingVideo = null }
        )
    }

    if (showForwardPicker) {
        val vmContacts by vm.contacts.collectAsState()
        val vmConversations by vm.conversations.collectAsState(initial = emptyList())
        ForwardPicker(
            contacts = vmContacts,
            conversations = vmConversations,
            onPick = { address, name ->
                showForwardPicker = false
                val targets = forwardingMessageIds
                vm.openOrCreate(address, name) { targetId ->
                    vm.forwardMessages(targets, targetId)
                    forwardingMessageIds = emptyList()
                    Toast.makeText(context, context.getString(R.string.chat_forwarded), Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = {
                showForwardPicker = false
                forwardingMessageIds = emptyList()
            }
        )
    }

    if (showSchedulePicker) {
        ChatSchedulePicker(
            visible = showSchedulePicker,
            step = scheduleStep,
            conversationId = conversationId,
            address = convo?.address ?: "",
            draft = draft,
            scheduledDateMillis = scheduledDateMillis,
            scheduledHour = scheduledHour,
            scheduledMinute = scheduledMinute,
            onDateSelected = { millis ->
                scheduledDateMillis = millis
                scheduleStep = "time"
            },
            onTimeSelected = { hour, minute ->
                scheduledHour = hour
                scheduledMinute = minute
            },
            onSchedule = { ts ->
                val text = draft.trim()
                val addr = convo?.address ?: return@ChatSchedulePicker
                val outgoing = pendingReply?.let {
                    MessageReplyCodec.encode(it.snippet, text)
                } ?: text
                vm.scheduleMessage(addr, outgoing, ts, conversationId) { ok ->
                    if (!ok) {
                        Toast.makeText(
                            context, context.getString(R.string.chat_schedule_failed), Toast.LENGTH_LONG
                        ).show()
                        return@scheduleMessage
                    }
                    val timeText = formatNumerals(
                        formatDateTime(
                            ts,
                            DateStyle.Day,
                            is24HourFormat(context),
                            SettingsStore.calendarSystemOf(context)
                        ),
                        vm.settings.numeralStyle
                    )
                    Toast.makeText(context, context.getString(R.string.chat_scheduled_for, timeText), Toast.LENGTH_SHORT).show()
                    pendingReply = null
                    vm.saveDraft(conversationId, "")
                    draft = ""
                    showEmoji = false
                    showSchedulePicker = false
                }
            },
            onDismiss = { showSchedulePicker = false }
        )
    }
    textCopyMessage?.let { msg ->
        TextCopyDialog(
            body = msg.body,
            onDismiss = { textCopyMessage = null }
        )
    }
    if (showTemplatesSheet) {
        QuickTemplatesSheet(
            templates = quickTemplates,
            onSelect = { tpl ->
                draft = if (draft.isBlank()) tpl else "$draft $tpl"
            },
            onUpdateTemplates = { updated ->
                vm.settings.quickTemplates = updated
            },
            onDismiss = { showTemplatesSheet = false }
        )
    }
    if (showStarredSheet) {
        val sheetTitle = if (isSavedMessages) {
            stringResource(R.string.saved_messages_title)
        } else {
            convo?.let {
                if (it.groupTitle.isNotBlank()) it.groupTitle
                else if (it.name != it.address) it.name
                else it.display
            }.orEmpty()
        }
        StarredMessagesSheet(
            vm = vm,
            conversationId = conversationId,
            title = sheetTitle,
            onDismiss = { showStarredSheet = false },
            onSelectMessage = { msgId ->
                showStarredSheet = false
                scrolledToFocusedId = null
                jumpTargetId = msgId
                jumpNonce++
            }
        )
    }
    if (showChatStyleDialog) {
        val templatesRevision by vm.settings.templatesRevision.collectAsState()
        val savedTemplates = remember(templatesRevision) { vm.settings.savedChatTemplates }
        val hasCopied = remember(templatesRevision) { vm.settings.copiedChatStyleJson.isNotBlank() }
        ChatStyleDialog(
            initialStyle = chatStyle,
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
            hasCopiedStyle = hasCopied,
            savedTemplates = savedTemplates,
            onCopyStyle = { vm.settings.copiedChatStyleJson = it.toExtendedJson() },
            onPasteStyle = {
                val raw = vm.settings.copiedChatStyleJson
                if (raw.isBlank()) null else chatStyle.mergeExtendedJson(raw)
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
    if (showAssignCategoryDialog) {
        val currentCats = remember(settingsRevision) { vm.settings.customCategories }
        AssignCustomCategoryDialog(
            conversationId = conversationId,
            categories = currentCats,
            onToggle = { catId -> vm.settings.toggleConversationInCustomCategory(catId, conversationId) },
            onCreateCategory = { created -> vm.settings.saveCustomCategory(created) },
            onDismiss = { showAssignCategoryDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MessageSelectionToolbar(
    count: Int,
    allLocked: Boolean,
    allStarred: Boolean,
    onSelectAll: () -> Unit,
    onSelectText: (() -> Unit)?,
    onSaveMedia: () -> Unit,
    saveTarget: MmsSupport.SaveTarget?,
    saveCount: Int = 1,
    saveHasVideo: Boolean = false,
    onClose: () -> Unit,
    onCopy: () -> Unit,
    onForward: () -> Unit,
    onToggleStar: () -> Unit,
    onShare: () -> Unit,
    onViewDetails: () -> Unit,
    onRemind: (() -> Unit)? = null,
    onNote: (() -> Unit)? = null,
    onReply: (() -> Unit)? = null,
    onReplyExcerpt: (() -> Unit)? = null,
    onDelete: () -> Unit,
    onLockUnlock: () -> Unit,
    totalSelectableCount: Int = 0,
    allSelected: Boolean = false,
    onDeselectAll: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    var overflow by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = cs.chatBar,
            navigationIconContentColor = cs.primary,
            titleContentColor = cs.primary,
            actionIconContentColor = cs.primary
        ),
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, stringResource(R.string.icon_cancel_selection), tint = cs.primary)
            }
        },
        title = {
            Text(
                text = if (totalSelectableCount > 0) {
                    "${count.toString().inAppNumerals()} / ${totalSelectableCount.toString().inAppNumerals()}"
                } else {
                    count.toString().inAppNumerals()
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = cs.primary,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag("selection_count_text")
            )
        },
        actions = {
            if (count == 1 && onReply != null) {
                IconButton(
                    onClick = onReply,
                    modifier = Modifier.testTag("toolbar_reply_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Reply,
                        stringResource(R.string.reply_action),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (SelectionToolbar.showCopy(count)) {
                IconButton(onClick = onCopy) {
                    Icon(Icons.Default.ContentCopy, stringResource(R.string.icon_copy), tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (SelectionToolbar.showForward(count)) {
                IconButton(onClick = onForward) {
                    Icon(
                        painterResource(R.drawable.ic_forward),
                        stringResource(R.string.chat_forward),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (SelectionToolbar.showStar(count)) {
                IconButton(onClick = onToggleStar) {
                    Icon(
                        if (allStarred) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        stringResource(if (allStarred) R.string.chat_unstar else R.string.chat_star),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (SelectionToolbar.showTrash(count)) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, stringResource(R.string.chat_trash), tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (SelectionToolbar.showMore(count)) {
                Box {
                    IconButton(onClick = { overflow = true }) {
                        Icon(Icons.Outlined.MoreVert, stringResource(R.string.icon_more_options), tint = MaterialTheme.colorScheme.primary)
                    }
                    DropdownMenu(
                        expanded = overflow,
                        onDismissRequest = { overflow = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        if (allSelected && onDeselectAll != null) R.string.chat_deselect_all
                                        else R.string.chat_select_all
                                    )
                                )
                            },
                            onClick = {
                                overflow = false
                                if (allSelected && onDeselectAll != null) onDeselectAll()
                                else onSelectAll()
                            }
                        )
                        if (onSelectText != null) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.chat_select_text)) },
                                onClick = { overflow = false; onSelectText() }
                            )
                        }
                        if (saveTarget != null) {
                            DropdownMenuItem(
                                text = { Text(stringResource(SelectionToolbar.saveLabelRes(saveTarget, saveCount))) },
                                onClick = { overflow = false; onSaveMedia() }
                            )
                        }
                        if (SelectionToolbar.showSingleMessageActions(count)) {
                            HorizontalDivider()
                            if (onReplyExcerpt != null) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.reply_excerpt_action)) },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null)
                                    },
                                    onClick = { overflow = false; onReplyExcerpt() }
                                )
                            }
                            if (onRemind != null) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.reminder_menu_action)) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Alarm, contentDescription = null)
                                    },
                                    onClick = { overflow = false; onRemind() }
                                )
                            }
                            if (onNote != null) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.chat_note_action)) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.StickyNote2, contentDescription = null)
                                    },
                                    onClick = { overflow = false; onNote() },
                                    modifier = Modifier.testTag("toolbar_note_action")
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.chat_share)) },
                                onClick = { overflow = false; onShare() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.chat_view_details)) },
                                onClick = { overflow = false; onViewDetails() }
                            )
                        }
                    }
                }
            }
        }
    )
    Surface(
        color = cs.surfaceContainerHigh,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (totalSelectableCount > 0) {
                        stringResource(
                            R.string.chat_selected_of_total,
                            count,
                            totalSelectableCount
                        ).inAppNumerals()
                    } else {
                        stringResource(R.string.chat_selected_count_only, count).inAppNumerals()
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                TextButton(
                    onClick = {
                        if (allSelected && onDeselectAll != null) onDeselectAll()
                        else onSelectAll()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toolbar_select_all_button")
                ) {
                    Icon(
                        imageVector = if (allSelected && onDeselectAll != null) Icons.Rounded.Deselect else Icons.Rounded.SelectAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (allSelected && onDeselectAll != null) R.string.chat_deselect_all
                            else R.string.chat_select_all
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    matchIndex: Int,
    matchCount: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.chatBar
        ),
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    stringResource(R.string.icon_close_search)
                )
            }
        },
        title = {
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.chat_search_hint)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
            )
        },
        actions = {
            if (matchCount > 0 && matchIndex >= 0) {
                Text(
                    String.format(
                        stringResource(R.string.chat_search_counter),
                        matchIndex + 1,
                        matchCount
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                IconButton(
                    onClick = onPrevious,
                    enabled = matchIndex > 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowUp,
                        stringResource(R.string.chat_search_previous),
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(
                    onClick = onNext,
                    enabled = matchIndex in 0 until matchCount - 1,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        stringResource(R.string.chat_search_next),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatTopBar(
    convo: com.anindra.messages.data.Conversation?,
    workProfile: Boolean,
    sims: List<SimCard>,
    currentSimId: Int,
    menuOpen: Boolean,
    numberIsBlocked: Boolean,
    blockingEnabled: Boolean,
    sendCountdown: Int,
    isSavedMessages: Boolean = false,
    isFavorite: Boolean = false,
    autoDeleteConfig: com.anindra.messages.data.ChatAutoDeleteConfig = com.anindra.messages.data.ChatAutoDeleteConfig.DISABLED,
    starredCount: Int = 0,
    messageCount: Int = 0,
    onToggleFavorite: (() -> Unit)? = null,
    onOpenStarred: (() -> Unit)? = null,
    onBack: () -> Unit,
    onOpenDetails: () -> Unit,
    onOpenStyle: (() -> Unit)? = null,
    onAssignCategory: (() -> Unit)? = null,
    onMenuToggle: () -> Unit,
    onMenuDismiss: () -> Unit,
    onSimSelect: (subscriptionId: Int, label: String) -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    onBlock: () -> Unit,
    onUnblock: () -> Unit,
    onAddPeople: () -> Unit,
    onSearch: () -> Unit,
    containerColorOverride: Color? = null
) {
    val context = LocalContext.current
    val frostedTop = LocalFrostedBars.current
    val topCs = MaterialTheme.colorScheme
    val topBarBg = containerColorOverride ?: topCs.chatBar
    Column {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (frostedTop) topBarBg.copy(alpha = 0.97f)
            else topBarBg,
            scrolledContainerColor = topBarBg
        ),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.icon_back))
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenDetails() }
            ) {
                ConversationAvatar(
                    name = convo?.name ?: "?",
                    address = convo?.address ?: "?",
                    groupTitle = convo?.groupTitle.orEmpty(),
                    size = 36.dp,
                    photoModel = convo?.groupAvatar?.takeIf { it.isNotBlank() },
                    memberAddresses = convo?.members.orEmpty()
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (isSavedMessages) {
                                stringResource(R.string.saved_messages_title)
                            } else {
                                convo?.let {
                                    if (it.groupTitle.isNotBlank()) BidiText.groupTitle(it.groupTitle)
                                    else if (it.name != it.address) it.name
                                    else BidiText.ltr(it.display)
                                } ?: ""
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            // A group title lists every member, so it is almost
                            // always longer than the bar. Clipped at the comma it
                            // read as a broken name; ellipsized it reads as more.
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (workProfile) {
                            Spacer(Modifier.width(6.dp))
                            WorkProfileBadge()
                        }
                    }
                    if (convo?.draft?.isNotBlank() == true && sendCountdown == 0) {
                        Text(
                            stringResource(R.string.chat_draft_prefix),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else if (autoDeleteConfig.isEnabled && !isSavedMessages) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.AutoDelete,
                                contentDescription = stringResource(R.string.chat_auto_delete_title),
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(4.dp))
                            val autoLabel = stringResource(autoDeleteConfig.duration.labelRes())
                            val subtitleText = if (messageCount > 0) {
                                "$autoLabel · ${stringResource(R.string.chat_message_count, messageCount).inAppNumerals()}"
                            } else autoLabel
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else if (messageCount > 0) {
                        Text(
                            text = stringResource(R.string.chat_message_count, messageCount).inAppNumerals(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("chat_header_message_count")
                        )
                    }
                }
            }
        },
        actions = {
            if (!isSavedMessages) {
                IconButton(onClick = {
                    convo?.address?.let {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$it")))
                    }
                }) { Icon(Icons.Rounded.Call, stringResource(R.string.icon_call)) }
            }

            Box {
                IconButton(onClick = onMenuToggle) {
                    Icon(Icons.Rounded.MoreVert, stringResource(R.string.icon_more_options))
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = onMenuDismiss,
                    containerColor = MaterialTheme.colorScheme.chatBar
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_search)) },
                        onClick = { onMenuDismiss(); onSearch() }
                    )
                    if (onOpenStarred != null) {
                        val starredLabel = if (starredCount > 0) {
                            "${stringResource(R.string.starred_messages_title)} ($starredCount)"
                        } else {
                            stringResource(R.string.starred_messages_title)
                        }
                        DropdownMenuItem(
                            text = { Text(starredLabel) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (starredCount > 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = { onMenuDismiss(); onOpenStarred() },
                            modifier = Modifier.testTag("chat_menu_starred")
                        )
                    }
                    if (!isSavedMessages && onToggleFavorite != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        if (isFavorite) R.string.sheet_unfavorite else R.string.sheet_favorite
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = { onMenuDismiss(); onToggleFavorite() },
                            modifier = Modifier.testTag("chat_menu_favorite")
                        )
                    }
                    if (onOpenStyle != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.chat_style_title)) },
                            onClick = { onMenuDismiss(); onOpenStyle() }
                        )
                    }
                    if (!isSavedMessages && onAssignCategory != null) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.custom_cat_assign_title)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Label,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = { onMenuDismiss(); onAssignCategory() },
                            modifier = Modifier.testTag("chat_menu_assign_category")
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_details)) },
                        onClick = { onMenuDismiss(); onOpenDetails() }
                    )
                    if (!isSavedMessages && SimSwitcher.shouldShowSwitch(sims.size)) {
                        sims.sortedBy { it.slotIndex }.forEach { sub ->
                            val simLabel = simOptionLabel(context, sub)
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(simLabel, modifier = Modifier.weight(1f))
                                        RadioButton(
                                            selected = sub.subscriptionId == currentSimId,
                                            onClick = null
                                        )
                                    }
                                },
                                onClick = {
                                    onMenuDismiss()
                                    onSimSelect(sub.subscriptionId, simLabel)
                                }
                            )
                        }
                    }
                    if (!isSavedMessages) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.chat_archive)) },
                            onClick = { onMenuDismiss(); onArchive() }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_delete)) },
                        onClick = { onMenuDismiss(); onDelete() }
                    )
                    if (!isSavedMessages && blockingEnabled) {
                        if (numberIsBlocked) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.chat_unblock_number)) },
                                onClick = { onMenuDismiss(); onUnblock() }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.chat_block_number)) },
                                onClick = { onMenuDismiss(); onBlock() }
                            )
                        }
                    }
                }
            }
        }
    )
    if (frostedTop) {
        HorizontalDivider(
            thickness = 0.75.dp,
            color = topCs.outlineVariant.copy(alpha = 0.40f)
        )
    }
    }
}

@Composable
internal fun ChatMessageList(
    messages: List<com.anindra.messages.data.Message>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    deliveryReports: Boolean,
    sims: List<SimCard>,
    highlightLinks: Boolean,
    linkWarningEnabled: Boolean,
    hideLinks: Boolean,
    forwardingEnabled: Boolean,
    unlockedIds: Set<Long>,
    showEntrySkeleton: Boolean,
    onRetry: (msgId: Long) -> Unit,
    onRetryWithPicker: (msgId: Long) -> Unit,
    onLongPress: (msgId: Long) -> Unit,
    onLockUnlock: (msgId: Long, wantLock: Boolean) -> Unit,
    onDeleteMessage: (msgId: Long) -> Unit,
    showSimIndicator: Boolean = true
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (showEntrySkeleton) {
            items(3, key = { "entry_skeleton_$it" }) { SkeletonMessageRow() }
        }
        itemsIndexed(messages, key = { _, msg -> msg.id }) { idx, msg ->
            // per-row unlock bit bounds recomposition to that single item
            val rowIsUnlocked = remember(msg.id, unlockedIds) { msg.id in unlockedIds }
            MessageRow(
                msg = msg,
                showDividerBefore = messages.getOrNull(idx - 1)?.let { !sameDay(it.timestamp, msg.timestamp) } ?: true,
                showStatus = idx == messages.lastIndex && msg.isMe,
                deliveryReports = deliveryReports,
                forwardingEnabled = forwardingEnabled,
                onRetry = {
                    if (sims.size > 1) onRetryWithPicker(msg.id) else onRetry(msg.id)
                },
                onLongPress = { onLongPress(msg.id) },
                highlightLinks = highlightLinks,
                linkWarningEnabled = linkWarningEnabled,
                hideLinks = hideLinks,
                onLockUnlock = { wantLock -> onLockUnlock(msg.id, wantLock) },
                onDelete = { onDeleteMessage(msg.id) },
                isUnlocked = rowIsUnlocked,
                showSimIndicator = showSimIndicator
            )
        }
    }
}

/** Shimmer placeholder bubbles shown while a chat's messages are still loading. */
@Composable
internal fun SkeletonMessageRow() {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                Modifier
                    .width(210.dp)
                    .height(44.dp)
                    .clip(bubbleCorners(BubblePosition.SINGLE, isMe = true).toShape())
                    .shimmer()
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            Box(
                Modifier
                    .width(160.dp)
                    .height(44.dp)
                    .clip(bubbleCorners(BubblePosition.SINGLE, isMe = false).toShape())
                    .shimmer()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatSchedulePicker(
    visible: Boolean,
    step: String,
    conversationId: Long,
    address: String,
    draft: String,
    scheduledDateMillis: Long?,
    scheduledHour: Int,
    scheduledMinute: Int,
    onDateSelected: (millis: Long) -> Unit,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    onSchedule: (millis: Long) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val context = LocalContext.current
    if (step == "date") {
        val calendar = SettingsStore.calendarSystemOf(context)
        var picked by remember(scheduledDateMillis) {
            mutableStateOf(scheduledDateMillis ?: utcMidnightOfToday())
        }
        // 360dp is Material's date picker width: seven 48dp cells plus the
        // picker's own 12dp side padding, exactly.
        ScheduleDialog(onDismiss = onDismiss, maxWidth = 360.dp) {
            Column {
                CalendarDatePicker(
                    utcMillis = picked,
                    calendar = calendar,
                    onPick = { picked = it }
                )
                // The grid speaks the reader's calendar; this says what the same
                // day is called in Gregorian, for anyone reading both.
                pickedDateInGregorian(picked, calendar)?.let { converted ->
                    Text(
                        stringResource(R.string.chat_schedule_gregorian_hint, converted),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.chat_cancel)) }
                    TextButton(onClick = { onDateSelected(picked) }) {
                        Text(stringResource(R.string.chat_next))
                    }
                }
            }
        }
    } else if (step == "time") {
        val timePickerState = rememberTimePickerState(
            initialHour = scheduledHour,
            initialMinute = scheduledMinute,
            is24Hour = is24HourFormat(context)
        )
        ScheduleDialog(onDismiss = onDismiss, maxWidth = 400.dp) {
            Column(
                // The clock face is left-aligned inside its own 328dp box; without
                // this the whole picker sat against the dialog's left edge and the
                // AM/PM column was clipped on the right.
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.chat_select_time),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, top = 20.dp, bottom = 8.dp)
                )
                TimePicker(state = timePickerState)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.chat_cancel)) }
                    TextButton(onClick = {
                        onTimeSelected(timePickerState.hour, timePickerState.minute)
                        onSchedule(
                            com.anindra.messages.data.ScheduledTime.resolve(
                                scheduledDateMillis ?: System.currentTimeMillis(),
                                timePickerState.hour,
                                timePickerState.minute
                            )
                        )
                    }) { Text(stringResource(R.string.chat_schedule)) }
                }
            }
        }
    }
}

/**
 * The schedule picker's window, growing out of the bottom-right corner — the
 * corner the send button sits in — instead of fading in centred. A Material
 * `DatePickerDialog` cannot do that: its window is centred and does not expose a
 * transform origin, so the picker is drawn here and animated itself.
 */
@Composable
internal fun ScheduleDialog(
    onDismiss: () -> Unit,
    maxWidth: Dp = 420.dp,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.35f,
        animationSpec = motionTween(reduceMotion, Motion.DURATION_MEDIUM2),
        label = "scheduleScale"
    )
    val fade by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = motionTween(reduceMotion, Motion.DURATION_SHORT4),
        label = "scheduleFade"
    )
    // usePlatformDefaultWidth = false: the platform caps dialog width below the
    // seven columns the month grid needs, which clipped the last weekday. The
    // Surface sets its own width instead.
    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .widthIn(max = maxWidth)
                .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = fade
                transformOrigin = TransformOrigin(1f, 1f)
            }
        ) {
            content()
        }
    }
}

/** Locale-formatted number, LTR-isolated so RTL layouts don't reorder its groups. */
fun formatPhoneNumber(
    raw: String,
    region: String = com.anindra.messages.data.PhoneNumberUtils.region()
): String =
    BidiText.ltr(
        // A dial string is not a phone number: libphonenumber reads the digits
        // of "*21*2258#" as 212258 and would paint "021 2258".
        if (raw.any { it == '*' || it == '#' || it == ',' || it == ';' }) raw
        // Short codes are not phone numbers either: 198 is one number, not
        // "1 98", which is what the short-number metadata produced. Google
        // Messages paints the digits alone, so join them.
        else if (raw.count { it.isDigit() } < 7) raw.filter { it.isDigit() || it == '+' }
        else com.anindra.messages.data.PhoneNumberUtils.displayFor(raw, region)
    )

/** Stable identity for cross-referencing a stored address against a contact
 *  number: E.164 when valid, else the address unchanged (alphanumeric IDs). */
fun phoneKey(address: String): String =
    com.anindra.messages.data.AddressIdentity.canonical(
        address, com.anindra.messages.data.PhoneNumberUtils.region()
    )

/** True for actual phone/short-code numbers; false for alphanumeric sender IDs (DK-AIRCEL, VM-HDFCBK…). */
fun isPhoneNumber(address: String): Boolean =
    com.anindra.messages.data.AddressIdentity.isReplyable(address)

/** Opens a web link; false when nothing on the phone can take it. */
fun openUrl(context: android.content.Context, url: String): Boolean {
    val target = if (url.startsWith("http://") || url.startsWith("https://")) url else return false
    return try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
        true
    } catch (_: Exception) {
        false
    }
}

/** The base direction a piece of text is laid out in, in Compose terms. */
internal fun BidiText.Direction.toTextDirection(): TextDirection =
    if (this == BidiText.Direction.RTL) TextDirection.Rtl else TextDirection.Ltr

@Composable
private fun rememberLinkedText(
    body: String,
    highlight: Boolean,
    hide: Boolean = false,
    onLinkClick: (String) -> Unit = {},
    onPhoneClick: ((String, String) -> Unit)? = null,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    searchQuery: String? = null,
    searchHighlightAlpha: Float = 1f,
    linkColorOverride: Color? = null
): AnnotatedString {
    val linkColor = linkColorOverride
        ?: if (highlight) textColor.copy(alpha = 0.92f) else MaterialTheme.colorScheme.primary
    val searchBackground = MaterialTheme.colorScheme.tertiaryContainer.copy(
        alpha = 0.6f * searchHighlightAlpha.coerceIn(0f, 1f)
    )
    // produceState remembers its value WITHOUT keys, so an async redaction would
    // keep painting the previous (unredacted) text and only swap it once the
    // coroutine lands — every link bubble flashes its URL when the option is
    // turned on. Hiding removes content, so resolve it before the first paint;
    // hideUrls memoizes, so this is a cache hit on recomposition.
    val base = if (hide) {
        remember(body) {
            styledBody(hideUrls(body), linkColor, emptyMap(), null, emptyList(), null)
        }
    } else {
        produceState(AnnotatedString(body), body, highlight, textColor, linkColor, onPhoneClick != null) {
            value = withContext(Dispatchers.Default) {
                val urls = if (highlight) {
                    val spanned = SpannableStringBuilder(body)
                    Linkify.addLinks(spanned, Linkify.WEB_URLS)
                    spanned.getSpans(0, spanned.length, URLSpan::class.java)
                        .associate {
                            (spanned.getSpanStart(it)..spanned.getSpanEnd(it) - 1) to it.url
                        }
                } else emptyMap()
                val phoneSpans = if (onPhoneClick != null) {
                    MessagePhoneLinks.findSpans(body, urls.keys.toList())
                } else emptyList()
                styledBody(body, linkColor, urls, onLinkClick, phoneSpans, onPhoneClick)
            }
        }.value
    }
    if (searchQuery == null) return base
    // The search tint is layered on the finished text: it is the only style that
    // animates, and re-running Linkify every animation frame would be wasteful.
    return remember(base, searchQuery, searchBackground) {
        val builder = AnnotatedString.Builder(base)
        MessageSearch.ranges(base.text, searchQuery).forEach { r ->
            builder.addStyle(SpanStyle(background = searchBackground), r.first, r.last + 1)
        }
        builder.toAnnotatedString()
    }
}

/** Builds the styled bubble body, isolating number runs so they keep LTR order
 *  inside RTL messages while links/phone/OTP styling offsets are remapped. */
private fun styledBody(
    body: String,
    linkColor: Color,
    urls: Map<IntRange, String>,
    onLinkClick: ((String) -> Unit)?,
    phoneSpans: List<MessagePhoneLinks.PhoneSpan> = emptyList(),
    onPhoneClick: ((String, String) -> Unit)? = null
): AnnotatedString {
    val allLinkRanges = urls.keys.toList() + phoneSpans.map { it.range }
    val iso = BidiText.isolateNumberRuns(body, allLinkRanges)
    android.util.Log.d(
        "BubbleBidi",
        "lines=${iso.lines.joinToString(",") { if (it == BidiText.Direction.RTL) "Rtl" else "Ltr" }}"
    )
    val out = AnnotatedString.Builder(iso.text)
    urls.forEach { (original, url) ->
        val range = iso.remap(original)
        out.addLink(
            LinkAnnotation.Url(
                url = url,
                linkInteractionListener = { link ->
                    onLinkClick?.invoke((link as LinkAnnotation.Url).url)
                }
            ),
            range.first, range.last + 1
        )
        out.addStyle(SpanStyle(color = linkColor), range.first, range.last + 1)
        out.addStyle(SpanStyle(textDecoration = TextDecoration.Underline), range.first, range.last + 1)
    }
    phoneSpans.forEach { span ->
        val range = iso.remap(span.range)
        out.addLink(
            LinkAnnotation.Clickable(
                tag = "phone:${span.dialable}",
                linkInteractionListener = {
                    onPhoneClick?.invoke(span.raw, span.dialable)
                }
            ),
            range.first, range.last + 1
        )
        out.addStyle(SpanStyle(color = linkColor), range.first, range.last + 1)
        out.addStyle(SpanStyle(textDecoration = TextDecoration.Underline), range.first, range.last + 1)
    }
    OtpDetector.findRanges(body)
        .filter { r ->
            allLinkRanges.none { s -> r.first >= s.first && r.last <= s.last }
        }
        .forEach { r ->
            val range = iso.remap(r)
            out.addStyle(SpanStyle(color = linkColor), range.first, range.last + 1)
            out.addStyle(SpanStyle(textDecoration = TextDecoration.Underline), range.first, range.last + 1)
        }
    return out.toAnnotatedString()
}


@Composable
internal fun LinkWarningDialog(url: String, onDismiss: () -> Unit, onOpen: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Info, contentDescription = null) },
        title = { Text(stringResource(R.string.chat_link_caution)) },
        text = {
            Column {
                DialogText(stringResource(R.string.chat_link_warning))
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        url,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpen) { Text(stringResource(R.string.chat_open)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText(context.getString(R.string.chat_link_label), url))
                    Toast.makeText(context, context.getString(R.string.chat_link_copied), Toast.LENGTH_SHORT).show()
                    onDismiss()
                }) { Text(stringResource(R.string.chat_copy_link)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.chat_cancel)) }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MessageDetailsDialog(
    message: Message,
    address: String,
    note: String = "",
    onEditNote: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val toSelf = MessageDetails.direction(message.isMe) == MessageDetails.Direction.TO
    val status = MessageDetails.status(message.status)
    val context = LocalContext.current
    val is24Hour = is24HourFormat(context)
    val calendar = SettingsStore.calendarSystemOf(context)
    val statusLabel = when (status) {
        MessageDetails.Status.SENDING -> stringResource(R.string.message_status_sending)
        MessageDetails.Status.DELIVERED -> stringResource(R.string.message_status_delivered)
        MessageDetails.Status.RECEIVED -> stringResource(R.string.message_status_received)
        MessageDetails.Status.FAILED -> stringResource(R.string.message_status_failed)
        MessageDetails.Status.SAVED -> stringResource(R.string.message_status_saved)
        MessageDetails.Status.UNKNOWN -> stringResource(R.string.message_status_unknown)
        MessageDetails.Status.SENT -> stringResource(R.string.message_status_sent)
    }
    val statusIcon = when (status) {
        MessageDetails.Status.SENDING -> Icons.Rounded.Schedule
        MessageDetails.Status.DELIVERED -> Icons.Rounded.DoneAll
        MessageDetails.Status.RECEIVED -> Icons.Rounded.Check
        MessageDetails.Status.FAILED -> Icons.Rounded.ErrorOutline
        MessageDetails.Status.SAVED -> Icons.Rounded.Bookmark
        MessageDetails.Status.UNKNOWN -> Icons.Rounded.Info
        MessageDetails.Status.SENT -> Icons.Rounded.Check
    }
    val statusBg = when (status) {
        MessageDetails.Status.FAILED -> cs.errorContainer
        MessageDetails.Status.DELIVERED -> cs.primaryContainer
        MessageDetails.Status.SENDING -> cs.secondaryContainer
        else -> cs.surfaceContainerHighest
    }
    val statusFg = when (status) {
        MessageDetails.Status.FAILED -> cs.onErrorContainer
        MessageDetails.Status.DELIVERED -> cs.onPrimaryContainer
        MessageDetails.Status.SENDING -> cs.onSecondaryContainer
        else -> cs.primary
    }
    val peerText = if (SavedMessages.isSaved(address)) stringResource(R.string.saved_messages_title)
    else formatPhoneNumber(address)
    val timeText = formatDateTime(message.timestamp, DateStyle.Day, is24Hour, calendar).inAppNumerals()
    val delivery = MessageDetails.deliveryDetailState(message)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = cs.surfaceContainerHigh,
        modifier = Modifier.testTag("message_details_dialog")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact status header card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = statusBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(cs.surface.copy(alpha = 0.78f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            statusIcon,
                            contentDescription = null,
                            tint = statusFg,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = statusFg
                        )
                        Text(
                            text = peerText,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusFg.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusFg.copy(alpha = 0.9f)
                    )
                }
            }

            // Concise timeline pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = cs.surface,
                border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailTimelineStep(
                        icon = if (toSelf) Icons.Rounded.Check else Icons.Rounded.Schedule,
                        label = stringResource(
                            if (toSelf) R.string.message_detail_sent else R.string.message_detail_receive_row
                        ),
                        value = formatDateTime(message.timestamp, DateStyle.DayWithYear, is24Hour, calendar).inAppNumerals()
                    )
                    when (delivery) {
                        is MessageDetails.DeliveryDetailState.Exact -> {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                            DetailTimelineStep(
                                icon = Icons.Rounded.DoneAll,
                                label = stringResource(R.string.message_detail_delivered),
                                value = formatDateTime(delivery.timestamp, DateStyle.DayWithYear, is24Hour, calendar).inAppNumerals(),
                                tint = cs.primary
                            )
                        }
                        MessageDetails.DeliveryDetailState.DeliveredNoTime -> {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                            DetailTimelineStep(
                                icon = Icons.Rounded.DoneAll,
                                label = stringResource(R.string.message_detail_delivered),
                                value = stringResource(R.string.message_detail_time_unavailable),
                                tint = cs.primary
                            )
                        }
                        MessageDetails.DeliveryDetailState.None -> Unit
                    }

                    gregorianCompanion(message.timestamp, calendar)?.let {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                        DetailRow(stringResource(R.string.message_detail_gregorian), it.inAppNumerals())
                    }
                    if (message.body.isNotBlank() && !message.locked && status != MessageDetails.Status.FAILED) {
                        val stats = SmsSegmentCounter.count(message.body)
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                        DetailRow(
                            stringResource(R.string.message_details_title),
                            stringResource(
                                R.string.message_detail_chars_parts,
                                message.body.length,
                                stats.segments
                            ).inAppNumerals()
                        )
                    }
                }
            }

            if (note.isNotBlank()) {
                val noteAccent = cs.tertiary
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cs.surfaceContainerHigh,
                    border = BorderStroke(0.75.dp, noteAccent.copy(alpha = 0.38f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(noteAccent)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.StickyNote2,
                                contentDescription = stringResource(R.string.chat_note_action),
                                tint = noteAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (status == MessageDetails.Status.FAILED && message.isMe) {
                val reason = com.anindra.messages.sms.SmsSendTracker.failureReasonOf(context, message.id)
                val detail = com.anindra.messages.sms.SmsSendTracker.failureDetailOf(context, message.id)
                if (reason != null) {
                    val baseReason = stringResource(reason.messageRes())
                    val fullReason = if (detail.isNotBlank()) "$baseReason ($detail)" else baseReason
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cs.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = cs.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = fullReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onErrorContainer
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onEditNote != null && !message.locked) {
                    OutlinedButton(
                        onClick = onEditNote,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("message_details_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StickyNote2,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (note.isBlank()) R.string.chat_note_add else R.string.chat_note_edit
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("message_details_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.chat_close),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
internal fun MessageNoteEditorDialog(
    initialNote: String,
    onSave: (String) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var draft by remember(initialNote) { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.StickyNote2, contentDescription = null) },
        title = { Text(stringResource(R.string.chat_note_title)) },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(R.string.chat_note_hint)) },
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("message_note_input")
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(draft) },
                modifier = Modifier.testTag("message_note_save")
            ) {
                Text(stringResource(R.string.chat_note_save))
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("message_note_delete")
                    ) {
                        Text(
                            stringResource(R.string.chat_note_delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        }
    )
}

@Composable
internal fun DetailTimelineStep(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
internal fun ConversationDetailsDialog(
    address: String,
    name: String?,
    messageCount: Int,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_details_title)) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PersonAvatar(address, size = 48.dp)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        if (!name.isNullOrBlank() && name != address) {
                            Text(name, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            formatPhoneNumber(address),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                DetailRow(stringResource(R.string.detail_phone_number), formatPhoneNumber(address))
                DetailRow(stringResource(R.string.detail_messages), "$messageCount")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.chat_close)) }
        }
    )
}

@Composable
internal fun DetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageRow(
    msg: Message,
    showDividerBefore: Boolean,
    showStatus: Boolean,
    deliveryReports: Boolean,
    forwardingEnabled: Boolean = false,
    onRetry: () -> Unit = {},
    onLongPress: () -> Unit = {},
    highlightLinks: Boolean = false,
    linkWarningEnabled: Boolean = true,
    hideLinks: Boolean = false,
    onLockUnlock: (Boolean) -> Unit = {},
    onDelete: () -> Unit = {},
    isUnlocked: Boolean = false,
    showSimIndicator: Boolean = true,
    isSelected: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var pendingUrl by remember { mutableStateOf<String?>(null) }
    val isLockedAndHidden = msg.locked && !isUnlocked
    val displayBody = if (isLockedAndHidden) "@Lock" else msg.body
    val bodyText = rememberLinkedText(
        displayBody,
        highlightLinks && !isLockedAndHidden,
        hideLinks && !isLockedAndHidden,
        onLinkClick = { pendingUrl = it },
        textColor = if (isSelected) cs.onSelectedBubble else if (msg.isMe) cs.onPrimaryContainer else cs.onSurface
    )

    // cache derived text/sim so an unlock doesn't recompute row allocations
    val dividerText = remember(msg.timestamp) { formatDividerTime(msg.timestamp, context) }
    val timeText = remember(msg.timestamp) { formatTimeOnly(msg.timestamp, is24HourFormat(context)) }
    val simLabel = remember(msg.subId, showSimIndicator) {
        if (showSimIndicator && msg.subId > 0) {
            try {
                val slotIndex = SubscriptionManager.getSlotIndex(msg.subId)
                if (slotIndex >= 0) String.format(context.getString(R.string.sim_slot_suffix), slotIndex + 1) else ""
            } catch (_: Exception) { "" }
        } else ""
    }

    if (showDividerBefore) {
        Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), Alignment.Center) {
            Text(
                dividerText,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant
            )
        }
    }

    pendingUrl?.let { url ->
        if (linkWarningEnabled) {
            LinkWarningDialog(
                url = url,
                onDismiss = { pendingUrl = null },
                onOpen = {
                    pendingUrl = null
                    openUrl(context, url)
                }
            )
        } else {
            pendingUrl = null
            openUrl(context, url)
        }
    }

    Column(
        horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            if (msg.mediaType == "image" && msg.mediaUri.isNotBlank()) {
                Column(
                    horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start,
                    modifier = Modifier.combinedClickable(
                        onClick = {},
                        onLongClick = { onLongPress() }
                    )
                ) {
                    ImageBubble(uri = msg.mediaUri, isMe = msg.isMe)
                    if (msg.body.isNotBlank()) {
                        Surface(
                            color = if (isSelected) cs.selectedBubble else if (msg.isMe) cs.outgoingBubble else cs.incomingBubble,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.widthIn(max = 260.dp).padding(top = 2.dp)
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = { onLongPress() }
                                )
                        ) {
                            Text(
                                text = bodyText,
                                style = MaterialTheme.typography.bodyLarge.merge(
                                    TextStyle(color = if (isSelected) cs.onSelectedBubble else if (msg.isMe) cs.onPrimaryContainer else cs.onSurface)
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            } else if (msg.mediaType == MmsSupport.KIND_CONTACT && msg.mediaUri.isNotBlank()) {
                ContactBubble(
                    uri = msg.mediaUri,
                    isMe = msg.isMe,
                    isSelected = isSelected,
                    onLongPress = { onLongPress() }
                )
            } else if (msg.mediaType == "audio" && msg.mediaUri.isNotBlank()) {
                VoiceBubble(
                    uri = msg.mediaUri,
                    isMe = msg.isMe,
                    isSelected = isSelected,
                    body = bodyText,
                    bodyStyle = MaterialTheme.typography.bodyLarge.merge(
                        TextStyle(color = if (isSelected) cs.onSelectedBubble else if (msg.isMe) cs.onPrimaryContainer else cs.onSurface)
                    ),
                    onLongPress = { onLongPress() }
                )
            } else {
                Surface(
                    color = if (isSelected) cs.selectedBubble else if (msg.isMe) cs.outgoingBubble else cs.incomingBubble,
                    // Preview-only row; use the same rule the real bubble renders
                    // so a preview cannot drift from the app.
                    shape = bubbleCorners(BubblePosition.SINGLE, msg.isMe).toShape(),
                    modifier = Modifier.widthIn(max = 300.dp).combinedClickable(
                        onClick = {},
                        onLongClick = { onLongPress() }
                    )
                ) {
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodyLarge.merge(
                            TextStyle(color = if (isSelected) cs.onSelectedBubble else if (msg.isMe) cs.onPrimaryContainer else cs.onSurface)
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (msg.status == "failed" && msg.isMe) {
            FailedMessageRow(
                messageId = msg.id,
                onRetry = onRetry,
                modifier = Modifier.padding(end = 4.dp)
            )
        } else {
            val statusText = if (msg.isMe) {
                val meta = if (showStatus) {
                    MessageDetails.meta(msg.status, deliveryReports)
                } else {
                    MessageDetails.Meta.KIND
                }
                when (meta) {
                    MessageDetails.Meta.DELIVERED -> stringResource(R.string.status_delivered)
                    MessageDetails.Meta.SENDING -> stringResource(R.string.message_status_sending)
                    MessageDetails.Meta.SAVED -> stringResource(R.string.message_status_saved)
                    MessageDetails.Meta.KIND -> ""
                }
            } else ""
            val prefix = if (statusText.isNotEmpty()) " • $statusText" else ""
            Text(
                text = timeText + prefix,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(
                    top = 2.dp,
                    start = if (!msg.isMe) 4.dp else 0.dp,
                    end = if (msg.isMe) 4.dp else 0.dp
                )
            )
        }
    }
}

/**
 * Full-screen view of one image attachment, opened by tapping the bubble.
 *
 * The bubble crops to a fixed thumbnail, so anything readable in the original
 * is unreadable there — this is the only place the full frame is shown. Pinching
 * zooms towards the fingers and dragging pans while zoomed (#460); double-tapping
 * jumps between fit and [ViewerZoom.DOUBLE_TAP], and Save writes the picture to
 * Pictures/Messages without backing out first. Back and a tap on the backdrop
 * both dismiss, and a tap on the picture still dismisses: the viewer answers
 * "what is in this picture", so every way out has to stay obvious.
 */
@Composable
internal fun ImagePreview(
    uri: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    var scale by remember(uri) { mutableFloatStateOf(ViewerZoom.MIN) }
    var offset by remember(uri) { mutableStateOf(Offset.Zero) }
    var viewport by remember(uri) { mutableStateOf(Size.Zero) }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            // The backdrop is the tap-anywhere-to-close surface, so it has to be
            // reachable too — including under the status bar, which is where a
            // user's thumb naturally lands to dismiss.
            .windowInsetsPadding(WindowInsets.statusBars)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        coil3.compose.AsyncImage(
            model = uri,
            contentDescription = stringResource(R.string.access_photo),
            // Fit, not Crop: the point is to see the whole frame, and the
            // transform below scales that fitted frame rather than cropping it.
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .onSizeChanged { viewport = Size(it.width.toFloat(), it.height.toFloat()) }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
                // The centre the anchor maths measures from: a pinch holds the
                // point under the fingers, which for a fitted picture is the
                // point inside its frame.
                .pointerInput(uri) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val from = scale
                        val next = ViewerZoom.apply(from, zoom)
                        val fromCentre = Offset(
                            centroid.x - viewport.width / 2f,
                            centroid.y - viewport.height / 2f
                        )
                        scale = next
                        offset = Offset(
                            ViewerZoom.clampPan(
                                ViewerZoom.anchoredPan(pan.x, offset.x, fromCentre.x, from, next),
                                next,
                                viewport.width
                            ),
                            ViewerZoom.clampPan(
                                ViewerZoom.anchoredPan(pan.y, offset.y, fromCentre.y, from, next),
                                next,
                                viewport.height
                            )
                        )
                        // Locale.ROOT: the device may run in a locale whose
                        // digits or decimal separator are not ASCII, and the
                        // regression script reads this line.
                        android.util.Log.d(
                            "ImageViewer",
                            "scale=%.2f x=%.0f y=%.0f".format(
                                java.util.Locale.ROOT, scale, offset.x, offset.y
                            )
                        )
                    }
                }
                // A single tap still dismisses, but it has to be decided here:
                // with a double tap registered, the detector holds the tap for
                // its timeout, and leaving it to the backdrop's clickable meant
                // the first tap of a double tap closed the viewer.
                .pointerInput(uri) {
                    detectTapGestures(
                        onTap = { onDismiss() },
                        onDoubleTap = {
                            scale = ViewerZoom.doubleTapTarget(scale)
                            offset = Offset.Zero
                            android.util.Log.d(
                                "ImageViewer",
                                "scale=%.2f x=0 y=0".format(java.util.Locale.ROOT, scale)
                            )
                        }
                    )
                }
        )
        // The backdrop clickable lives on the Box above, which is declared
        // before this row and therefore hit-tests first.
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                // Clear of the status bar, or the controls render but sit in
                // the inset where touches never arrive — they looked present and
                // did nothing. `align(TopEnd)` alone put them at y=21..147 with
                // the status bar covering everything above y=137.
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PreviewControl(
                icon = Icons.Rounded.Download,
                description = stringResource(R.string.chat_save_image),
                onClick = onSave
            )
            PreviewControl(
                icon = Icons.Rounded.Close,
                description = stringResource(R.string.chat_close),
                onClick = onDismiss
            )
        }
    }
}

/** One round control on the viewer's black backdrop. */
@Composable
internal fun PreviewControl(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

/**
 * The still of an MMS clip with a play badge over it (#461).
 *
 * The bubble shows the clip's first frame, the way Google Messages does, and a
 * tap opens [VideoPlayerDialog]. The badge is the only control: the still is not
 * a playback surface, so a tap anywhere on it means "play this".
 */
@Composable
internal fun VideoBubble(
    uri: String,
    isMe: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val still by produceState<ImageBitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) { VideoThumbnail.frame(context, uri) }
    }
    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .heightIn(max = 300.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cs.surfaceVariant)
            .combinedClickable(onClick = onClick, onLongClick = onLongPress),
        contentAlignment = Alignment.Center
    ) {
        still?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(cs.scrim.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.PlayArrow,
                contentDescription = stringResource(R.string.access_video),
                tint = cs.inverseOnSurface,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

/**
 * Plays one MMS clip full screen (#461).
 *
 * A plain `VideoView` rather than a player library: the app already ships no
 * media stack, and the platform decodes the mp4/3gp a carrier will deliver. Save
 * writes the same bytes the player is reading, through the shared attachment
 * path, so it lands in Movies/Messages.
 */
@Composable
internal fun VideoPlayerDialog(
    uri: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setMediaController(android.widget.MediaController(ctx).also {
                            it.setAnchorView(this)
                        })
                        setVideoURI(Uri.parse(uri))
                        setOnPreparedListener { start() }
                    }
                },
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreviewControl(
                    icon = Icons.Rounded.Download,
                    description = stringResource(R.string.chat_save_video),
                    onClick = onSave
                )
                PreviewControl(
                    icon = Icons.Rounded.Close,
                    description = stringResource(R.string.chat_close),
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
internal fun ImageBubble(uri: String, isMe: Boolean) {
    coil3.compose.AsyncImage(
        model = uri,
        contentDescription = stringResource(R.string.access_photo),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .widthIn(max = 260.dp)
            .heightIn(max = 300.dp)
            .clip(RoundedCornerShape(16.dp))
    )
}

/** Google-Messages-like input bar: pill field with emoji toggle + circular send. */
@Composable
internal fun AlphanumericNotice(address: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .imeGuardedPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.chat_alphanumeric_notice, address),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun InputBar(
    draft: String,
    placeholder: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onSchedule: () -> Unit = {},
    schedulingEnabled: Boolean = true,
    onEmojiToggle: () -> Unit,
    onAttach: () -> Unit,
    /** False when the app does not send MMS: no plus, and no tray behind it. */
    attachEnabled: Boolean = true,
    /** The tray is open under the bar, so the attach button offers to close it. */
    attachOpen: Boolean = false,
    /** Lets the caller hand focus back when the tray closes. */
    fieldFocusRequester: FocusRequester? = null,
    /** Tapped into the field while the tray was open. */
    onFieldFocus: () -> Unit = {},
    /** Height the bar sits above. Null means the IME's guarded inset decides. */
    composerBottomInset: Dp? = null,
    showEmojiButton: Boolean = false,
    hasAttachments: Boolean = false,
    sims: List<SimCard> = emptyList(),
    currentSimId: Int = -1,
    onCycleSim: () -> Unit = {},
    voiceEnabled: Boolean = false,
    voiceMaxSeconds: Int = VoiceNotePolicy.MAX_SECONDS,
    onVoiceStart: () -> Boolean = { false },
    onVoiceFinish: () -> Unit = {},
    onVoiceCancel: () -> Unit = {},
    /** What the microphone is hearing, 0..1, for the button's live meter. */
    voiceLevel: Float = 0f,
    /** Told when a recording starts and stops, so the caller can poll the mic. */
    onRecordingChanged: (Boolean) -> Unit = {},
    /** One-tap replies shown above the field; empty hides the row (#483). */
    suggestions: List<ReplySuggestion> = emptyList(),
    onSuggestion: (ReplySuggestion) -> Unit = {},
    onOpenTemplates: (() -> Unit)? = null,
    accentColorOverride: Color? = null,
    replyQuotePrefix: String = ""
) {
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    var recording by remember { mutableStateOf(false) }
    var arm by remember { mutableStateOf(VoiceArm.NONE) }
    // How far the slide has carried the bar's contents, in pixels; read only by
    // the offset lambda so a drag costs a layout pass, not a recomposition.
    var slideDx by remember { mutableFloatStateOf(0f) }
    // The finger is down on the circle. The microphone only opens once that
    // press has become a hold, so tapping the button records nothing. Named
    // apart from the send circle's own schedule-hold, which shadows a plain
    // `holding` further down this composable.
    var micHeld by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableStateOf(0L) }

    // Stops once, whichever comes first: the finger leaving the screen or the
    // carrier's size budget running out. The flag is what keeps a release after
    // an automatic stop from sending a second note.
    fun stopRecording(send: Boolean) {
        if (!recording) return
        recording = false
        arm = VoiceArm.NONE
        slideDx = 0f
        if (send) onVoiceFinish() else onVoiceCancel()
    }

    LaunchedEffect(micHeld) {
        if (!micHeld || recording) return@LaunchedEffect
        // A tap is not a recording: the press has to last before the microphone
        // opens. Releasing first cancels this effect, so no file is ever made.
        delay(VoiceGesture.HOLD_DELAY_MS)
        if (!micHeld || recording) return@LaunchedEffect
        if (!onVoiceStart()) {
            // No microphone, or no permission for one: end the press rather
            // than leaving a stuck bar behind.
            micHeld = false
            return@LaunchedEffect
        }
        recording = true
        arm = VoiceArm.NONE
        slideDx = 0f
    }

    LaunchedEffect(recording) {
        onRecordingChanged(recording)
        if (!recording) return@LaunchedEffect
        elapsedMs = 0L
        val startedAt = android.os.SystemClock.elapsedRealtime()
        while (recording && android.os.SystemClock.elapsedRealtime() - startedAt < voiceMaxSeconds * 1000L) {
            elapsedMs = android.os.SystemClock.elapsedRealtime() - startedAt
            delay(100)
        }
        if (recording) {
            elapsedMs = android.os.SystemClock.elapsedRealtime() - startedAt
            android.widget.Toast.makeText(
                context, context.getString(R.string.chat_voice_max_reached), android.widget.Toast.LENGTH_SHORT
            ).show()
            stopRecording(send = true)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // The tray replaces the keyboard's slot, so while it is open the bar
            // clears nothing and the tray sits directly under it. Closed, the
            // guarded IME inset is the only thing that decides the padding.
            .then(
                if (composerBottomInset != null) Modifier.padding(bottom = composerBottomInset)
                else Modifier.imeGuardedPadding()
            )
    ) {
        if (draft.isNotEmpty() || replyQuotePrefix.isNotEmpty()) {
            val countedText = if (replyQuotePrefix.isNotEmpty()) "$replyQuotePrefix\n$draft" else draft
            val smsStats = remember(countedText) { SmsSegmentCounter.count(countedText) }
            val counterColor = when {
                smsStats.segments > 1 -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = ("${smsStats.remaining}/${smsStats.segments}" +
                            if (smsStats.isUnicode) " · UCS-2" else "").inAppNumerals(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = counterColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Typing a Persian/Arabic word should flip the field, so the caret and
        // every following line sit on the right (#362). First strong character
        // only: a message's own direction is decided differently (see
        // BidiText.direction), but flipping the caret mid-word would be worse
        // than the message's final alignment being imperfect.
        val draftStyle = MaterialTheme.typography.bodyLarge.copy(
            // BasicTextField does not inherit a colour the way TextField did; an
            // unset ink rendered the draft almost invisible on the pill.
            color = MaterialTheme.colorScheme.onSurface,
            textDirection = BidiText.firstStrongDirection(draft).toTextDirection()
        )
        LaunchedEffect(draftStyle.textDirection) {
            android.util.Log.d("ComposerDirection", "dir=${draftStyle.textDirection}")
        }
        // Google Messages' composer row is one 56dp-tall pill with a 28dp
        // corner, beside a 56dp circle. Measured off its own dump: the field and
        // both circle states are [..,2032][..,2186] on a 440dpi screen.
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.inputPill,
            tonalElevation = 2.dp,
            shadowElevation = 1.dp,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            // A new line makes the pill taller; ease that instead of snapping.
            modifier = Modifier
                .weight(1f)
                .animateContentSize(
                    animationSpec = motionSpring<IntSize>(LocalReduceMotion.current)
                )
        ) {
            Box {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            if (!attachEnabled) {
                                if (onOpenTemplates != null) {
                                    IconButton(
                                        onClick = onOpenTemplates,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Quickreply,
                                            stringResource(R.string.quick_templates_title),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                } else if (showEmojiButton) {
                                    IconButton(
                                        onClick = onEmojiToggle,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.EmojiEmotions,
                                            stringResource(R.string.icon_emoji),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else IconButton(onClick = onAttach) {
                                // One ring, one animation: the plus turns 45° into the
                                // cross that closes the tray, so closing it is the same
                                // control it was opened with.
                                val turn by animateFloatAsState(
                                    targetValue = if (attachOpen) 45f else 0f,
                                    animationSpec = motionSpring(LocalReduceMotion.current),
                                    label = "attachTurn"
                                )
                                // GM badges the attach button with a dot that overlaps the
                                // ring's top-right; the ring shows through as broken
                                // because the dot carries a ring of field colour around it.
                                Box {
                                    Icon(
                                        Icons.Rounded.AddCircleOutline,
                                        stringResource(
                                            if (attachOpen) R.string.common_close
                                            else R.string.icon_attach
                                        ),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.rotate(turn)
                                    )
                                    val dot = MaterialTheme.colorScheme.composerAttachDot
                                    // A dot colour has no text equivalent, so it names
                                    // itself; scripts/test-composer-dot.sh uses this.
                                    LaunchedEffect(dot) {
                                        android.util.Log.d(
                                            "ComposerDot",
                                            "color=#%06X".format(dot.toArgb() and 0xFFFFFF)
                                        )
                                    }
                                    Box(
                                        Modifier
                                            .align(Alignment.TopEnd)
                                            // Sits *on* the ring, not outside it: GM's
                                            // dot centre is 0.99·r from the ring centre.
                                            .offset(x = (-1).dp, y = 1.dp)
                                            // GM's dot measures ~5dp across; the 8dp box
                                            // is the cut-out ring plus that dot.
                                            .size(8.dp)
                                            // The badge belongs to "something to
                                            // attach", so it fades with the turn.
                                            .alpha(if (attachOpen) 0f else 1f)
                                            .background(MaterialTheme.colorScheme.inputPill, CircleShape)
                                            .padding(1.5.dp)
                                            .background(dot, CircleShape)
                                    )
                                }
                            }
                        }
                        Box(Modifier.weight(1f)) {
                            if (draft.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = draftStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 16.dp)
                                )
                            }
                            BasicTextField(
                                value = draft,
                                onValueChange = onDraftChange,
                                textStyle = draftStyle,
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    imeAction = androidx.compose.ui.text.input.ImeAction.Default,
                                    capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences
                                ),
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // Handed back when the tray closes, so the
                                    // crossed attach button returns typing to the
                                    // field it came from.
                                    .then(
                                        if (fieldFocusRequester != null)
                                            Modifier.focusRequester(fieldFocusRequester)
                                        else Modifier
                                    )
                                    .onFocusChanged { if (it.isFocused) onFieldFocus() }
                                    .padding(vertical = 16.dp)
                            )
                        }
                        if (SimSwitcher.shouldShowSwitch(sims.size)) {
                            val simLabel = when {
                                sims.size >= 3 -> "D"
                                else -> "${SimSwitcher.selectedIndex(currentSimId, sims) + 1}"
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { onCycleSim() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_sim_vector),
                                    stringResource(R.string.chat_switch_sim),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = simLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                        if (showEmojiButton && attachEnabled) {
                            IconButton(onClick = onEmojiToggle, modifier = Modifier.size(48.dp)) {
                                Icon(
                                    Icons.Rounded.EmojiEmotions, stringResource(R.string.icon_emoji),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                if (recording) {
                        // Drawn over the field rather than in place of it: taking
                        // the text field out of the composition drops its focus,
                        // and the IME closes under a finger that is still
                        // recording. The overlay swallows taps so the field
                        // underneath cannot be edited mid-recording.
                        val barMode = VoiceBar.modeFor(arm)
                        val slideCap = with(LocalDensity.current) { 40.dp.toPx() }
                        val thresholdPx = with(LocalDensity.current) {
                            VoiceGesture.THRESHOLD_DP.dp.toPx()
                        }
                        val armedBubble = barMode == VoiceBarMode.CANCEL
                        // The hint is a chat bubble of its own: it pops in with
                        // the recording, stretches while it is pulled, and turns
                        // into the error container once the release would drop
                        // the note. Only the arm changes the colour, so the two
                        // animations never run at frame rate.
                        val bubbleFill by animateColorAsState(
                            targetValue = if (armedBubble) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.surfaceContainerLowest,
                            animationSpec = motionTween<Color>(reduceMotion, Motion.DURATION_SHORT4),
                            label = "voiceBubbleFill"
                        )
                        val bubbleInk by animateColorAsState(
                            targetValue = if (armedBubble) MaterialTheme.colorScheme.onErrorContainer
                            else MaterialTheme.colorScheme.onSurface,
                            animationSpec = motionTween<Color>(reduceMotion, Motion.DURATION_SHORT4),
                            label = "voiceBubbleInk"
                        )
                        val bubblePop = remember {
                            Animatable(if (reduceMotion) 1f else VoiceBar.BUBBLE_POP_FROM)
                        }
                        LaunchedEffect(Unit) {
                            bubblePop.animateTo(
                                1f,
                                motionSpring(
                                    reduceMotion,
                                    ComposerSwap.DAMPING,
                                    ComposerSwap.STIFFNESS
                                )
                            )
                        }
                        Row(
                            Modifier
                                .matchParentSize()
                                .background(MaterialTheme.colorScheme.inputPill)
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            awaitPointerEvent().changes.forEach { it.consume() }
                                        }
                                    }
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Google Messages' bar, measured off its own composer:
                            // a steady white dot, the counter, the discard bin, a
                            // left chevron and "Slide to cancel", then the red
                            // disc. The row stays at full contrast; only an armed
                            // cancel changes its colour.
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    // Follows the finger with a layout-only read,
                                    // so a drag does not recompose the bar.
                                    .offset {
                                        IntOffset(
                                            VoiceBar.slideOffset(slideDx, slideCap).roundToInt(),
                                            0
                                        )
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                            Box(
                                Modifier
                                    .size(12.dp)
                                    .background(MaterialTheme.colorScheme.onSurface, CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                VoiceNotePolicy.elapsedLabel(elapsedMs),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(8.dp))
                            val cancelLabel = stringResource(R.string.chat_voice_cancel_recording)
                            // The bin, the arrow and the hint sit in one bubble.
                            // While the finger holds, the bin is the target the
                            // slide is aimed at, not a button: it is drawn but
                            // not clickable, which is exactly how Google Messages
                            // renders it mid-hold.
                            Row(
                                Modifier
                                    .weight(1f)
                                    // Read in the layer pass, so following the
                                    // finger costs no recomposition.
                                    .graphicsLayer {
                                        val pull = VoiceBar.bubbleProgress(slideDx, thresholdPx)
                                        scaleX = bubblePop.value * VoiceBar.bubbleScaleX(pull)
                                        scaleY = bubblePop.value * VoiceBar.bubbleScaleY(pull)
                                    }
                                    .background(bubbleFill, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(24.dp)
                                        .semantics { contentDescription = cancelLabel },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline, null,
                                        tint = bubbleInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Icon(
                                    Icons.Rounded.ChevronLeft, null,
                                    tint = bubbleInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    stringResource(VoiceBar.hintRes(barMode)),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = bubbleInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    // The hint shares the row with the counter,
                                    // so it gives way first when space runs out.
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            }
                        }
                }
            }
        }
        // The send circle is always there, dimmed while there is nothing to
        // send, and inert until then — combinedClickable is gated on [ready], so
        // an empty tap cannot fire and holding it schedules nothing. Round 2 of
        // #347 hid it instead; the row then looked unfinished on an empty chat.
        val ready = canSend(draft, hasAttachments)
        // An empty composer has nothing to send, so the circle is the way into a
        // voice note instead — the same swap Google Messages makes, and the only
        // affordance this adds to the row.
        val micMode = showsVoiceButton(voiceEnabled, draft, hasAttachments)
        val sendLabel = stringResource(R.string.icon_send)
        val sendReduceMotion = LocalReduceMotion.current
        val present by animateFloatAsState(
            targetValue = if (ready || micMode) 1f else 0.38f,
            animationSpec = motionTween(sendReduceMotion, Motion.DURATION_SHORT4),
            label = "sendPresence"
        )
        // Holding Send shrinks the circle, and the date picker opens once it has
        // finished shrinking — the press reads as "this is doing something"
        // instead of the calendar appearing under a finger that is still down.
        var holding by remember { mutableStateOf(false) }
        val holdScale by animateFloatAsState(
            targetValue = if (holding) 0.8f else 1f,
            animationSpec = motionTween(sendReduceMotion, Motion.DURATION_MEDIUM1),
            label = "sendHold"
        )
        LaunchedEffect(holding) {
            if (!holding) return@LaunchedEffect
            // Let the shrink finish and sit small for a beat: at the animation's
            // own duration the circle was back to full size by the time the
            // dialog covered it, so the press looked like nothing happened.
            delay(Motion.DURATION_MEDIUM1.toLong() + 220L)
            android.util.Log.d("ScheduleHold", "shrunk, opening the picker")
            onSchedule()
            holding = false
        }
        Spacer(Modifier.width(8.dp))
        // One slot, three meanings: record, send, and send-for-a-locked-note.
        // WhatsApp's composer keeps one accent-filled circle through all three
        // and swaps only the glyph, so the button never blinks out of the row.
        // The disc turns red for the length of a note and for nothing else.
        val circleMode = ComposerButton.modeFor(micMode)
        val glyph = ComposerButton.glyphFor(circleMode)
        val voiceLabel = stringResource(R.string.icon_voice)
        val accent = accentColorOverride ?: MaterialTheme.colorScheme.primary
        val onAccent = if (accentColorOverride != null) {
            Color(ChatStylePalette.contrastTextArgb(accentColorOverride.toArgb().toLong() and 0xFFFFFFFFL))
        } else {
            MaterialTheme.colorScheme.onPrimary
        }
        val pillColor = MaterialTheme.colorScheme.inputPill
        val usesAccent = ComposerButton.usesAccentFill(circleMode, recording)
        val fillTarget = if (usesAccent) accent
        else MaterialTheme.colorScheme.recordActive
        val inkTarget = if (usesAccent) onAccent
        else MaterialTheme.colorScheme.onRecordActive
        val discColor by animateColorAsState(
            targetValue = fillTarget,
            animationSpec = motionTween(reduceMotion, Motion.DURATION_SHORT4),
            label = "composerDiscColor"
        )
        val discInk by animateColorAsState(
            targetValue = inkTarget,
            animationSpec = motionTween(reduceMotion, Motion.DURATION_SHORT4),
            label = "composerDiscInk"
        )
        // The disc's resolved colour and glyph have no text equivalent, so they
        // name themselves; scripts assert the WhatsApp-parity palette here.
        LaunchedEffect(circleMode, glyph, recording, fillTarget, inkTarget) {
            android.util.Log.d(
                "VoiceButton",
                "fill=#%06X ink=#%06X pill=#%06X accent=#%06X mode=%s glyph=%s recording=%b"
                    .format(
                        fillTarget.toArgb() and 0xFFFFFF,
                        inkTarget.toArgb() and 0xFFFFFF,
                        pillColor.toArgb() and 0xFFFFFF,
                        accent.toArgb() and 0xFFFFFF,
                        circleMode.name, glyph.name, recording
                    )
            )
        }
        Box(
            Modifier
                .size(56.dp)
                .graphicsLayer {
                    alpha = present
                    // Only Send shrinks under a long press; the hold-to-record
                    // disc has its own halo and must stay put under the finger.
                    scaleX = if (circleMode == ComposerCircle.Send) holdScale else 1f
                    scaleY = scaleX
                }
                .background(discColor, CircleShape)
                // Record keeps the press-and-hold gesture; an empty composer's
                // send circle is inert until there is something to send or a
                // long press to schedule.
                .then(
                    when (circleMode) {
                        ComposerCircle.Record -> Modifier.pointerInput(voiceMaxSeconds) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                micHeld = true
                                var dragX = 0f
                                var peakPull = 0f
                                val threshold = VoiceGesture.THRESHOLD_DP.dp.toPx()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    // Follow the finger that started the note; a
                                    // second pointer (a palm, or a tap on the
                                    // overlay) must not stall the drag.
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.first()
                                    if (!change.pressed) {
                                        change.consume()
                                        break
                                    }
                                    dragX += change.positionChange().x
                                    // Nothing is armed until the microphone is
                                    // actually open; before that this is a tap.
                                    if (recording) {
                                        slideDx = dragX
                                        peakPull = maxOf(
                                            peakPull,
                                            VoiceBar.bubbleProgress(dragX, threshold)
                                        )
                                        arm = VoiceGesture.armFor(dragX, threshold)
                                    }
                                    change.consume()
                                }
                                micHeld = false
                                // A press shorter than the hold delay never
                                // opened the microphone, so there is no note to
                                // send and nothing to clean up.
                                if (!recording) return@awaitEachGesture
                                // The bubble's stretch is pixels, which a UI
                                // dump cannot see; the pull that reached it is
                                // what the regression script asserts instead.
                                android.util.Log.d(
                                    "VoiceBubble",
                                    String.format(
                                        java.util.Locale.ROOT,
                                        "peak=%.2f armed=%b",
                                        peakPull,
                                        arm == VoiceArm.CANCEL
                                    )
                                )
                                stopRecording(send = arm != VoiceArm.CANCEL)
                            }
                        }
                        ComposerCircle.Send -> Modifier.combinedClickable(
                            enabled = ready,
                            onClick = onSend,
                            onLongClick = if (schedulingEnabled) ({ holding = true }) else null
                        )
                    }
                )
                .semantics {
                    contentDescription =
                        if (circleMode == ComposerCircle.Record) voiceLabel else sendLabel
                },
            contentAlignment = Alignment.Center
        ) {
                // The live meter: a translucent ring that grows with the voice,
                // so a recording has motion while the finger is down.
                if (recording) {
                    // A quiet microphone would otherwise leave the meter frozen,
                    // so the ring also breathes on its own; the voice rides on top
                    // of that. Reduce motion keeps it at a still, faint ring.
                    val breathe = if (reduceMotion) 0f else {
                        val pulse = rememberInfiniteTransition(label = "recordHalo")
                        pulse.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(900, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "recordHaloPulse"
                        ).value
                    }
                    Box(
                        Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                val grow = 1f + HALO_GROWTH * voiceLevel + HALO_BREATHE_GROWTH * breathe
                                scaleX = grow
                                scaleY = grow
                            }
                            .background(
                                MaterialTheme.colorScheme.recordActive.copy(
                                    alpha = HALO_MIN_ALPHA + HALO_ALPHA * voiceLevel +
                                        HALO_BREATHE_ALPHA * breathe
                                ),
                                CircleShape
                            )
                    )
                }
            AnimatedContent(
                targetState = glyph,
                transitionSpec = {
                    val spec = motionTween<Float>(reduceMotion, Motion.DURATION_SHORT4)
                    val settle = motionSpring<Float>(
                        reduceMotion, ComposerSwap.DAMPING, ComposerSwap.STIFFNESS
                    )
                    // WhatsApp pinches the old glyph out and springs the new one
                    // in; the settle overshoots a little so the swap has weight.
                    (fadeIn(settle) +
                        scaleIn(initialScale = ComposerSwap.SCALE, animationSpec = settle))
                        .togetherWith(
                            fadeOut(spec) +
                                scaleOut(targetScale = ComposerSwap.SCALE, animationSpec = spec)
                        )
                },
                label = "composerGlyph"
            ) { shown ->
                // This Compose version has no rotateIn/rotateOut, so the turn
                // comes from the content scope's own transition: the outgoing
                // glyph spins away to one side and the incoming one unwinds from
                // the other, reading as one circle turning over.
                val turn by transition.animateFloat(
                    transitionSpec = { motionTween(reduceMotion, Motion.DURATION_SHORT4) },
                    label = "composerGlyphTurn"
                ) { state ->
                    if (reduceMotion) 0f else when (state) {
                        EnterExitState.PreEnter -> -ComposerSwap.TURN_DEGREES
                        EnterExitState.PostExit -> ComposerSwap.TURN_DEGREES
                        else -> 0f
                    }
                }
                Box(Modifier.graphicsLayer { rotationZ = turn }) {
                    when (shown) {
                        ComposerGlyph.Wave -> Icon(
                            painterResource(R.drawable.ic_voice_wave), null,
                            tint = discInk,
                            modifier = Modifier.size(28.dp)
                        )
                        ComposerGlyph.Send -> Icon(
                            Icons.AutoMirrored.Rounded.Send, null,
                            tint = discInk,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
        }
    }
}

/**
 * The one-tap replies above the composer (#483). Tapping one puts its text in
 * the message box rather than sending it, so the user still sees what leaves
 * their phone.
 */
@Composable
internal fun SuggestionChips(
    suggestions: List<ReplySuggestion>,
    onPick: (ReplySuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        suggestions.forEach { suggestion ->
            val label = stringResource(suggestion.label)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onPick(suggestion) }
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/** How far a finger has to travel before releasing a recording cancels it. */
private const val SLIDE_CANCEL_DP = 72

/** The live meter behind the record disc: growth and opacity against the voice. */
private const val HALO_GROWTH = 0.45f
private const val HALO_MIN_ALPHA = 0.22f
private const val HALO_ALPHA = 0.35f
private const val HALO_BREATHE_GROWTH = 0.22f
private const val HALO_BREATHE_ALPHA = 0.20f

@Composable
internal fun SimPickerDialog(
    sims: List<SimCard>,
    currentSimId: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableIntStateOf(currentSimId) }
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_retry_sim)) },
        text = {
            Column {
                sims.forEach { sub ->
                    val label = simOptionLabel(context, sub)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { selected = sub.subscriptionId }
                    ) {
                        RadioButton(
                            selected = selected == sub.subscriptionId,
                            onClick = { selected = sub.subscriptionId }
                        )
                        Text(label)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSelect(selected) }) { Text(stringResource(R.string.chat_retry)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.chat_cancel)) }
        }
    )
}

@Composable
internal fun ForwardPicker(
    contacts: List<Contact>,
    conversations: List<Conversation>,
    onPick: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val targets = remember(contacts, conversations, query) {
        ForwardTargets.build(contacts, conversations, query)
    }
    // A phone number or a typed search reads left to right even when the
    // window runs RTL: plain Text inherits the window direction, and an RTL
    // paragraph reorders the digits and separators of "+98 912 762 0912" or
    // "*21*2258#" into "0912 762 98+" (#405 follow-up).
    val queryDirection = BidiText.firstStrongDirection(query)
    val queryStyle = LocalTextStyle.current.copy(
        textDirection = queryDirection.toTextDirection()
    )
    // A text direction is invisible in a `uiautomator` dump, so report what
    // this picker painted with, as ComposerDirection does for the composer.
    LaunchedEffect(queryDirection, targets.size) {
        android.util.Log.d(
            "ForwardBidi",
            "query dir=${queryDirection.toTextDirection()} rows=${targets.size}"
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_forward_to)) },
        text = {
            Column {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.chat_search_contacts)) },
                    singleLine = true,
                    textStyle = queryStyle,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 300.dp)) {
                    items(targets, key = { it.number }) { target ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(target.number, target.name.orEmpty()) }
                                .padding(vertical = 8.dp)
                        ) {
                            PersonAvatar(target.number, size = 36.dp)
                            Spacer(Modifier.width(12.dp))
                            val name = target.name
                            Column {
                                Text(
                                    name ?: formatPhoneNumber(target.number),
                                    style = LocalTextStyle.current.copy(
                                        textDirection = if (name != null) {
                                            BidiText.firstStrongDirection(name).toTextDirection()
                                        } else {
                                            TextDirection.Ltr
                                        }
                                    ),
                                    fontWeight = FontWeight.Medium
                                )
                                if (name != null) {
                                    Text(
                                        formatPhoneNumber(target.number),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.chat_cancel)) }
        }
    )
}
