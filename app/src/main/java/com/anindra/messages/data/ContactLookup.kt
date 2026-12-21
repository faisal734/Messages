package com.anindra.messages.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Phone.CONTACT_ID
import android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER
import android.provider.ContactsContract.PhoneLookup

/**
 * Looks up an already-saved contact by phone number, so the profile screen can
 * offer to open one instead of offering to add it again.
 */
data class SavedContact(
    val contactId: String,
    val displayName: String? = null
) {
    /** The row the Contacts app shows for this person. */
    fun viewUri(): Uri = ContentUris.withAppendedId(
        ContactsContract.Contacts.CONTENT_URI,
        contactId.toLongOrNull() ?: 0L
    )
}

object ContactLookup {

    /**
     * The saved contact owning [number], or null when it is not in Contacts.
     *
     * Matching goes through [PhoneNumberUtils.toE164] so a contact stored as
     * "+15558887777" is found for a conversation addressed as "+1 555 888 7777"
     * or "5558887777". Comparison falls back to a digits-only form for numbers
     * libphonenumber cannot parse, so a short or odd entry still matches itself.
     */
    fun find(context: Context, number: String): SavedContact? {
        val wanted = canonical(number) ?: return null
        if (wanted.isEmpty()) return null

        // The platform's phone_lookup is picky about the format it is handed:
        // it accepts E.164 and the national form, but rejects anything shorter
        // and rejects a leading '+' outright. Try each shape in turn.
        for (candidate in queryForms(number, wanted)) {
            val hit = queryLookup(context, candidate, wanted) ?: continue
            return hit
        }
        // Region-agnostic fallback (#444): a contact stored as "+46701234567"
        // must be found for a conversation addressed as "0701234567", which the
        // platform's provider cannot resolve when the country codes differ.
        return scanFor(context, number)
    }

    /** Contact name for [number], or null when no unique contact matches. */
    fun scanNameFor(context: Context, number: String): String? =
        scanFor(context, number)?.displayName

    /** The number shapes worth asking the provider about, best first. */
    fun queryForms(number: String, canonicalNumber: String): List<String> {
        val forms = linkedSetOf<String>()
        forms.addAll(ContactPhoneMatcher.queryCandidates(number))
        val e164 = PhoneNumberUtils.toE164(number, PhoneNumberUtils.region())
        e164?.let {
            forms += it
            ContactPhoneMatcher.asciiDigitsOnly(it).takeIf { d -> d.isNotEmpty() }?.let { d -> forms += d }
        }
        val digits = ContactPhoneMatcher.asciiDigitsOnly(number)
        if (digits.isNotEmpty()) {
            forms += digits
            // Drop a leading country code: providers index the national form too.
            val regionDigits = e164?.let(ContactPhoneMatcher::asciiDigitsOnly)
            if (regionDigits != null && digits.length > regionDigits.length) {
                forms += digits.takeLast(digits.length - 1)
            }
        }
        ContactPhoneMatcher.asciiDigitsOnly(canonicalNumber)
            .takeIf { it.isNotEmpty() }
            ?.let { forms += it }
        return forms.toList()
    }

