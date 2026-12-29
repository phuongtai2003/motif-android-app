package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.shuffleRecipe
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest

private const val SEED = 7

class ShuffleDesignTest {
    @Test
    fun `the recipe is shuffled with the templates and presets of the repository`() = runTest {
        val recipe = Recipe(
            template = "music_card_03",
            title = "Tidal Glass",
            slots = emptyMap(),
            tokens = emptyMap(),
            tags = listOf("calm"),
        ).resolved(musicCard03)
        val locks = ShuffleLocks(tokens = setOf("radius"))
        val shuffleDesign = ShuffleDesign(FakeTemplateRepository())

        val result = shuffleDesign(recipe, locks, Random(SEED))

        val expected = shuffleRecipe(recipe, locks, listOf(musicCard03), samplePresets, Random(SEED))
        assertEquals(expected, assertIs<ShuffleResult.Shuffled>(result))
    }
}
