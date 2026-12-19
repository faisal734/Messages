package com.anindra.messages.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Random

class InitialSyncOptimizationTest {

    private val main: File by lazy {
        generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "app/src/main") }
            .firstOrNull { File(it, "java").isDirectory }
            ?: error("app/src/main not found")
    }

    private fun src(rel: String) = File(main, "java/com/anindra/messages/$rel").readText()

    @Test
    fun smsIdDateIndexHandlesEmptySingleAndTieBreaking() {
        assertArrayEquals(LongArray(0), SmsIdDateIndex().toIdsNewestFirst())

        val single = SmsIdDateIndex(1)
        single.add(42L, 1_000L)
        assertArrayEquals(longArrayOf(42L), single.toIdsNewestFirst())

        val tied = SmsIdDateIndex()
        tied.add(2L, 500L)
        tied.add(5L, 500L)
        tied.add(1L, 1_000L)
        tied.add(3L, 500L)
        tied.add(9L, 1_000L)
        assertArrayEquals(longArrayOf(9L, 1L, 5L, 3L, 2L), tied.toIdsNewestFirst())
    }

    @Test
    fun smsIdDateIndexSortsSortedReverseAndFiftyThousandRowsNewestFirst() {
        val sorted = SmsIdDateIndex()
        for (i in 100 downTo 1) sorted.add(i.toLong(), i * 10L)
        val sortedOut = sorted.toIdsNewestFirst()
        assertEquals(100L, sortedOut.first())
        assertEquals(1L, sortedOut.last())

        val reversed = SmsIdDateIndex()
        for (i in 1..100) reversed.add(i.toLong(), i * 10L)
        val reversedOut = reversed.toIdsNewestFirst()
        assertEquals(100L, reversedOut.first())
        assertEquals(1L, reversedOut.last())

        val count = 50_000
        val rng = Random(20260501L)
        val dateById = LongArray(count + 1)
        val order = IntArray(count) { it + 1 }
        for (i in count - 1 downTo 1) {
            val j = rng.nextInt(i + 1)
            val tmp = order[i]
            order[i] = order[j]
            order[j] = tmp
        }
        val index = SmsIdDateIndex(64)
        for (id in order) {
            // Reuse buckets heavily so ties on date are exercised at scale.
            val ts = 1_700_000_000_000L + rng.nextInt(10_000) * 1_000L
            dateById[id] = ts
            index.add(id.toLong(), ts)
        }
        assertEquals(count, index.size)
        val result = index.toIdsNewestFirst()
        assertEquals(count, result.size)

        val seen = BooleanArray(count + 1)
        for (i in result.indices) {
            val id = result[i].toInt()
            assertFalse("duplicate id $id", seen[id])
            seen[id] = true
            if (i > 0) {
                val prevId = result[i - 1].toInt()
                val prevDate = dateById[prevId]
                val curDate = dateById[id]
                assertTrue(
                    "out of order at $i: ($prevDate,$prevId) before ($curDate,$id)",
                    prevDate > curDate || (prevDate == curDate && prevId > id)
                )
            }
        }
    }

    @Test
    fun conversationAddressIndexUsesTailBucketsAndPrefersOneToOne() {
        val index = ConversationAddressIndex()
        for (i in 0 until 2_000) {
            val num = "+1555%03d%04d".format(i / 100, (i * 3) % 9_000 + 1_000)
            index.put(i.toLong() + 10L, num, num.lowercase())
        }
        index.put(5_000L, "+966501230456", "+966501230456")
        index.put(5_001L, "966501230456", "+966501230456") // duplicate canonical keeps 5000
        index.put(6_000L, "0501230456", "0501230456", isGroup = true)
        index.put(7_000L, "BankAlert", "bankalert")
        index.put(8_000L, "123", "123")

        var calls = 0
        val sameByLastNine: (String, String) -> Boolean = { a, b ->
            calls++
            SyncBatchPlanner.digitsOnly(a).takeLast(9) == SyncBatchPlanner.digitsOnly(b).takeLast(9)
        }

        // Direct canonical hit does not call samePerson at all.
        assertEquals(7_000L, index.find("BANKALERT", "bankalert", sameByLastNine))
        assertEquals(5_000L, index.find("+966501230456", "+966501230456", sameByLastNine))
        assertEquals(0, calls)

        // Spelling variant matches 1:1 thread via 4-digit tail bucket without scanning all 2,000 rows.
        assertEquals(5_000L, index.find("050-123-0456", "050-123-0456", sameByLastNine))
        assertTrue("expected tail-bucket lookup, got $calls comparisons", calls in 1..5)

        // Alphanumeric sender never matches a numeric conversation even if digits share a tail.
        assertNull(index.find("Code0456", "code0456", sameByLastNine))

        // Group fallback is used when no 1:1 conversation matches.
        index.put(9_000L, "+447700900777", "+447700900777", isGroup = true)
        assertEquals(9_000L, index.find("07700-900-777", "07700-900-777", sameByLastNine))

        // Short codes check the short-numeric list without matching full-length numbers.
        val shortMatch: (String, String) -> Boolean = { a, b ->
            a.length <= SyncBatchPlanner.SHORT_DIGITS_MAX && a.endsWith("123") && b.endsWith("123")
        }
        assertEquals(8_000L, index.find("0123", "0123", shortMatch))
        assertNull(index.find("0123", "0123") { a, b -> a == b })
    }

    @Test
    fun recentFanoutWindowEnforcesStrictWindowPicksClosestAndEvicts() {
        val desc = RecentFanoutWindow(descending = true, windowMs = 120_000L)
        desc.record(1L, 500_000L, true, "hello", 10L)
        desc.record(1L, 450_000L, true, "hello", 11L)
        desc.record(1L, 440_000L, false, "hello", 12L)
        desc.record(2L, 440_000L, true, "hello", 13L)

        // Closest match with same conversation, direction, and body wins.
        assertEquals(11L, desc.findMatch(1L, 445_000L, true, "hello"))
        assertEquals(12L, desc.findMatch(1L, 445_000L, false, "hello"))
        assertNull(desc.findMatch(1L, 445_000L, true, "other"))

        // Strict inequality: 450_000 - 330_000 == 120_000 is excluded, 330_001 matches.
        assertEquals(11L, desc.findMatch(1L, 330_001L, true, "hello"))
        assertNull(desc.findMatch(1L, 330_000L, true, "hello"))

        // Ascending mode works identically in the opposite direction.
        val asc = RecentFanoutWindow(descending = false, windowMs = 120_000L)
        asc.record(1L, 100_000L, false, "hi", 1L)
        assertEquals(1L, asc.findMatch(1L, 219_999L, false, "hi"))
        assertNull(asc.findMatch(1L, 220_000L, false, "hi"))
    }

    @Test
    fun syncPublishGatePublishesAtThresholdThenThrottles() {
        val gate = SyncPublishGate(firstPublishRows = 1_000, intervalMs = 1_500L)
        assertFalse(gate.shouldPublish(500, 500, 100L))
        assertFalse(gate.shouldPublish(1_000, 0, 200L))
        assertTrue(gate.shouldPublish(1_000, 500, 300L))

        assertFalse(gate.shouldPublish(1_500, 500, 1_000L))
        assertFalse(gate.shouldPublish(1_500, 500, 1_799L))
        assertFalse(gate.shouldPublish(1_500, 0, 2_000L))
        assertTrue(gate.shouldPublish(2_000, 500, 2_000L))
    }

    @Test
    fun rangeBoundsAndMayOverlapHandleBoundariesWithoutOverflow() {
        assertEquals(Long.MIN_VALUE to (Long.MIN_VALUE + 120_000L), SyncBatchPlanner.rangeBounds(Long.MIN_VALUE, 120_000L))
        assertEquals((Long.MAX_VALUE - 120_000L) to Long.MAX_VALUE, SyncBatchPlanner.rangeBounds(Long.MAX_VALUE, 120_000L))

        assertFalse(SyncBatchPlanner.mayOverlapRange(220_000L, 0L, 100_000L, 120_000L))
        assertTrue(SyncBatchPlanner.mayOverlapRange(219_999L, 0L, 100_000L, 120_000L))
        assertFalse(SyncBatchPlanner.mayOverlapRange(100_000L, 220_000L, 500_000L, 120_000L))
        assertTrue(SyncBatchPlanner.mayOverlapRange(100_001L, 220_000L, 500_000L, 120_000L))
        assertEquals("966501234567", SyncBatchPlanner.digitsOnly("+966 50-123 4567"))
    }

    @Test
    fun syncProgressIndexAndPageAreMonotonicAndBounded() {
        assertEquals(0f, SyncProgress.index(0, 0), 0.0001f)
        assertEquals(0f, SyncProgress.index(5, -1), 0.0001f)
        assertEquals(SyncProgress.INDEX_END, SyncProgress.index(200, 100), 0.0001f)
        assertEquals(SyncProgress.INDEX_END, SyncProgress.page(0, 0), 0.0001f)
        assertEquals(SyncProgress.INDEX_END, SyncProgress.page(0, 100), 0.0001f)
        assertEquals(SyncProgress.IMPORT_END, SyncProgress.page(100, 100), 0.0001f)
        assertEquals(SyncProgress.IMPORT_END, SyncProgress.page(200, 100), 0.0001f)
        assertTrue(SyncProgress.index(100, 100) <= SyncProgress.page(0, 100))
        assertTrue(SyncProgress.page(10, 100) < SyncProgress.page(90, 100))
    }

    @Test
    fun repositoryInitialSyncWiringKeepsFastPathsIntact() {
        val repo = src("data/Repository.kt")
        val sync = repo.substringAfter("fun syncFromSystem()")
            .substringBefore("\n    /** One-shot heal")

        assertTrue("syncFromSystem should reuse compiled SQLiteStatements", sync.contains("compileStatement("))
        assertTrue("syncFromSystem should index and sort SMS ids newest-first", sync.contains("SmsIdDateIndex"))
        assertTrue("syncFromSystem should skip pruning immediately after an empty import", sync.contains("!startedEmpty"))
        assertTrue(
            "syncFromSystem should bound ABS(timestamp-?) dedupe queries with an indexed range",
            sync.contains("timestamp BETWEEN ? AND ?")
        )
        assertTrue(
            "syncFromSystem should refresh only touched pre-existing conversations when not stale",
            sync.contains("refreshConversationSnippetsFor(")
        )
        assertFalse("Repository must avoid ON CONFLICT( for Android 10 SQLite", repo.contains("ON CONFLICT("))

        val alphaRepair = repo.substringAfter("fun repairAlphanumericSenders(").substringBefore("\n    private fun ")
        val groupRepair = repo.substringAfter("fun repairGroupThreadsBlocking(").substringBefore("\n    private fun ")
        assertTrue("repairAlphanumericSenders should short-circuit on empty DB", alphaRepair.contains("hasAnyRow("))
        assertTrue("repairGroupThreadsBlocking should short-circuit on empty DB", groupRepair.contains("hasAnyRow("))
    }
}
