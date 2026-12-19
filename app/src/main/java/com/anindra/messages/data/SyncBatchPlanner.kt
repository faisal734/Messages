package com.anindra.messages.data

import kotlin.math.abs

/**
 * Pure-logic helpers for streaming large initial SMS imports without loading
 * the entire provider table into memory or running O(N^2) dedupe scans.
 */
object SyncBatchPlanner {
    /** Fits inside one 2 MB CursorWindow (including multi-byte scripts) and stays under SQLite's 999-bind cap. */
    const val PROVIDER_PAGE_SIZE = 500

    /** Publish the inbox once this many newest messages land so recent chats appear quickly. */
    const val INITIAL_PUBLISH_ROWS = 1_000

    /** Minimum gap between intermediate list refreshes during the remainder of an initial import. */
    const val PROGRESS_PUBLISH_INTERVAL_MS = 1_500L

    const val FANOUT_WINDOW_MS = 120_000L
    const val UNLINKED_WINDOW_MS = 86_400_000L

    internal const val TAIL_DIGITS = 4
    internal const val SHORT_DIGITS_MAX = 6

    fun rangeBounds(timestamp: Long, windowMs: Long): Pair<Long, Long> {
        val lo = if (timestamp < Long.MIN_VALUE + windowMs) Long.MIN_VALUE else timestamp - windowMs
        val hi = if (timestamp > Long.MAX_VALUE - windowMs) Long.MAX_VALUE else timestamp + windowMs
        return lo to hi
    }

    /** True when [timestamp] can fall strictly within [windowMs] of any row in `[minTs, maxTs]`. */
    fun mayOverlapRange(timestamp: Long, minTs: Long, maxTs: Long, windowMs: Long): Boolean {
        val (lo, hi) = rangeBounds(timestamp, windowMs)
        return maxTs > lo && minTs < hi
    }

    fun digitsOnly(input: String): String {
        val sb = StringBuilder(input.length)
        for (i in input.indices) {
            val c = input[i]
            if (c.isDigit()) sb.append(c)
        }
        return sb.toString()
    }
}

/**
 * Unboxed `(sysId, normalizedDate)` table that sorts newest-first in place via
 * heapsort (guaranteed O(N log N), O(1) extra space, no recursion).
 */
class SmsIdDateIndex(initialCapacity: Int = 256) {
    private var ids = LongArray(initialCapacity.coerceAtLeast(16))
    private var dates = LongArray(initialCapacity.coerceAtLeast(16))

    var size: Int = 0
        private set

    fun add(sysId: Long, normalizedDate: Long) {
        if (size == ids.size) {
            val next = ids.size * 2
            ids = ids.copyOf(next)
            dates = dates.copyOf(next)
        }
        ids[size] = sysId
        dates[size] = normalizedDate
        size++
    }

    fun toIdsNewestFirst(): LongArray {
        val n = size
        if (n <= 1) return ids.copyOf(n)
        for (start in (n ushr 1) - 1 downTo 0) {
            siftDown(start, n)
        }
        for (end in n - 1 downTo 1) {
            swap(0, end)
            siftDown(0, end)
        }
        return ids.copyOf(n)
    }

    // Min-heap on (date, id) so extracting to the tail leaves (date DESC, id DESC).
    private fun siftDown(rootStart: Int, count: Int) {
        var root = rootStart
        while (true) {
            val left = (root shl 1) + 1
            if (left >= count) return
            var target = if (isOlder(ids[root], dates[root], ids[left], dates[left])) root else left
            val right = left + 1
            if (right < count && !isOlder(ids[target], dates[target], ids[right], dates[right])) {
                target = right
            }
            if (target == root) return
            swap(root, target)
            root = target
        }
    }

    private fun isOlder(idA: Long, dateA: Long, idB: Long, dateB: Long): Boolean =
        dateA < dateB || (dateA == dateB && idA < idB)

    private fun swap(i: Int, j: Int) {
        val ti = ids[i]
        ids[i] = ids[j]
        ids[j] = ti
        val td = dates[i]
        dates[i] = dates[j]
        dates[j] = td
    }
}

/**
 * In-memory conversation lookup indexed by lowercased canonical address and
 * trailing 4 digits so sync matches spelling variants without O(C) table scans.
 */
class ConversationAddressIndex {
    private data class Entry(val id: Long, val address: String)

    private val byCanonical = HashMap<String, Long>()
    private val byTail = HashMap<String, MutableList<Entry>>()
    private val shortNumeric = ArrayList<Entry>()

    private val groupByCanonical = HashMap<String, Long>()
    private val groupByTail = HashMap<String, MutableList<Entry>>()
    private val groupShortNumeric = ArrayList<Entry>()

    val size: Int
        get() = byCanonical.size + groupByCanonical.size

