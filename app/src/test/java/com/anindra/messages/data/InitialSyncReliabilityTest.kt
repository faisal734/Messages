package com.anindra.messages.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class InitialSyncReliabilityTest {

    private val main: File by lazy {
        generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/src/main") }
            .firstOrNull { File(it, "java").isDirectory }
            ?: error("app/src/main not found")
    }

    private fun src(rel: String) = File(main, "java/com/anindra/messages/$rel").readText()

    @Test
    fun syncFromSystemQueuesOverlappingCallsAndDoesNotLockOutOnFailure() {
        val repo = src("data/Repository.kt")
        val sync = repo.substringAfter("fun syncFromSystem()")
            .substringBefore("\n    /** One-shot heal")

        assertTrue(
            "overlapping sync requests must be queued instead of dropped",
            sync.contains("syncPending = true") && sync.contains("val rerun = syncPending")
        )
        val genericCatch = sync.substringAfter("} catch (e: Exception) {")
            .substringBefore("} finally {")
        assertFalse(
            "a failed initial sync must not mark firstImportDone = true",
            genericCatch.contains("settings.firstImportDone = true")
        )
        assertTrue(
            "SMS query must retry without SUBSCRIPTION_ID if the provider rejects it",
            sync.contains("hasSubIdColumn = false") &&
                sync.contains("retrying SMS query without SUBSCRIPTION_ID")
        )
    }

    @Test
    fun requeryFromSystemQueuesWhenSyncIsAlreadyRunning() {
        val repo = src("data/Repository.kt")
        val requery = repo.substringAfter("fun requeryFromSystem()")
            .substringBefore("\n    /** Recomputes snippet")

        assertTrue(
            "requeryFromSystem must queue initial sync if syncRunning is true",
            requery.contains("syncPending = true") &&
                requery.contains("syncPendingInitial = true")
        )
    }

    @Test
    fun mainActivityImportsAndObservesImmediatelyOnSmsAccessGrant() {
        val activity = src("MainActivity.kt")
        val defaultSms = activity.substringAfter("private val defaultSmsLauncher =")
            .substringBefore("private var navRoute")
        assertTrue(
            "defaultSmsLauncher must trigger requeryFromSystem and observeProviderChanges when READ_SMS is granted",
            defaultSms.contains("Manifest.permission.READ_SMS") &&
                defaultSms.contains("repo.requeryFromSystem()") &&
                defaultSms.contains("repo.observeProviderChanges()")
        )
        val onResume = activity.substringAfter("override fun onResume()")
            .substringBefore("override fun onPause()")
        assertTrue(
            "onResume must gate lastResumeTime update behind hasReadSms",
            Regex("""if \(hasReadSms\) \{[\s\S]*?repo\.observeProviderChanges\(\)[\s\S]*?lastResumeTime = now""")
                .containsMatchIn(onResume)
        )
    }
}
