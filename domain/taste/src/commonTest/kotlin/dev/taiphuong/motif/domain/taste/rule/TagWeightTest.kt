package dev.taiphuong.motif.domain.taste.rule

import kotlin.test.Test
import kotlin.test.assertEquals

class TagWeightTest {
    private val learned = listOf(0.0, 2.0, -5.0)

    @Test
    fun `a tag that is not picked weighs 1 plus what was learned and at least a tenth`() {
        assertEquals(listOf(1.0, 3.0, 0.1), learned.map { tagWeight(isPicked = false, learned = it) })
    }

    @Test
    fun `a picked tag weighs 10 more`() {
        assertEquals(listOf(11.0, 13.0, 6.0), learned.map { tagWeight(isPicked = true, learned = it) })
    }
}
