package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.core.testing.fake.SHORT_RECIPE_JSON
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import dev.taiphuong.motif.domain.generation.model.benchmarkCases
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ShortRecipeTest {
    private val request = benchmarkCases.first()

    private fun recipe(name: String) = SHORT_RECIPE_JSON.replace("Tidal Glass", name)

    @Test
    fun `the short prompt names the goal and the text limits and asks only for colors as tokens`() {
        val prompt = buildShortPrompt(request.copy(recentTitles = listOf("Slow Harbor")), musicCard03)

        assertTrue("Goal: music player card, theme \"ocean at dusk\", style glassmorphism, colors cool." in prompt)
        assertTrue("\"title\" at most 24 characters, \"subtitle\" at most 32 characters" in prompt)
        assertTrue("Do not reuse these names: \"Slow Harbor\"" in prompt)
        assertTrue("\"accent\":\"#FF8FB1\"" in prompt)
        listOf("radius", "blur", "pressEase", "template").forEach { assertFalse("\"$it\"" in prompt, it) }
    }

    @Test
    fun `the example in the short prompt is a valid recipe with no repairs`() {
        val example = buildShortPrompt(request, musicCard03).substringAfter("Example:\n")
        val raw = assertIs<ParseResult.Parsed>(parseShortRecipe(example, musicCard03)).raw

        val result = assertIs<ValidationResult.Valid>(validateRecipe(raw, listOf(musicCard03)))
        assertEquals(emptyList(), result.repairs)
        assertEquals("Midnight Player", result.recipe.slots["title"])
    }

    @Test
    fun `the batch prompt lists every request in order`() {
        val prompt = buildShortBatchPrompt(benchmarkCases.take(5), musicCard03)

        assertTrue("1. theme \"ocean at dusk\"" in prompt)
        assertTrue("5. theme \"rainy city cafe\", style minimal, colors mono" in prompt)
        assertTrue("Reply with 5 lines" in prompt)
    }

    @Test
    fun `a batch reply is read in order also inside an array with a code fence`() {
        val reply = "```json\n[${recipe("One")},\n${recipe("Two")}]\n```"

        val names = parseShortRecipes(reply, musicCard03).map { assertIs<ParseResult.Parsed>(it).raw.title }

        assertEquals(listOf<String?>("One", "Two"), names)
    }

    @Test
    fun `a reply that stops before the colors is not accepted`() {
        val reply = """{"name":"Cafe Raindrop","title":"Rainy City Beat","subtitle":"Minimal Music Card"}"""

        val result = assertIs<ParseResult.Failed>(parseShortRecipe(reply, musicCard03))

        assertEquals("These keys are missing: bg, surface, primary, accent, text, tags.", result.error)
    }

    @Test
    fun `a batch reply that is cut off keeps the recipes before the cut`() {
        val results = parseShortRecipes("${recipe("One")}\n{\"name\":\"Tw", musicCard03)

        assertIs<ParseResult.Parsed>(results[0])
        assertTrue("cut off" in assertIs<ParseResult.Failed>(results[1]).error)
        assertEquals(2, results.size)
    }
}
