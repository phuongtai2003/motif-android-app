package dev.taiphuong.motif.core.designsystem

import kotlin.test.Test
import kotlin.test.assertEquals
import platform.Foundation.NSLocale

class IosDecimalsTest {
    @Test
    fun `a phone in Arabic shows its own digits`() {
        val locale = NSLocale("ar-EG")

        assertEquals("١٢٣٤", 1234.0.writtenIn(locale, decimals = 0))
        assertEquals("١٫٥", 1.5.writtenIn(locale, decimals = 1))
    }

    @Test
    fun `a phone in German writes a comma`() {
        assertEquals("1,5", 1.5.writtenIn(NSLocale("de-DE"), decimals = 1))
    }

    @Test
    fun `a phone in English writes a point and no separator between thousands`() {
        val locale = NSLocale("en-US")

        assertEquals("1.5", 1.5.writtenIn(locale, decimals = 1))
        assertEquals("1234", 1234.0.writtenIn(locale, decimals = 0))
    }
}
