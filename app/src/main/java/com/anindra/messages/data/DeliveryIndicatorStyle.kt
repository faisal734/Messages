package com.anindra.messages.data

/**
 * Visual style for outgoing message delivery indicators shown beside the time.
 */
enum class DeliveryIndicatorStyle(val storageValue: String) {
    /** Text labels only: "Sent", "Delivered", "Sending", "Failed". */
    TEXT("text"),

    /** Classic monochrome checkmarks: single check (sent), double check (delivered). */
    CHECKS("checks"),

    /** WhatsApp-style checkmarks: muted single check, accented double check on delivery. */
    COLORED_CHECKS("colored_checks"),

    /** Combined checkmark icon and concise text status. */
    TEXT_AND_CHECKS("text_and_checks"),

    /** Minimal geometric dots: outlined ring (sent), filled dot (delivered). */
    DOTS("dots"),

    /** Envelope indicator: closed mail (sent), opened/read mail (delivered). */
    ENVELOPE("envelope");

    companion object {
        fun fromStorage(value: String?): DeliveryIndicatorStyle =
            entries.firstOrNull { it.storageValue == value } ?: TEXT
    }
}
