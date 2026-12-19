package com.anindra.messages.ui.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Drafts
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.anindra.messages.ui.ChatSchedulePicker
import com.anindra.messages.ui.ScheduledRow

@PreviewLightDark
@Preview(name = "Scheduled message rows", showBackground = true, widthDp = 380)
@Composable
private fun ScheduledRowPreview() {
    Stage {
        ScheduledRow(
            address = "+15551230001",
            label = "Scheduled",
            body = "See you at 6",
            timestamp = SAMPLE_TS,
            onOpenChat = {},
            onReschedule = {},
            onCancel = {}
        )
        ScheduledRow(
            address = "Work group",
            label = "Scheduled",
            body = "Reminder: pay the bill",
            timestamp = SAMPLE_TS_OLD,
            onOpenChat = {},
            onReschedule = {},
            onCancel = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Schedule a message picker", showBackground = true, widthDp = 380, heightDp = 640)
@Composable
private fun ChatSchedulePickerPreview() {
    // The picker is a multi-step dialog; the date and time steps are the two
    // that render distinct content, so both are shown.
    Stage {
        ChatSchedulePicker(
            visible = true,
            step = "date",
            conversationId = 1L,
            address = "+15551230001",
            draft = "See you at 6",
            scheduledDateMillis = SAMPLE_TS,
            scheduledHour = 18,
            scheduledMinute = 30,
            onDateSelected = {},
            onTimeSelected = { _, _ -> },
            onSchedule = { _ -> },
            onDismiss = {}
        )
    }
}

