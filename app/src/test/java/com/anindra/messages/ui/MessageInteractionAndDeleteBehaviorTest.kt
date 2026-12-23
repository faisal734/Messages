package com.anindra.messages.ui

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageInteractionAndDeleteBehaviorTest {

    private val mainDir: File by lazy {
        generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/src/main/java/com/anindra/messages") }
            .firstOrNull { it.isDirectory }
            ?: error("app/src/main/java/com/anindra/messages not found")
    }

    @Test
    fun bubbleTapTogglesInlinePartsRevealWithoutOpeningDetailsDialog() {
        val chatSource = File(mainDir, "ui/ChatScreen.kt").readText()
        val bubbleCall = chatSource.substringAfter("albumMessages = albumMessages,").substringBefore("onImageTap =")
        assertFalse(
            "tapping a message bubble must not open detailsMessage",
            bubbleCall.contains("detailsMessage = msg")
        )
        assertTrue(
            "tapping a message bubble must toggle revealed state",
            bubbleCall.contains("revealed.removeAll(rowIds)") && bubbleCall.contains("revealed.addAll(rowIds)")
        )

        val chatBubbleBody = chatSource.substringAfter("internal fun ChatBubble(").substringBefore("internal fun reactionBarX(")
        assertTrue(
            "ChatBubble must render inline parts pill when showDetails is active and message is not failed",
            chatBubbleBody.contains("visible = showDetails && !isLockedAndHidden && msg.body.isNotBlank() && msg.status != \"failed\"") &&
                chatBubbleBody.contains("inline_message_parts_pill")
        )
    }

    @Test
    fun messageDetailsDialogShowsPartsDirectlyWithoutMoreDetailsToggle() {
        val chatSource = File(mainDir, "ui/ChatScreen.kt").readText()
        val dialogBody = chatSource.substringAfter("internal fun MessageDetailsDialog(").substringBefore("internal fun MessageNoteEditorDialog(")
        assertFalse(
            "MessageDetailsDialog must not include a More details toggle",
            dialogBody.contains("message_detail_more") || dialogBody.contains("var expanded")
        )
        assertTrue(
            "MessageDetailsDialog must still render chars and parts directly for non-failed messages",
            dialogBody.contains("R.string.message_detail_chars_parts") &&
                dialogBody.contains("status != MessageDetails.Status.FAILED")
        )
    }

    @Test
    fun multiSelectDeleteRespectsPermanentDeleteSetting() {
        val chatSource = File(mainDir, "ui/ChatScreen.kt").readText()
        val deleteSelectionBody = chatSource.substringAfter("fun deleteSelection()").substringBefore("fun lockUnlockSelection()")
        assertTrue(
            "deleteSelection must check permanentDeleteEnabled and call deleteMessageForever",
            deleteSelectionBody.contains("vm.settings.permanentDeleteEnabled") &&
                deleteSelectionBody.contains("vm.deleteMessageForever(it)")
        )
    }

    @Test
    fun permanentMessageDeletionPurgesProviderAndRefreshesSnippet() {
        val repoSource = File(mainDir, "data/Repository.kt").readText()
        val deleteForeverBody = repoSource.substringAfter("fun deleteMessageForeverSuspend(").substringBefore("fun emptyMessageTrashSuspend()")
        assertTrue(
            "deleteMessageForeverSuspend must purge system SMS/MMS provider and refresh snippet",
            deleteForeverBody.contains("purgeProviderMessagesForMessageIds") &&
                deleteForeverBody.contains("refreshConversationSnippetFor")
        )

        val emptyTrashBody = repoSource.substringAfter("fun emptyMessageTrashSuspend()").substringBefore("fun trashedConversations(")
        assertTrue(
            "emptyMessageTrashSuspend must purge system SMS/MMS provider and refresh snippets",
            emptyTrashBody.contains("purgeProviderMessagesForMessageIds") &&
                emptyTrashBody.contains("refreshConversationSnippetFor")
        )
    }

    @Test
    fun appIconOptionLivesOnlyInAppearanceCustomizationNotChatStyleDialog() {
        val chatStyleDialog = File(mainDir, "ui/ChatStyleDialog.kt").readText()
            .substringAfter("internal fun ChatStyleDialog(")
            .substringBefore("internal fun NotificationIconTile(")
        assertFalse(
            "ChatStyleDialog must not contain AppIconStyle selector",
            chatStyleDialog.contains("AppIconTile") || chatStyleDialog.contains("AppIconStyle")
        )
        assertTrue(
            "ChatStyleDialog must contain NotificationIconTile selector",
            chatStyleDialog.contains("NotificationIconTile")
        )

        val appearanceDialog = File(mainDir, "ui/AppearanceCustomizationDialog.kt").readText()
        assertTrue(
            "AppearanceCustomizationDialog must retain AppIconStyle selector",
            appearanceDialog.contains("AppIconTile") && appearanceDialog.contains("AppIconManager.apply")
        )
    }
}