    fun put(id: Long, address: String, canonicalKey: String, isGroup: Boolean = false) {
        val canonicalMap = if (isGroup) groupByCanonical else byCanonical
        if (canonicalMap.putIfAbsent(canonicalKey, id) != null) return
        if (hasLetter(address)) return
        val digits = SyncBatchPlanner.digitsOnly(address)
        if (digits.isEmpty()) return
        val entry = Entry(id, address)
        if (digits.length >= SyncBatchPlanner.TAIL_DIGITS) {
            val tailMap = if (isGroup) groupByTail else byTail
            val tail = digits.substring(digits.length - SyncBatchPlanner.TAIL_DIGITS)
            tailMap.getOrPut(tail) { ArrayList(2) }.add(entry)
        }
        if (digits.length <= SyncBatchPlanner.SHORT_DIGITS_MAX) {
            (if (isGroup) groupShortNumeric else shortNumeric).add(entry)
        }
    }

    fun find(
        address: String,
        canonicalKey: String,
        samePerson: (String, String) -> Boolean = AddressIdentity::samePerson
    ): Long? {
        byCanonical[canonicalKey]?.let { return it }
        val alphabetic = hasLetter(address)
        val digits = if (alphabetic) "" else SyncBatchPlanner.digitsOnly(address)
        if (digits.isNotEmpty()) {
            matchNumeric(address, digits, byTail, shortNumeric, samePerson)?.let { return it }
        }
        if (groupByCanonical.isEmpty()) return null
        groupByCanonical[canonicalKey]?.let { return it }
        if (digits.isNotEmpty()) {
            return matchNumeric(address, digits, groupByTail, groupShortNumeric, samePerson)
        }
        return null
    }

    private fun matchNumeric(
        address: String,
        digits: String,
        tailMap: Map<String, List<Entry>>,
        shorts: List<Entry>,
        samePerson: (String, String) -> Boolean
    ): Long? {
        if (digits.length >= SyncBatchPlanner.TAIL_DIGITS) {
            val tail = digits.substring(digits.length - SyncBatchPlanner.TAIL_DIGITS)
            tailMap[tail]?.forEach { if (samePerson(it.address, address)) return it.id }
        }
        if (digits.length <= SyncBatchPlanner.SHORT_DIGITS_MAX && shorts.isNotEmpty()) {
            shorts.forEach { if (samePerson(it.address, address)) return it.id }
        }
        return null
    }

    private fun hasLetter(s: String): Boolean {
        for (i in s.indices) {
            if (s[i].isLetter()) return true
        }
        return false
    }
}

/**
 * Per-conversation sliding window for matching duplicate group-SMS fan-out rows
 * inside [windowMs] without executing a SQLite query for every inserted row.
 */
class RecentFanoutWindow(
    private val descending: Boolean = true,
    private val windowMs: Long = SyncBatchPlanner.FANOUT_WINDOW_MS
) {
    private data class Entry(
        val timestamp: Long,
        val isMe: Boolean,
        val body: String,
        val rowId: Long
    )

    private val perConvo = HashMap<Long, ArrayDeque<Entry>>()

    fun findMatch(conversationId: Long, timestamp: Long, isMe: Boolean, body: String): Long? {
        val queue = perConvo[conversationId] ?: return null
        evictExpired(queue, timestamp)
        if (queue.isEmpty()) {
            perConvo.remove(conversationId)
            return null
        }
        var bestId: Long? = null
        var bestDelta = Long.MAX_VALUE
        for (entry in queue) {
            if (entry.isMe != isMe || entry.body != body) continue
            val delta = abs(entry.timestamp - timestamp)
            if (delta < windowMs && delta < bestDelta) {
                bestDelta = delta
                bestId = entry.rowId
            }
        }
        return bestId
    }

    fun record(conversationId: Long, timestamp: Long, isMe: Boolean, body: String, rowId: Long) {
        val queue = perConvo.getOrPut(conversationId) { ArrayDeque(4) }
        evictExpired(queue, timestamp)
        queue.addLast(Entry(timestamp, isMe, body, rowId))
    }

    private fun evictExpired(queue: ArrayDeque<Entry>, currentTs: Long) {
        while (queue.isNotEmpty()) {
            val head = queue.first()
            val expired = if (descending) {
                head.timestamp - currentTs >= windowMs
            } else {
                currentTs - head.timestamp >= windowMs
            }
            if (expired) queue.removeFirst() else break
        }
    }
}

/** Decides when to emit intermediate UI refresh notifications during a streaming initial import. */
class SyncPublishGate(
    private val firstPublishRows: Int = SyncBatchPlanner.INITIAL_PUBLISH_ROWS,
    private val intervalMs: Long = SyncBatchPlanner.PROGRESS_PUBLISH_INTERVAL_MS
) {
    private var publishedFirst = false
    private var lastPublishedAt = 0L

    fun shouldPublish(importedSoFar: Int, addedInBatch: Int, nowMs: Long): Boolean {
        if (addedInBatch <= 0) return false
        if (!publishedFirst) {
            if (importedSoFar >= firstPublishRows) {
                publishedFirst = true
                lastPublishedAt = nowMs
                return true
            }
            return false
        }
        if (nowMs - lastPublishedAt >= intervalMs) {
            lastPublishedAt = nowMs
            return true
        }
        return false
    }
}
