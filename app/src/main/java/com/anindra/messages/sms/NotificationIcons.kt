package com.anindra.messages.sms

import android.content.Context
import com.anindra.messages.MessagesApplication
import com.anindra.messages.R
import com.anindra.messages.data.NotificationIconStyle

fun NotificationIconStyle.smallIconRes(): Int = when (this) {
    NotificationIconStyle.DEFAULT -> R.drawable.ic_stat_message
    NotificationIconStyle.HEART -> R.drawable.ic_stat_heart
    NotificationIconStyle.ENVELOPE -> R.drawable.ic_stat_envelope
    NotificationIconStyle.STAR -> R.drawable.ic_stat_star
    NotificationIconStyle.BELL -> R.drawable.ic_stat_bell
    NotificationIconStyle.BOLT -> R.drawable.ic_stat_bolt
    NotificationIconStyle.PAPER_PLANE -> R.drawable.ic_stat_paper_plane
    NotificationIconStyle.FORUM -> R.drawable.ic_stat_forum
    NotificationIconStyle.SHIELD -> R.drawable.ic_stat_shield
    NotificationIconStyle.SMILE -> R.drawable.ic_stat_smile
}

internal fun notificationSmallIconRes(context: Context, conversationId: Long? = null): Int {
    val app = context.applicationContext as? MessagesApplication ?: return R.drawable.ic_stat_message
    return app.repository.settings.notificationIconFor(conversationId).smallIconRes()
}
