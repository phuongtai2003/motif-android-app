package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class WeightedPickTest {
    private val tones = listOf("warm", "cool", "earthy", "pastel", "neon", "mono", "midnight")

    @Test
    fun `one picked tone of seven with 10 more than the others comes in 55 percent`() {
        val random = Random(7)
        val tastes = Tastes(mapOf(Tag(TagKind.TONE, "neon") to 11.0))

        val picked = List(1_000) {
            val weights = drawWeightsOfOneDesign(tastes, random)
            tones.pickByWeight(random) { weights.weightOf(TagKind.TONE, it) }
        }

        assertEquals(0.55, picked.count { it == "neon" } / 1_000.0, absoluteTolerance = 0.04)
    }
}
