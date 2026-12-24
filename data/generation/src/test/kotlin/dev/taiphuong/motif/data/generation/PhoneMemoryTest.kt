package dev.taiphuong.motif.data.generation

import kotlin.test.assertEquals
import org.junit.Test

private const val TWELVE_GB_IN_BYTES = 12L * 1024 * 1024 * 1024

class PhoneMemoryTest {
    @Test
    fun `a phone with exactly 12 GB has 12 GB`() {
        assertEquals(12, PhoneMemory { TWELVE_GB_IN_BYTES }.totalGb())
    }

    @Test
    fun `a phone with one byte less than 12 GB has 11 GB`() {
        assertEquals(11, PhoneMemory { TWELVE_GB_IN_BYTES - 1 }.totalGb())
    }
}
