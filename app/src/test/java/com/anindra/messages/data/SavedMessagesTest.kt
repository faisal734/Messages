package com.anindra.messages.data

import com.anindra.messages.ui.MessageDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SavedMessagesTest {

    private val appDir: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .map { File(it, "app") }
        .firstOrNull { File(it, "src").isDirectory }
        ?: error("app/src not found")

    @Test
    fun savedAddressIsRecognizedAndComposableWithoutBeingDialable() {
        assertTrue(SavedMessages.isSaved(SavedMessages.ADDRESS))
        assertTrue(SavedMessages.isSaved("SAVED_MESSAGES"))
        assertFalse(SavedMessages.isSaved("+15551234567"))
        assertFalse(AddressIdentity.isReplyable(SavedMessages.ADDRESS))
        assertTrue(SavedMessages.canCompose(SavedMessages.ADDRESS))
        assertTrue(SavedMessages.canCompose("+15551234567"))
        assertFalse(SavedMessages.canCompose("HDFC-BANK"))
    }

    @Test
    fun localMessagePredicatesAndDetailsMatch() {
        assertTrue(SavedMessages.isLocalMessage(SavedMessages.TRANSPORT_LOCAL, SavedMessages.STATUS_SAVED))
        assertTrue(SavedMessages.isLocalMessage("local", "sent"))
        assertTrue(SavedMessages.isLocalMessage("sms", "saved"))
        assertFalse(SavedMessages.isLocalMessage("sms", "sent"))

        assertEquals(MessageDetails.Kind.LOCAL, MessageDetails.kind(SavedMessages.TRANSPORT_LOCAL))
        assertEquals("Local", MessageDetails.kindLabel(MessageDetails.Kind.LOCAL))
        assertEquals(MessageDetails.Status.SAVED, MessageDetails.status(SavedMessages.STATUS_SAVED))
        assertEquals(MessageDetails.Meta.SAVED, MessageDetails.meta(SavedMessages.STATUS_SAVED, deliveryReports = true))
        assertEquals(MessageDetails.Meta.SAVED, MessageDetails.meta(SavedMessages.STATUS_SAVED, deliveryReports = false))
    }

    @Test
    fun viewModelGuardsSavedMessagesBeforeRadioSend() {
        val main = File(appDir, "src/main/java/com/anindra/messages/MainActivity.kt").readText()
        val dispatchBody = main.substringAfter("private suspend fun dispatchText(")
            .substringBefore("fun sendMediaMessage(")
        val savedCheck = dispatchBody.indexOf("SavedMessages.isSaved(convo.address)")
        val smsSend = dispatchBody.indexOf("SmsSender.send(")
        val mmsSend = dispatchBody.indexOf("SmsSender.sendMms(")
        assertTrue("dispatchText must intercept SavedMessages before sending", savedCheck in 0 until smsSend)
        assertTrue("dispatchText must intercept SavedMessages before MMS sending", savedCheck in 0 until mmsSend)

        val mediaBody = main.substringAfter("fun sendMediaAlbum(")
            .substringBefore("fun saveMessageImage(")
        val mediaSavedCheck = mediaBody.indexOf("SavedMessages.isSaved(convo.address)")
        val mediaMmsSend = mediaBody.indexOf("SmsSender.sendMms(")
        assertTrue("sendMediaAlbum must intercept SavedMessages before MMS sending", mediaSavedCheck in 0 until mediaMmsSend)
    }

    @Test
    fun repositoryExemptsSavedMessagesFromEmptyCleanupAndMerge() {
        val repo = File(appDir, "src/main/java/com/anindra/messages/data/Repository.kt").readText()
        val cleanupBody = repo.substringAfter("private fun removeEmptiedConversations()")
            .substringBefore("private var providerObserver")
        assertTrue(
            "removeEmptiedConversations must keep SavedMessages rows",
            cleanupBody.contains("SavedMessages.ADDRESS")
        )
        val mergeBody = repo.substringAfter("private fun mergeSplitConversations()")
            .substringBefore("val toMerge = primary.mapNotNull")
        assertTrue(
            "mergeSplitConversations must skip SavedMessages rows",
            mergeBody.contains("SavedMessages.isSaved")
        )
    }
}