    private fun queryLookup(context: Context, query: String, wanted: String): SavedContact? {
        if (query.isBlank()) return null
        val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, query)
        // Only columns the phone_lookup view really exposes. Its number column
        // is named "number", not Phone.NUMBER ("number2"), so it is fetched
        // separately below rather than projected here.
        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME
        )
        val candidates: List<Pair<String, String?>> = try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
                val idIdx = c.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIdx = c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                if (idIdx < 0) {
                    emptyList()
                } else {
                    val out = mutableListOf<Pair<String, String?>>()
                    while (c.moveToNext()) {
                        val id = c.getString(idIdx)
                        if (id != null) {
                            val name = if (nameIdx >= 0) c.getString(nameIdx) else null
                            out += id to name
                        }
                    }
                    out
                }
            } ?: emptyList()
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            // A malformed path segment: the provider rejects it outright.
            null
        } catch (_: android.database.sqlite.SQLiteException) {
            null
        } ?: return null

        for ((id, name) in candidates) {
            // The provider matches loosely, so confirm the contact really owns
            // this number before claiming it is already saved.
            val owns = contactNumbers(context, id).any { compareDigits(canonical(it), wanted) }
            if (owns || candidates.size == 1) {
                return SavedContact(contactId = id, displayName = name)
            }
        }
        return null
    }

    private fun contactNumbers(context: Context, contactId: String): List<String> = try {
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(NUMBER),
            "${CONTACT_ID}=?",
            arrayOf(contactId),
            null
        )?.use { c ->
            val n = c.getColumnIndex(NUMBER)
            buildList { if (n >= 0) while (c.moveToNext()) add(c.getString(n) ?: "") }
        }.orEmpty()
    } catch (_: SecurityException) {
        emptyList()
    } catch (_: IllegalArgumentException) {
        emptyList()
    } catch (_: android.database.sqlite.SQLiteException) {
        emptyList()
    }

    /** E.164 where possible, otherwise the last seven digits, which is what
     *  decides a match when a number is too short or malformed to parse. */
    fun canonical(number: String): String? {
        val e164 = PhoneNumberUtils.toE164(number, PhoneNumberUtils.region())
        if (e164 != null) return e164
        val digits = number.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        return if (digits.length > MIN_MATCH_DIGITS) digits.takeLast(MIN_MATCH_DIGITS) else digits
    }

    /**
     * Last-seven-digits comparison, so country-code differences do not matter.
     * Needs at least [MIN_MATCH_DIGITS] digits: alphanumeric sender IDs such as
     * "ABC123" share their digits with each other, and a short code must not be
     * matched to an unrelated contact.
     */
    fun compareDigits(a: String?, b: String?): Boolean {
        if (a.isNullOrEmpty() || b.isNullOrEmpty()) return false
        val x = ContactPhoneMatcher.asciiDigitsOnly(a).takeLast(MIN_MATCH_DIGITS)
        val y = ContactPhoneMatcher.asciiDigitsOnly(b).takeLast(MIN_MATCH_DIGITS)
        return x.length == MIN_MATCH_DIGITS && x == y
    }

    /** Drops the cached contact index so the next scan re-reads Contacts. */
    fun invalidateIndex() {
        synchronized(indexLock) {
            indexEntries = null
            indexByTail = null
            indexByShort = null
        }
    }

    private data class IndexEntry(
        val number: String,
        val digits: String,
        val name: String?,
        val id: String,
        val photoUri: String?,
        val photoId: Long?
    )

    internal sealed class NameLookup {
        data class Hit(val name: String?) : NameLookup()
        object NeedsProvider : NameLookup()
    }

    @Volatile private var indexEntries: List<IndexEntry>? = null
    @Volatile private var indexByTail: Map<String, List<IndexEntry>>? = null
    @Volatile private var indexByShort: Map<String, List<IndexEntry>>? = null
    private val indexLock = Any()

    private fun index(context: Context): List<IndexEntry> {
        synchronized(indexLock) {
            indexEntries?.let { return it }
            if (context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                return emptyList()
            }
            val out = mutableListOf<IndexEntry>()
            val tails = HashMap<String, MutableList<IndexEntry>>()
            val shorts = HashMap<String, MutableList<IndexEntry>>()
            var failed = false
            fun loadEntries(projection: Array<String>) {
                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    projection,
                    null, null, null
                )?.use { c ->
                    val numIdx = c.getColumnIndex(NUMBER)
                    val normIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER)
                    // Phone._ID and Contacts._ID are both "_id"; on the phone table
                    // "_id" is the data row, so the contact id is CONTACT_ID.
                    val idIdx = c.getColumnIndex(CONTACT_ID)
                    val nameIdx = c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    val primaryNameIdx = c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                    val photoIdx = c.getColumnIndex(ContactsContract.Contacts.PHOTO_URI)
                    val photoIdIdx = c.getColumnIndex(ContactsContract.Contacts.PHOTO_ID)
                    while (c.moveToNext()) {
                        val rawNum = if (numIdx >= 0) c.getString(numIdx) else null
                        val normNum = if (normIdx >= 0) c.getString(normIdx) else null
                        val n = rawNum?.takeIf { it.isNotBlank() } ?: normNum ?: continue
                        val digits = ContactPhoneMatcher.asciiDigitsOnly(n)
                        val normDigits = normNum?.let(ContactPhoneMatcher::asciiDigitsOnly).orEmpty()
                        val bestDigits = if (digits.length >= 3) digits else normDigits
                        if (bestDigits.length < 3) continue
                        val primaryName = if (primaryNameIdx >= 0) c.getString(primaryNameIdx) else null
                        val displayName = if (nameIdx >= 0) c.getString(nameIdx) else null
                        val resolvedName = primaryName?.takeIf { !ContactPhoneMatcher.isPhoneLikeName(it, n) }
                            ?: displayName?.takeIf { it.isNotBlank() }
                            ?: primaryName
                        val entry = IndexEntry(
                            ContactPhoneMatcher.normalizeDigits(n),
                            bestDigits,
                            resolvedName,
                            if (idIdx >= 0) (c.getString(idIdx) ?: "") else "",
                            if (photoIdx >= 0) c.getString(photoIdx) else null,
                            if (photoIdIdx >= 0 && !c.isNull(photoIdIdx)) c.getLong(photoIdIdx) else null
                        )
                        if (bestDigits.length >= MIN_MATCH_DIGITS) {
                            out += entry
                            val tail = bestDigits.substring(bestDigits.length - MIN_MATCH_DIGITS)
                            tails.getOrPut(tail) { ArrayList(2) }.add(entry)
                            if (normDigits.length >= MIN_MATCH_DIGITS) {
                                val normTail = normDigits.substring(normDigits.length - MIN_MATCH_DIGITS)
                                if (normTail != tail) {
                                    tails.getOrPut(normTail) { ArrayList(2) }.add(entry)
                                }
                            }
                        } else {
                            shorts.getOrPut(bestDigits) { ArrayList(2) }.add(entry)
                        }
                    }
                }
            }
            try {
                loadEntries(
                    arrayOf(
                        NUMBER,
                        ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER,
                        CONTACT_ID,
                        ContactsContract.Contacts.DISPLAY_NAME,
                        ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
                        ContactsContract.Contacts.PHOTO_URI,
                        ContactsContract.Contacts.PHOTO_ID
                    )
                )
            } catch (_: IllegalArgumentException) {
                // Fallback for OEM providers that reject NORMALIZED_NUMBER / DISPLAY_NAME_PRIMARY.
                out.clear()
                tails.clear()
                shorts.clear()
                try {
                    loadEntries(
                        arrayOf(
                            NUMBER,
                            CONTACT_ID,
                            ContactsContract.Contacts.DISPLAY_NAME,
                            ContactsContract.Contacts.PHOTO_URI,
                            ContactsContract.Contacts.PHOTO_ID
                        )
                    )
                } catch (_: Exception) {
                    failed = true
                }
            } catch (_: Exception) {
                failed = true
            }
            // A failed read (the permission is not granted yet, or the provider
            // briefly refused) must not be remembered: the empty list it left
            // made every avatar resolve to "no photo" for the rest of the
            // process, even after the grant.
            if (!failed) indexByTail = tails
            if (!failed) indexByShort = shorts
            if (!failed) indexEntries = out
            return out
        }
    }

    private fun tailEntries(context: Context, tail: String): List<IndexEntry>? {
        indexByTail?.let { return it[tail].orEmpty() }
        index(context)
        return indexByTail?.let { it[tail].orEmpty() }
    }

    internal fun resolveNameFromIndex(context: Context, number: String): NameLookup {
        val cleaned = ContactPhoneMatcher.normalizeDigits(number)
        if (cleaned.isBlank() || ContactPhoneMatcher.isAlphanumericSender(cleaned)) {
            return NameLookup.Hit(null)
        }
        val wanted = ContactPhoneMatcher.asciiDigitsOnly(cleaned)
        if (wanted.length < 3) return NameLookup.Hit(null)
        if (wanted.length >= MIN_MATCH_DIGITS) {
            val tail = wanted.substring(wanted.length - MIN_MATCH_DIGITS)
            val known = tailEntries(context, tail) ?: return NameLookup.NeedsProvider
            if (known.isEmpty()) return NameLookup.NeedsProvider
            val matches = known.filter {
                ContactPhoneMatcher.samePhoneByTailOrPrefix(
                    it.number,
                    cleaned,
                    regionMatch = AddressIdentity::samePerson
                )
            }
            val best = ContactPhoneMatcher.bestDisplayName(
                matches.map { it.id to it.name },
                cleaned
            )
            return if (!best.isNullOrBlank()) {
                NameLookup.Hit(best)
            } else {
                NameLookup.NeedsProvider
            }
        }
        val shorts = indexByShort ?: run {
            index(context)
            indexByShort ?: return NameLookup.NeedsProvider
        }
        val known = shorts[wanted].orEmpty()
        if (known.isEmpty()) return NameLookup.NeedsProvider
        val best = ContactPhoneMatcher.bestDisplayName(
            known.map { it.id to it.name },
            cleaned
        )
        return if (!best.isNullOrBlank()) {
            NameLookup.Hit(best)
        } else {
            NameLookup.NeedsProvider
        }
    }

    /**
     * Region-agnostic contact lookup: scans the whole Contacts phone table and
     * returns the contact whose number matches [number] by tail + compatibility,
     * but only when the match is unique.
     */
    fun scanFor(context: Context, number: String): SavedContact? =
        match(context, number)?.let { SavedContact(contactId = it.id, displayName = it.name) }

    /**
     * The picture for [number], whether or not only one contact owns it.
     *
     * The index is asked for every copy of the number (the same tail and
     * compatibility test [match] uses), not only for an unambiguous one: a
     * phone book normally keeps the same person twice — a synced copy, a merged
     * raw contact — and requiring a single owner meant all of them stored "no
     * photo" even when one copy had a picture.
     *
     * The provider's own lookup is only consulted for a tail that belongs to a
     * number the comparison could not read: it resolves that spelling exactly,
     * while asking it about every unseen address would put a provider query on
     * every row of a long list.
     */
    fun photoFor(context: Context, number: String): Pair<String?, Long?>? {
        val wanted = SyncBatchPlanner.digitsOnly(number)
        if (wanted.length < MIN_MATCH_DIGITS) return null
        val wantedTail = wanted.substring(wanted.length - MIN_MATCH_DIGITS)
        val known = tailEntries(context, wantedTail).orEmpty()
        val same = known.filter { AddressIdentity.samePerson(it.number, number) }
        same.firstOrNull { it.photoUri != null }?.let { return it.photoUri to it.photoId }
        if (same.isNotEmpty()) return null
        // A tail hit that compares as someone else is a spelling this scan
        // cannot read (a foreign trunk prefix, an odd format). The provider
        // matches the number itself, so it may still find the contact.
        if (known.isEmpty()) return null
        for (form in queryForms(number, canonical(number) ?: number)) {
            providerPhoto(context, form)?.let { return it }
        }
        return null
    }

    /**
     * The provider's answer for one spelling of [query], or null when none of
     * its rows has a photo. A duplicate contact with no picture must not hide
     * the copy that has one, so every row is considered rather than the first.
     */
    private fun providerPhoto(context: Context, query: String): Pair<String?, Long?>? {
        if (query.isBlank()) return null
        val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, query)
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.Contacts.PHOTO_URI,
                    ContactsContract.Contacts.PHOTO_ID
                ),
                null, null, null
            )?.use { c ->
                val uriIdx = c.getColumnIndex(ContactsContract.Contacts.PHOTO_URI)
                if (uriIdx < 0) return null
                val idIdx = c.getColumnIndex(ContactsContract.Contacts.PHOTO_ID)
                val rows = buildList {
                    while (c.moveToNext()) {
                        add(
                            c.getString(uriIdx)?.ifBlank { null } to
                                if (idIdx >= 0 && !c.isNull(idIdx)) c.getLong(idIdx) else null
                        )
                    }
                }
                firstPhoto(rows)
            }
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: android.database.sqlite.SQLiteException) {
            null
        }
    }

    /** The first candidate that actually carries a picture. */
    internal fun firstPhoto(rows: List<Pair<String?, Long?>>): Pair<String?, Long?>? =
        rows.firstOrNull { it.first != null }

    private fun match(context: Context, number: String): IndexEntry? {
        val cleaned = ContactPhoneMatcher.normalizeDigits(number)
        val wanted = ContactPhoneMatcher.asciiDigitsOnly(cleaned)
        if (wanted.length < MIN_MATCH_DIGITS) return null
        val wantedTail = wanted.substring(wanted.length - MIN_MATCH_DIGITS)
        val matches = tailEntries(context, wantedTail).orEmpty().filter {
            ContactPhoneMatcher.samePhoneByTailOrPrefix(
                it.number,
                cleaned,
                regionMatch = AddressIdentity::samePerson
            )
        }
            .distinctBy { it.id }
        if (matches.size != 1) return null
        val e = matches.first()
        return e.takeIf { it.id.isNotBlank() }
    }

    /** Shortest run of digits worth treating as a subscriber number. */
    const val MIN_MATCH_DIGITS = 7
}
