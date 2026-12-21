package com.anindra.messages.data

/** User-created inbox category tab with keyword, sender, and manual thread matching. */
data class CustomCategory(
    val id: String,
    val name: String,
    val iconKey: String = "label",
    val keywords: List<String> = emptyList(),
    val senders: List<String> = emptyList(),
    val convoIds: Set<Long> = emptySet()
) {
    /** True when [convo] belongs to this custom category by manual assignment, sender, or keyword. */
    fun matches(convo: Conversation): Boolean {
        if (convo.id in convoIds) return true
        for (sender in senders) {
            val p = sender.trim()
            if (p.isEmpty()) continue
            val hit = if (p.any { it.isLetter() } || convo.address.any { it.isLetter() }) {
                convo.address.trim().equals(p, ignoreCase = true) ||
                    convo.name.contains(p, ignoreCase = true)
            } else {
                AddressIdentity.samePerson(convo.address, p)
            }
            if (hit) return true
        }
        for (kw in keywords) {
            val p = kw.trim()
            if (p.isNotEmpty() && convo.snippet.contains(p, ignoreCase = true)) return true
        }
        return false
    }

    companion object {
        val ICON_KEYS = listOf("label", "work", "family", "shopping", "school", "travel", "finance", "star")

        fun parseList(raw: String): List<String> =
            raw.split(',', '،', '\n')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
    }
}

/** Pure JVM serializer for [CustomCategory] lists so unit tests run without Android runtime stubs. */
object CustomCategoriesCodec {
    private const val RECORD_SEP = '\u001E'
    private const val FIELD_SEP = '\u001F'
    private const val LIST_SEP = '\u001D'

    private fun escape(s: String): String = s
        .replace("\\", "\\\\")
        .replace(RECORD_SEP.toString(), "\\r")
        .replace(FIELD_SEP.toString(), "\\f")
        .replace(LIST_SEP.toString(), "\\l")

    private fun unescape(s: String): String {
        val out = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    '\\' -> { out.append('\\'); i += 2; continue }
                    'r' -> { out.append(RECORD_SEP); i += 2; continue }
                    'f' -> { out.append(FIELD_SEP); i += 2; continue }
                    'l' -> { out.append(LIST_SEP); i += 2; continue }
                }
            }
            out.append(c)
            i++
        }
        return out.toString()
    }

    fun encode(items: List<CustomCategory>): String = items.joinToString(RECORD_SEP.toString()) { c ->
        listOf(
            escape(c.id),
            escape(c.name),
            escape(c.iconKey),
            c.keywords.joinToString(LIST_SEP.toString()) { escape(it) },
            c.senders.joinToString(LIST_SEP.toString()) { escape(it) },
            c.convoIds.joinToString(",")
        ).joinToString(FIELD_SEP.toString())
    }

    fun decode(raw: String?): List<CustomCategory> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(RECORD_SEP).mapNotNull { rec ->
            if (rec.isBlank()) return@mapNotNull null
            val parts = rec.split(FIELD_SEP)
            if (parts.size < 6) return@mapNotNull null
            val id = unescape(parts[0]).trim()
            val name = unescape(parts[1]).trim()
            if (id.isEmpty() || name.isEmpty()) return@mapNotNull null
            val iconKey = unescape(parts[2]).ifBlank { "label" }
            val keywords = if (parts[3].isBlank()) emptyList()
            else parts[3].split(LIST_SEP).map { unescape(it).trim() }.filter { it.isNotEmpty() }
            val senders = if (parts[4].isBlank()) emptyList()
            else parts[4].split(LIST_SEP).map { unescape(it).trim() }.filter { it.isNotEmpty() }
            val convoIds = if (parts[5].isBlank()) emptySet()
            else parts[5].split(',').mapNotNull { it.toLongOrNull() }.toSet()
            CustomCategory(id, name, iconKey, keywords, senders, convoIds)
        }
    }
}
