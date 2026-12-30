package dev.taiphuong.motif.domain.taste.model

import kotlin.test.Test
import kotlin.test.assertEquals

class FeelChangeTest {
    @Test
    fun `an answer moves its own slider by a tenth`() {
        val middle = Feel()

        assertEquals(middle.copy(sharpness = 0.4f), middle.changedBy(FeelChange.SOFTER_CORNERS))
        assertEquals(middle.copy(sharpness = 0.6f), middle.changedBy(FeelChange.SHARPER_CORNERS))
        assertEquals(middle.copy(density = 0.4f), middle.changedBy(FeelChange.MORE_SPACE))
        assertEquals(middle.copy(density = 0.6f), middle.changedBy(FeelChange.LESS_SPACE))
    }

    @Test
    fun `a slider near its end stops there`() {
        assertEquals(1f, Feel(sharpness = 0.95f).changedBy(FeelChange.SHARPER_CORNERS).sharpness)
        assertEquals(0f, Feel(density = 0.05f).changedBy(FeelChange.MORE_SPACE).density)
    }
}
