package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.domain.design.RawRecipe
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.ValidationResult
import dev.taiphuong.motif.domain.design.validateRecipe
import kotlin.test.assertEquals
import kotlin.test.assertIs
import org.junit.Test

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
    fun `there are 4 music cards, 3 samplers and 3 buttons`() {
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

    private fun Recipe.toRaw() = RawRecipe(
        template = template,
        title = title,
        slots = slots,
        tokens = tokens.mapValues { (_, value) ->
            when (value) {
                is TokenValue.Color -> value.hex
                is TokenValue.Number -> value.value.toString()
                is TokenValue.Option -> value.name
            }
        },
        tags = tags,
    )
}
