package com.anindra.messages.sms

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.anindra.messages.MainActivity
import com.anindra.messages.MessagesApplication
import com.anindra.messages.R
import com.anindra.messages.data.MessageReminder

/** Fires a local notification when a user-set message reminder is due. */
class MessageReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        val app = context.applicationContext as? MessagesApplication ?: return
        val settings = app.repository.settings
        val reminder = settings.messageReminders.firstOrNull { it.id == reminderId } ?: return
        settings.removeMessageReminder(reminderId)
        postNotification(context, reminder)
    }

    private fun postNotification(context: Context, reminder: MessageReminder) {
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_conversation_address", reminder.address)
            putExtra("open_message_id", reminder.messageId)
        }
        val pi = PendingIntent.getActivity(
            context,
            (REQUEST_BASE + reminder.id.toInt()),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = reminder.senderName.ifBlank { reminder.address }
            .ifBlank { context.getString(R.string.app_name) }
        val text = reminder.snippet.ifBlank { context.getString(R.string.reminder_notif_fallback_body) }
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(notificationSmallIconRes(context, reminder.conversationId))
            .setColor(notificationAccentColorInt(context, reminder.conversationId))
            .setContentTitle(context.getString(R.string.reminder_notif_title, title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(
                (NOTIF_BASE + (reminder.id % 10000).toInt()),
                notif
            )
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted.
        }
    }

    companion object {
        const val ACTION_REMIND = "com.anindra.messages.MESSAGE_REMINDER"
        private const val EXTRA_REMINDER_ID = "reminder_id"
        private const val CHANNEL_ID = "message_reminders"
        private const val REQUEST_BASE = 41000
        private const val NOTIF_BASE = 42000

        private fun ensureChannel(context: Context) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
            }
            nm.createNotificationChannel(channel)
        }

        fun schedule(context: Context, reminder: MessageReminder) {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, MessageReminderReceiver::class.java)
            intent.setPackage(context.packageName)
            intent.action = ACTION_REMIND
            intent.putExtra(EXTRA_REMINDER_ID, reminder.id)
            val pi = PendingIntent.getBroadcast(
                context,
                REQUEST_BASE + (reminder.id % 10000).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val showIntent = Intent(context, MainActivity::class.java)
                showIntent.setPackage(context.packageName)
                val showPi = PendingIntent.getActivity(
                    context,
                    REQUEST_BASE + (reminder.id % 10000).toInt(),
                    showIntent,
                    PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(reminder.triggerAtMillis, showPi), pi)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminder.triggerAtMillis, pi)
            }
        }

        fun cancel(context: Context, reminderId: Long) {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, MessageReminderReceiver::class.java).apply {
                setPackage(context.packageName)
                action = ACTION_REMIND
                putExtra(EXTRA_REMINDER_ID, reminderId)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                REQUEST_BASE + (reminderId % 10000).toInt(),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) alarmManager.cancel(pi)
        }

        /** Re-registers pending future reminders after boot or app update. */
        fun sync(context: Context) {
            val app = context.applicationContext as? MessagesApplication ?: return
            val now = System.currentTimeMillis()
            val all = app.repository.settings.messageReminders
            val active = all.filter { it.triggerAtMillis > now }
            if (active.size != all.size) {
                app.repository.settings.setMessageReminders(active)
            }
            active.forEach { schedule(context, it) }
        }
    }
}
