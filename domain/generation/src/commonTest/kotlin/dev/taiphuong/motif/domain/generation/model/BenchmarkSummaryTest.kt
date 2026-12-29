package dev.taiphuong.motif.domain.generation.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BenchmarkSummaryTest {
    private fun rows(valid: Int, millis: List<Long> = List(10) { 5_000L }, retried: Int = 0) =
        millis.mapIndexed { index, time ->
            BenchmarkRow(
                number = index + 1,
                millis = time,
                valid = index < valid,
                usedRetry = index < retried,
                repairs = 0,
                error = null,
                reply = "",
                stats = null,
            )
        }

    @Test
    fun `8 valid rows under 15 seconds pass`() {
        assertTrue(summarize(rows(valid = 8)).passed)
    }

    @Test
    fun `7 valid rows fail`() {
        assertFalse(summarize(rows(valid = 7)).passed)
    }

    @Test
    fun `a row of exactly 15 seconds fails even when all are valid`() {
        assertFalse(summarize(rows(valid = 10, millis = List(9) { 1_000L } + 15_000L)).passed)
    }

    @Test
    fun `a row just under 15 seconds passes`() {
        assertTrue(summarize(rows(valid = 10, millis = List(9) { 1_000L } + 14_999L)).passed)
    }

    @Test
    fun `the counts and the slowest and the median are right`() {
        val millis = listOf(9_000L, 1_000L, 2_000L, 3_000L, 4_000L, 5_000L, 6_000L, 7_000L, 8_000L, 10_000L)

        val summary = summarize(rows(valid = 9, millis = millis, retried = 3))

        assertEquals(9, summary.validCount)
        assertEquals(3, summary.retryCount)
        assertEquals(10_000L, summary.slowestMillis)
        assertEquals(5_500L, summary.medianMillis)
    }
}
