package com.anindra.messages.sms

import com.anindra.messages.R

/**
 * Exact reason an outgoing SMS/MMS failed to send, mapped from real Android
 * SmsManager result codes, permission/radio pre-flight checks, or network timeout.
 */
enum class SendFailureReason(val key: String) {
    GENERIC("generic"),
    NO_SERVICE("no_service"),
    RADIO_OFF("radio_off"),
    AIRPLANE_MODE("airplane_mode"),
    NO_SIM("no_sim"),
    PERMISSION_DENIED("permission_denied"),
    INVALID_ADDRESS("invalid_address"),
    LIMIT_EXCEEDED("limit_exceeded"),
    SHORT_CODE_BLOCKED("short_code_blocked"),
    FDN_BLOCKED("fdn_blocked"),
    NULL_PDU("null_pdu"),
    TIMEOUT("timeout"),
    MMS_FAILED("mms_failed");

    fun messageRes(): Int = when (this) {
        GENERIC -> R.string.send_fail_reason_generic
        NO_SERVICE -> R.string.send_fail_reason_no_service
        RADIO_OFF -> R.string.send_fail_reason_radio_off
        AIRPLANE_MODE -> R.string.send_fail_reason_airplane_mode
        NO_SIM -> R.string.send_fail_reason_no_sim
        PERMISSION_DENIED -> R.string.send_fail_reason_permission
        INVALID_ADDRESS -> R.string.send_fail_reason_invalid_address
        LIMIT_EXCEEDED -> R.string.send_fail_reason_limit_exceeded
        SHORT_CODE_BLOCKED -> R.string.send_fail_reason_short_code
        FDN_BLOCKED -> R.string.send_fail_reason_fdn
        NULL_PDU -> R.string.send_fail_reason_null_pdu
        TIMEOUT -> R.string.send_fail_reason_timeout
        MMS_FAILED -> R.string.send_fail_reason_mms
    }

    companion object {
        fun fromKey(key: String?): SendFailureReason? =
            entries.firstOrNull { it.key == key }

        /**
         * Maps Android SmsManager.RESULT_ERROR_* integers to exact failure reasons.
         * Inline constants keep this helper pure JVM and unit-testable without Robolectric:
         * 1 = GENERIC_FAILURE, 2 = RADIO_OFF, 3 = NULL_PDU, 4 = NO_SERVICE,
         * 5 = LIMIT_EXCEEDED, 6 = FDN_CHECK_FAILURE,
         * 7 = SHORT_CODE_NOT_ALLOWED, 8 = SHORT_CODE_NEVER_ALLOWED.
         */
        fun fromSmsResultCode(resultCode: Int): SendFailureReason = when (resultCode) {
            2 -> RADIO_OFF
            3 -> NULL_PDU
            4 -> NO_SERVICE
            5 -> LIMIT_EXCEEDED
            6 -> FDN_BLOCKED
            7, 8 -> SHORT_CODE_BLOCKED
            else -> GENERIC
        }

        fun fromException(t: Throwable): SendFailureReason = when (t) {
            is SecurityException -> PERMISSION_DENIED
            is IllegalArgumentException -> INVALID_ADDRESS
            else -> GENERIC
        }
    }
}
