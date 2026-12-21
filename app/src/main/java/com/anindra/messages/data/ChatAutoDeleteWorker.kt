package com.anindra.messages.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.anindra.messages.MessagesApplication

/** Periodically purges expired messages for conversations with per-chat auto-delete enabled. */
class ChatAutoDeleteWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = (applicationContext as MessagesApplication).repository
        repo.purgeExpiredChatMessages()
        if (!repo.settings.hasActiveChatAutoDelete()) {
            ChatAutoDeleteScheduler.sync(applicationContext, false)
        }
        return Result.success()
    }
}
