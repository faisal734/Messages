package com.anindra.messages.ui

/** One Phone row as Contacts hands it over: a name, a number, and its profile. */
data class ContactRow(val name: String?, val number: String?, val workProfile: Boolean = false)

/**
 * The contact list every picker offers.
 *
 * The personal and the work profile are queried separately but are one list to
 * the user, so a number saved in both is offered once, keeping the personal
 * spelling. A row without a name or a number cannot be offered at all.
 */
object ContactRoster {

    fun merge(rows: List<ContactRow>): List<Contact> {
        val out = mutableListOf<Contact>()
        val seen = HashSet<String>()
        for (row in rows) {
            val name = row.name?.let(com.anindra.messages.data.ContactPhoneMatcher::stripBidiAndSpaces)
                ?.takeIf { it.isNotEmpty() } ?: continue
            val number = row.number?.let(com.anindra.messages.data.ContactPhoneMatcher::stripBidiAndSpaces)
                ?.takeIf { it.isNotEmpty() } ?: continue
            val key = com.anindra.messages.data.ContactPhoneMatcher.asciiDigitsOnly(number)
                .ifEmpty { number }
            if (seen.add(key)) {
                out += Contact(name, number, row.workProfile)
            }
        }
        return out
    }
}
