package com.anindra.messages.ui

import com.anindra.messages.data.Message
import com.anindra.messages.data.SavedMessages

/** Pure derivation of the "Message details" rows, kept out of the composable so
 *  the classification is unit tested. Localization happens in the UI. */
object MessageDetails {
    enum class Kind { SMS, MMS, LOCAL }
    enum class Direction { TO, FROM }
    enum class Status { SENDING, SENT, DELIVERED, RECEIVED, FAILED, SAVED, UNKNOWN }

    fun kind(transport: String): Kind = when {
        transport.equals(SavedMessages.TRANSPORT_LOCAL, ignoreCase = true) -> Kind.LOCAL
        transport.equals("mms", ignoreCase = true) -> Kind.MMS
        else -> Kind.SMS
    }

    fun direction(isMe: Boolean): Direction = if (isMe) Direction.TO else Direction.FROM

    fun status(status: String): Status = when (status) {
        SavedMessages.STATUS_SAVED -> Status.SAVED
        "sending" -> Status.SENDING
        "sent" -> Status.SENT
        "delivered" -> Status.DELIVERED
        "received" -> Status.RECEIVED
        "failed" -> Status.FAILED
        else -> Status.UNKNOWN
    }

    /** Epoch millis of the delivery confirmation, or null when the message was
     *  never delivered (incoming, still sending, failed, or no report). */
    fun deliveredAt(message: Message): Long? =
        message.deliveredAt.takeIf { status(message.status) == Status.DELIVERED && it > 0 }

    sealed class DeliveryDetailState {
        data class Exact(val timestamp: Long) : DeliveryDetailState()
        data object DeliveredNoTime : DeliveryDetailState()
        data object None : DeliveryDetailState()
    }

    /** Classifies the delivery details line honestly without inventing missing timestamps. */
    fun deliveryDetailState(message: Message): DeliveryDetailState = when {
        status(message.status) != Status.DELIVERED -> DeliveryDetailState.None
        message.deliveredAt > 0L -> DeliveryDetailState.Exact(message.deliveredAt)
        else -> DeliveryDetailState.DeliveredNoTime
    }

    /** Best-known send time in epoch millis: provider DATE_SENT when available,
     *  or the row's own timestamp for outgoing messages. Null when unknown on incoming. */
    fun sentTimestamp(message: Message): Long? = when {
        message.sentAt > 0L -> message.sentAt
        message.isMe && message.timestamp > 0L -> message.timestamp
        else -> null
    }

    /**
     * Maps Android Telephony.Sms `type` and `status` constants to app message status strings.
     * Constants used inline so this helper stays pure JVM and unit-testable without Robolectric:
     * - MESSAGE_TYPE_INBOX = 1, MESSAGE_TYPE_SENT = 2, MESSAGE_TYPE_OUTBOX = 4,
     *   MESSAGE_TYPE_FAILED = 5, MESSAGE_TYPE_QUEUED = 6
     * - STATUS_COMPLETE = 0, STATUS_PENDING = 32, STATUS_FAILED = 64
     */
    fun statusFromProvider(type: Int, providerStatus: Int): String = when {
        type == 1 -> "received"
        type == 5 -> "failed"
        type == 4 || type == 6 -> "sending"
        type == 2 -> if (providerStatus == 0) "delivered" else "sent"
        providerStatus == 64 -> "failed"
        providerStatus == 32 -> "sending"
        else -> "sending"
    }

    fun kindLabel(kind: Kind): String = when (kind) {
        Kind.MMS -> "MMS"
        Kind.LOCAL -> "Local"
        Kind.SMS -> "SMS"
    }

    /** What a sent bubble's meta line says after the time. */
    enum class Meta { SENDING, DELIVERED, SAVED, KIND }

    /**
     * The word after the time on one of your own messages.
     *
     * "Delivered" needs both the delivery-reports switch and a confirmed
     * delivery: the switch is what asked the network for the confirmation, so
     * without it the row can only ever be "sent" and the line falls back to the
     * message kind. Kept here rather than inline so the bubble and the details
     * sheet cannot drift apart, and so a switch that is off cannot be mistaken
     * for a lost delivery report.
     */
    fun meta(rawStatus: String, deliveryReports: Boolean): Meta = when {
        rawStatus == SavedMessages.STATUS_SAVED -> Meta.SAVED
        deliveryReports && status(rawStatus) == Status.DELIVERED -> Meta.DELIVERED
        rawStatus == "sending" -> Meta.SENDING
        else -> Meta.KIND
    }
}
