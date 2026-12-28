package dev.taiphuong.motif.core.designsystem

import kotlin.test.Test
import kotlin.test.assertEquals

class DecimalsTest {
    private val decimalSeparator = 1.5.withDecimals(1)[1]

    @Test
    fun `a number has the asked decimals and is rounded`() {
        assertDecimals("2.5", 2.48, 1)
        assertDecimals("2.48", 2.48, 2)
        assertDecimals("0.1", 0.05, 1)
        assertDecimals("0.05", 0.05, 2)
        assertDecimals("10.0", 9.96, 1)
        assertDecimals("0.0", 0.0, 1)
    }

    @Test
    fun `a whole number has no separator and keeps its sign`() {
        assertEquals("0", 0.withPhoneDigits())
        assertEquals("1234", 1234.withPhoneDigits())
        assertEquals("-8", (-8).withPhoneDigits())
    }

    private fun assertDecimals(expected: String, number: Double, count: Int) {
        assertEquals(expected.replace('.', decimalSeparator), number.withDecimals(count))
    }
}
