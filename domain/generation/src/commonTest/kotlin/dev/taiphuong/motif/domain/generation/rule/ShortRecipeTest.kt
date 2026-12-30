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

        assertTrue(
            "Goal: a music player card about ocean at dusk, style glassmorphism, colors cool (blue, ice)." in prompt,
        )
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
    fun `a typed text is one line in quotes with its goal and its topic`() {
        val typed = request.copy(
            component = "card",
            styles = listOf("playful"),
            theme = "travel",
            tone = "mono",
            userPrompt = " a card about\nmy \"cat\" ",
        )

        val lines = buildShortPrompt(typed, musicCard03).lines()

        assertEquals(
            listOf(
                "Choose names and colors for a UI design.",
                "User request: \"a card about my 'cat'\"",
                "Goal: a card for this request, style playful, colors mono (black and white).",
                "The name and the texts are about the topic of the request. If it names none, they are about travel.",
                "The name and the texts never describe the style, the colors or the design itself.",
            ),
            lines.take(5),
        )
        assertEquals(buildShortPrompt(request, musicCard03).lines().drop(5), lines.drop(5))
    }

    @Test
    fun `a changed theme is named in the goal and wins over the topic of the text`() {
        val typed = request.copy(
            component = "card",
            styles = listOf("playful"),
            theme = "travel",
            tone = "mono",
            userPrompt = "a card about my cat",
        )

        val lines = buildShortPrompt(typed.copy(isThemeChanged = true), musicCard03).lines()

        val promptOfToday = buildShortPrompt(typed, musicCard03).lines()
        assertEquals(
            listOf(
                "Goal: a card about travel, for this request, style playful, colors mono (black and white).",
                "The name and the texts are about travel, also when the request is about something else.",
            ),
            lines.subList(2, 4),
        )
        assertEquals(promptOfToday.take(2) + promptOfToday.drop(4), lines.take(2) + lines.drop(4))
    }

    @Test
    fun `without a typed text the prompt is the one of the benchmark`() {
        val prompt = """
            Choose names and colors for a UI design.
            Goal: a music player card about ocean at dusk, style glassmorphism, colors cool (blue, ice).
            The name and the texts are about one concrete thing from ocean at dusk.
            The name and the texts never describe the style, the colors or the design itself.
            Choose other colors and other texts than the example.
            Reply with one line of minified JSON. No code block, no line breaks, no extra spaces.
            "name" is the name of the design. "title" at most 24 characters, "subtitle" at most 32 characters.
            Colors are #RRGGBB. Text must be easy to read on its background.
            Every design has all of these keys: name, title, subtitle, bg, surface, primary, accent, text, tags.
            Example:
        """.trimIndent()

        listOf(null, " ").forEach { text ->
            val built = buildShortPrompt(request.copy(userPrompt = text), musicCard03)

            assertEquals(prompt, built.substringBeforeLast("\n"))
        }
    }

    @Test
    fun `a name or a text that is blank or null counts as missing`() {
        val replies = mapOf(
            recipe(" ") to "name",
            SHORT_RECIPE_JSON.replace("Slow Harbor", "") to "title",
            SHORT_RECIPE_JSON.replace("\"Evening Mix\"", "null") to "subtitle",
        )

        replies.forEach { (reply, key) ->
            val result = assertIs<ParseResult.Failed>(parseShortRecipe(reply, musicCard03))
            assertEquals("These keys are missing: $key.", result.error)
        }
    }

    @Test
    fun `a size in the reply is dropped`() {
        val reply = SHORT_RECIPE_JSON.replace("\"tags\"", "\"radius\":40,\"tags\"")

        val raw = assertIs<ParseResult.Parsed>(parseShortRecipe(reply, musicCard03)).raw

        assertEquals(setOf("bg", "surface", "primary", "accent", "text"), raw.tokens.keys)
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
