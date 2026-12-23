package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.domain.design.RawRecipe
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.ValidationResult
import dev.taiphuong.motif.domain.design.validateRecipe
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryDesignRepositoryTest {
    private val repository = InMemoryDesignRepository()

    @Test
    fun `every sample design is valid with no repairs`() = runTest {
        val templates = readManifests()

        repository.observeDesigns().first().forEach { design ->
            val result = assertIs<ValidationResult.Valid>(validateRecipe(design.recipe.toRaw(), templates))
            assertEquals(emptyList(), result.repairs, design.title)
        }
    }

    @Test
    fun `sample designs have unique ids`() = runTest {
        val ids = repository.observeDesigns().first().map { it.id }

        assertEquals(10, ids.distinct().size)
        assertEquals(ids.distinct(), ids)
    }

    @Test
    fun `there are 4 music cards, 3 samplers and 3 buttons`() = runTest {
        val templates = repository.observeDesigns().first().map { it.recipe.template }

        assertEquals(
            mapOf("music_card_03" to 4, "sampler_01" to 3, "cta_button_01" to 3),
            templates.groupingBy {
                it
            }.eachCount(),
        )
    }

    @Test
    fun `Tidal Glass is blurred and Paper Lantern is not`() = runTest {
        val blurs = repository.observeDesigns().first().associate { it.title to it.recipe.tokens["blur"] }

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
