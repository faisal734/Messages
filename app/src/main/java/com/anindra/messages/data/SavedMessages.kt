package com.anindra.messages.data

/**
 * Reserved local-only conversation for personal notes and drafts ("Saved messages").
 * Rows stored inside it use `sys_id = 0`, `transport = "local"`, and `status = "saved"`,
 * so carrier radios and system SMS/MMS provider sync never touch them.
 */
object SavedMessages {
    const val ADDRESS = "saved_messages"
    const val TRANSPORT_LOCAL = "local"
    const val STATUS_SAVED = "saved"

    fun isSaved(address: String?): Boolean =
        address?.equals(ADDRESS, ignoreCase = true) == true

    fun isLocalMessage(transport: String?, status: String?): Boolean =
        transport.equals(TRANSPORT_LOCAL, ignoreCase = true) ||
            status.equals(STATUS_SAVED, ignoreCase = true)

    fun canCompose(address: String?): Boolean =
        isSaved(address) || address.isNullOrBlank() || AddressIdentity.isReplyable(address)
}
