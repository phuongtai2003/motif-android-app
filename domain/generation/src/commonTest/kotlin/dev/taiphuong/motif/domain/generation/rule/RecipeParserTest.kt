package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.domain.design.model.RawRecipe
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RecipeParserTest {
    private val recipe = """
        {"template": "music_card_03", "title": "Tidal Glass",
         "slots": {"title": "Slow Harbor", "subtitle": "Evening Mix"},
         "tokens": {"bg": "#0E2A33", "radius": 32, "surfaceAlpha": 12.5},
         "tags": ["glassmorphism", "calm"]}
    """.trimIndent()

    private val expected = RawRecipe(
        template = "music_card_03",
        title = "Tidal Glass",
        slots = mapOf("title" to "Slow Harbor", "subtitle" to "Evening Mix"),
        tokens = mapOf("bg" to "#0E2A33", "radius" to "32", "surfaceAlpha" to "12.5"),
        tags = listOf("glassmorphism", "calm"),
    )

    private fun parsed(reply: String): RawRecipe = assertIs<ParseResult.Parsed>(parseRecipe(reply)).raw

    private fun failed(reply: String): String = assertIs<ParseResult.Failed>(parseRecipe(reply)).error

    @Test
    fun `a plain JSON object is parsed`() {
        assertEquals(expected, parsed(recipe))
    }

    @Test
    fun `code fences are removed`() {
        assertEquals(expected, parsed("```json\n$recipe\n```"))
    }

    @Test
    fun `text before and after the object is ignored`() {
        assertEquals(expected, parsed("Here is your design:\n$recipe\nEnjoy!"))
    }

    @Test
    fun `braces inside strings do not end the object`() {
        val raw =
            parsed(
                """{"template": "music_card_03", "title": "Curly } {Braces\" }", "slots": {}, "tokens": {}, "tags": []}""",
            )
        assertEquals("Curly } {Braces\" }", raw.title)
    }

    @Test
    fun `only the first of two objects is used`() {
        val raw = parsed("""$recipe {"template": "other"}""")
        assertEquals("music_card_03", raw.template)
    }

    @Test
    fun `a cut-off object fails with a clear error`() {
        assertTrue("cut off" in failed("""{"template": "music_card_03", "slots": {"title": "Slow"""))
    }

    @Test
    fun `a reply with no object fails with a clear error`() {
        assertTrue("no JSON object" in failed("I can't help with that."))
    }

    @Test
    fun `broken JSON inside the braces fails`() {
        assertTrue("can't be read" in failed("""{"template" "music_card_03"}"""))
    }

    @Test
    fun `missing fields are empty and not errors`() {
        assertEquals(RawRecipe(null, null, emptyMap(), emptyMap(), emptyList()), parsed("{}"))
    }
}
