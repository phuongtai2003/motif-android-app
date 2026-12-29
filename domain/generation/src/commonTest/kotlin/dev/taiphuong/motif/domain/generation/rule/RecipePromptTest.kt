package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class RecipePromptTest {
    private val template = TemplateManifest(
        id = "music_card_03",
        type = ComponentType.CARD,
        component = "music player card",
        styles = listOf("glassmorphism", "calm"),
        slots = mapOf(
            "title" to SlotSpec(maxLength = 24, default = "Midnight Player"),
            "subtitle" to SlotSpec(maxLength = 32, default = "Low Tide Radio"),
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#1B1740"),
            "surfaceAlpha" to TokenValue.Number(14),
            "font" to TokenValue.Option("sans"),
        ),
        prompt = "Design a music player card on a {bg} background.",
        responsivePrompt = "Keep the card at most 320px wide.",
        vaguePrompt = "Design a music player card.",
    )

    private val request = GenerationRequest(
        component = "music player card",
        styles = listOf("glassmorphism"),
        theme = "ocean at dusk",
        tone = "cool",
        recentTitles = listOf("Tidal Glass", "Slow Harbor"),
    )

    @Test
    fun `the prompt names the goal and the template and its slots and its token ranges`() {
        val prompt = buildRecipePrompt(request, listOf(template))

        assertTrue(
            "Goal: music player card for the theme \"ocean at dusk\", style: glassmorphism, colors: cool." in prompt,
        )
        assertTrue("User request: none" in prompt)
        assertTrue("id: music_card_03" in prompt)
        assertTrue("title (at most 24 characters)" in prompt)
        assertTrue("subtitle (at most 32 characters)" in prompt)
        assertTrue("bg (#RRGGBB)" in prompt)
        assertTrue("surfaceAlpha (whole number from 5 to 100)" in prompt)
        assertTrue("font (one of sans, serif, mono)" in prompt)
    }

    @Test
    fun `the prompt lists the titles to avoid`() {
        assertTrue(
            "Do not reuse these titles: \"Tidal Glass\", \"Slow Harbor\"" in
                buildRecipePrompt(request, listOf(template)),
        )
        assertTrue(
            "Do not reuse these titles: none" in
                buildRecipePrompt(request.copy(recentTitles = emptyList()), listOf(template)),
        )
    }

    @Test
    fun `the example in the prompt is a valid recipe with no repairs`() {
        val example = buildRecipePrompt(request, listOf(template)).substringAfter("Example:\n")
        val raw = assertIs<ParseResult.Parsed>(parseRecipe(example)).raw

        val result = assertIs<ValidationResult.Valid>(validateRecipe(raw, listOf(template)))
        assertEquals(emptyList(), result.repairs)
    }

    @Test
    fun `the example title is a design name and not the text of any slot`() {
        val example = buildRecipePrompt(request, listOf(template)).substringAfter("Example:\n")
        val raw = assertIs<ParseResult.Parsed>(parseRecipe(example)).raw

        val title = assertNotNull(raw.title)
        assertTrue(raw.slots.values.none { it == title }, "title \"$title\" equals a slot value in ${raw.slots}")
    }

    @Test
    fun `the retry prompt repeats the first prompt and adds the error`() {
        val retry = buildRetryPrompt("first prompt", "Unknown template \"x\".")

        assertTrue(retry.startsWith("first prompt"))
        assertTrue("Unknown template \"x\"." in retry)
        assertTrue("one JSON object" in retry)
    }

    @Test
    fun `the schema names the template id and every slot and every token`() {
        val schema = Json.parseToJsonElement(buildRecipeSchema(listOf(template))).jsonObject
        val properties = schema.getValue("properties").jsonObject

        assertEquals(
            listOf("music_card_03"),
            properties.getValue("template").jsonObject.getValue("enum").jsonArray.map { it.jsonPrimitive.content },
        )
        assertEquals(setOf("title", "subtitle"), properties.objectAt("slots").getValue("properties").jsonObject.keys)
        val tokens = properties.objectAt("tokens").getValue("properties").jsonObject
        assertEquals(setOf("bg", "surfaceAlpha", "font"), tokens.keys)
        assertEquals("100", tokens.objectAt("surfaceAlpha").getValue("maximum").jsonPrimitive.content)
        assertEquals(
            listOf("sans", "serif", "mono"),
            tokens.objectAt("font").getValue("enum").jsonArray.map { it.jsonPrimitive.content },
        )
    }

    private fun JsonObject.objectAt(name: String): JsonObject = getValue(name).jsonObject
}
