package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.repository.sampleRecipes
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SampleRecipesTest {
    @Test
    fun `every sample recipe is valid with no repairs`() {
        val templates = readManifests()

        sampleRecipes.forEach { recipe ->
            val result = assertIs<ValidationResult.Valid>(validateRecipe(recipe.toRaw(), templates))
            assertEquals(emptyList(), result.repairs, recipe.title)
        }
    }

    @Test
    fun `the 10 sample recipes have different titles`() {
        assertEquals(10, sampleRecipes.map { it.title }.distinct().size)
    }

    @Test
    fun `there are 4 music cards and 3 samplers and 3 buttons`() {
        assertEquals(
            mapOf("music_card_03" to 4, "sampler_01" to 3, "cta_button_01" to 3),
            sampleRecipes.groupingBy { it.template }.eachCount(),
        )
    }

    @Test
    fun `Tidal Glass is blurred and Paper Lantern is not`() {
        val blurs = sampleRecipes.associate { it.title to it.tokens["blur"] }

        assertEquals(TokenValue.Number(24), blurs["Tidal Glass"])
        assertEquals(TokenValue.Number(0), blurs["Paper Lantern"])
    }
}
