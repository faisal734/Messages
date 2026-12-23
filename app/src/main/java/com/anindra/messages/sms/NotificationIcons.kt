package com.anindra.messages.sms

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.anindra.messages.MessagesApplication
import com.anindra.messages.R
import com.anindra.messages.data.NotificationIconStyle
import com.anindra.messages.ui.theme.NotificationIconColors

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
    NotificationIconStyle.CROWN -> R.drawable.ic_stat_crown
    NotificationIconStyle.DIAMOND -> R.drawable.ic_stat_diamond
    NotificationIconStyle.LOCK -> R.drawable.ic_stat_lock
    NotificationIconStyle.FLAG -> R.drawable.ic_stat_flag
    NotificationIconStyle.LOCATION -> R.drawable.ic_stat_location
    NotificationIconStyle.CAMERA -> R.drawable.ic_stat_camera
    NotificationIconStyle.MUSIC -> R.drawable.ic_stat_music
    NotificationIconStyle.FIRE -> R.drawable.ic_stat_fire
    NotificationIconStyle.GIFT -> R.drawable.ic_stat_gift
    NotificationIconStyle.BOOKMARK -> R.drawable.ic_stat_bookmark
}

fun NotificationIconStyle.defaultColorInt(): Int = NotificationIconColors.argbFor(key)

fun NotificationIconStyle.defaultColor(): Color = NotificationIconColors.colorFor(key)

internal fun notificationSmallIconRes(context: Context, conversationId: Long? = null): Int {
    val app = context.applicationContext as? MessagesApplication ?: return R.drawable.ic_stat_message
    return app.repository.settings.notificationIconFor(conversationId).smallIconRes()
}

internal fun notificationAccentColorInt(context: Context, conversationId: Long? = null): Int {
    val app = context.applicationContext as? MessagesApplication
        ?: return NotificationIconColors.argbFor(NotificationIconStyle.DEFAULT.key)
    return app.repository.settings.notificationIconFor(conversationId).defaultColorInt()
}
