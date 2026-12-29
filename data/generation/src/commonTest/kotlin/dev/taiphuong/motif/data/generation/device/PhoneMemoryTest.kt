package dev.taiphuong.motif.data.generation.device

import kotlin.test.Test
import kotlin.test.assertEquals

private const val BYTES_PER_KB = 1024L
private const val BYTES_PER_GB = 1024L * 1024 * 1024
private const val EIGHT_GB_IN_BYTES = 8 * BYTES_PER_GB
private const val TWELVE_GB_IN_BYTES = 12 * BYTES_PER_GB
private const val EMULATOR_BYTES = 4_061_984 * BYTES_PER_KB
private const val VIVO_BYTES = 11_555_136 * BYTES_PER_KB
private const val BYTES_THAT_A_PHONE_HIDES = 500_000_000L

class PhoneMemoryTest {
    @Test
    fun `a phone with exactly 8 GB has 8 GB`() {
        assertEquals(8, PhoneMemory { EIGHT_GB_IN_BYTES }.totalGb())
    }

    @Test
    fun `a phone with exactly 12 GB has 12 GB`() {
        assertEquals(12, PhoneMemory { TWELVE_GB_IN_BYTES }.totalGb())
    }

    @Test
    fun `a phone with one byte less than 12 GB has 12 GB`() {
        assertEquals(12, PhoneMemory { TWELVE_GB_IN_BYTES - 1 }.totalGb())
    }

    @Test
    fun `phones with 12 and 8 and 6 and 4 and 3 GB that see a little less have that many GB`() {
        val sizes = listOf(12, 8, 6, 4, 3)

        assertEquals(sizes, sizes.map { PhoneMemory { it * BYTES_PER_GB - BYTES_THAT_A_PHONE_HIDES }.totalGb() })
    }

    @Test
    fun `the emulator that sees a little less than 4 GB has 4 GB`() {
        assertEquals(4, PhoneMemory { EMULATOR_BYTES }.totalGb())
    }

    @Test
    fun `the vivo that sees a little more than 11 GB has 12 GB`() {
        assertEquals(12, PhoneMemory { VIVO_BYTES }.totalGb())
    }
}
