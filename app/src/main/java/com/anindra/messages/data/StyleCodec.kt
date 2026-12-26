package com.anindra.messages.data

/**
 * Pure-Kotlin flat JSON object encoder/decoder for style configs and templates.
 * Avoids Android `org.json` stubs so unit tests run directly on the JVM.
 */
internal object StyleCodec {
    fun encode(entries: Map<String, Any?>): String = buildString {
        append('{')
        var first = true
        for ((k, v) in entries) {
            if (v == null) continue
            if (!first) append(',')
            first = false
            append('"').append(escape(k)).append("\":")
            when (v) {
                is Boolean, is Int, is Long, is Float, is Double -> append(v)
                else -> append('"').append(escape(v.toString())).append('"')
            }
        }
        append('}')
    }

    fun decode(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        val s = raw.trim()
        if (!s.startsWith('{') || !s.endsWith('}')) return emptyMap()
        val result = LinkedHashMap<String, String>()
        var i = 1
        val n = s.length - 1
        while (i < n) {
            while (i < n && (s[i].isWhitespace() || s[i] == ',')) i++
            if (i >= n || s[i] != '"') break
            val (key, afterKey) = readString(s, i) ?: break
            i = afterKey
            while (i < n && s[i].isWhitespace()) i++
            if (i >= n || s[i] != ':') break
            i++
            while (i < n && s[i].isWhitespace()) i++
            if (i >= n) break
            if (s[i] == '"') {
                val (value, afterVal) = readString(s, i) ?: break
                result[key] = value
                i = afterVal
            } else {
                val start = i
                while (i < n && s[i] != ',' && s[i] != '}') i++
                val token = s.substring(start, i).trim()
                if (token != "null") result[key] = token
            }
        }
        return result
    }

    fun encodeList(items: List<SavedStyleTemplate>): String =
        items.joinToString(separator = "\n") {
            "${escapeLine(it.id)}\t${escapeLine(it.name)}\t${escapeLine(it.payload)}"
        }

    fun decodeList(raw: String?): List<SavedStyleTemplate> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split('\t', limit = 3)
                if (parts.size != 3) null
                else SavedStyleTemplate(
                    id = unescapeLine(parts[0]),
                    name = unescapeLine(parts[1]),
                    payload = unescapeLine(parts[2])
                )
            }
            .toList()
    }

    private fun escape(text: String): String = buildString(text.length) {
        for (c in text) when (c) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(c)
        }
    }

    private fun escapeLine(text: String): String =
        text.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "")

    private fun unescapeLine(text: String): String = buildString(text.length) {
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '\\' && i + 1 < text.length) {
                when (text[i + 1]) {
                    '\\' -> append('\\')
                    't' -> append('\t')
                    'n' -> append('\n')
                    else -> append(text[i + 1])
                }
                i += 2
            } else {
                append(c)
                i++
            }
        }
    }

    private fun readString(s: String, start: Int): Pair<String, Int>? {
        if (s[start] != '"') return null
        val out = StringBuilder()
        var i = start + 1
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (val next = s[i + 1]) {
                    '\\' -> out.append('\\')
                    '"' -> out.append('"')
                    'n' -> out.append('\n')
                    'r' -> out.append('\r')
                    't' -> out.append('\t')
                    else -> out.append(next)
                }
                i += 2
            } else if (c == '"') {
                return out.toString() to (i + 1)
            } else {
                out.append(c)
                i++
            }
        }
        return null
    }
}

data class SavedStyleTemplate(
    val id: String,
    val name: String,
    val payload: String
)
