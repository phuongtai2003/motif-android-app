package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.RawRecipe
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RecipeValidatorTest {
    private val manifest = TemplateManifest(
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
            "surface" to TokenValue.Color("#FFFFFF"),
            "surfaceAlpha" to TokenValue.Number(14),
            "primary" to TokenValue.Color("#6C5CE7"),
            "text" to TokenValue.Color("#FFFFFF"),
            "radius" to TokenValue.Number(28),
            "font" to TokenValue.Option("sans"),
        ),
        prompt = "Design a music player card on a {bg} background.",
        responsivePrompt = "Keep the card at most 320px wide.",
        vaguePrompt = "Design a music player card.",
    )

    private fun raw(
        template: String? = "music_card_03",
        title: String? = "Tidal Glass",
        slots: Map<String, String> = mapOf("title" to "Slow Harbor"),
        tokens: Map<String, String> = mapOf("bg" to "#0E2A33", "radius" to "32"),
        tags: List<String> = listOf("calm", "ocean"),
    ) = RawRecipe(template, title, slots, tokens, tags)

    private fun valid(raw: RawRecipe): ValidationResult.Valid =
        assertIs<ValidationResult.Valid>(validateRecipe(raw, listOf(manifest)))

    @Test
    fun `a clean recipe is valid with no repairs`() {
        val result = valid(raw())

        assertEquals(emptyList(), result.repairs)
        assertEquals(
            Recipe(
                template = "music_card_03",
                title = "Tidal Glass",
                slots = mapOf("title" to "Slow Harbor"),
                tokens = mapOf("bg" to TokenValue.Color("#0E2A33"), "radius" to TokenValue.Number(32)),
                tags = listOf("calm", "ocean"),
            ),
            result.recipe,
        )
    }

    @Test
    fun `an unknown template is invalid and the error names the allowed ids`() {
        val result =
            assertIs<ValidationResult.Invalid>(validateRecipe(raw(template = "music_card_99"), listOf(manifest)))
        assertTrue("music_card_99" in result.error)
        assertTrue("music_card_03" in result.error)
    }

    @Test
    fun `a missing template is invalid`() {
        assertIs<ValidationResult.Invalid>(validateRecipe(raw(template = null), listOf(manifest)))
    }

    @Test
    fun `numbers are rounded and clamped and each change is one repair`() {
        val result = valid(raw(tokens = mapOf("radius" to "55", "surfaceAlpha" to "12.6")))

        assertEquals(TokenValue.Number(40), result.recipe.tokens["radius"])
        assertEquals(TokenValue.Number(13), result.recipe.tokens["surfaceAlpha"])
        assertEquals(2, result.repairs.size)
    }

    @Test
    fun `a bad color or option falls back to the template default`() {
        val result = valid(raw(tokens = mapOf("primary" to "violet", "font" to "comic")))

        assertEquals(TokenValue.Color("#6C5CE7"), result.recipe.tokens["primary"])
        assertEquals(TokenValue.Option("sans"), result.recipe.tokens["font"])
        assertEquals(2, result.repairs.size)
    }

    @Test
    fun `tokens and slots the template does not use are dropped`() {
        val result = valid(
            raw(
                slots = mapOf("title" to "Slow Harbor", "artist" to "Someone"),
                tokens = mapOf("glow" to "10", "blur" to "12"),
            ),
        )

        assertEquals(setOf("title"), result.recipe.slots.keys)
        assertEquals(emptySet(), result.recipe.tokens.keys)
        assertEquals(3, result.repairs.size)
    }

    @Test
    fun `slot text is trimmed and loses its line breaks and is cut to the maximum length`() {
        val result = valid(raw(slots = mapOf("title" to "  Slow\nHarbor  ", "subtitle" to "x".repeat(40))))

        assertEquals("Slow Harbor", result.recipe.slots["title"])
        assertEquals("x".repeat(32), result.recipe.slots["subtitle"])
        assertEquals(2, result.repairs.size)
    }

    @Test
    fun `a missing title uses the component name and tags are lowercased and cut to 4`() {
        val result = valid(raw(title = " ", tags = listOf("Calm", "ocean", "night", "glass", "soft")))

        assertEquals("music player card", result.recipe.title)
        assertEquals(listOf("calm", "ocean", "night", "glass"), result.recipe.tags)
        assertEquals(2, result.repairs.size)
    }

    @Test
    fun `text that is hard to read on its background is switched to near-black or near-white`() {
        val result = valid(raw(tokens = mapOf("bg" to "#F2F2F2", "text" to "#EEEEEE")))

        assertEquals(TokenValue.Color(NEAR_BLACK), result.recipe.tokens["text"])
        assertEquals(1, result.repairs.size)
    }

    @Test
    fun `a light background with the default white text gets dark text`() {
        val result = valid(raw(tokens = mapOf("bg" to "#FFF4EC")))

        assertEquals(TokenValue.Color(NEAR_BLACK), result.recipe.tokens["text"])
    }

    @Test
    fun `text on a see-through surface is easy to read on the blended color`() {
        val seeThrough = mapOf("bg" to "#000000", "surface" to "#FFFFFF", "surfaceAlpha" to "46", "text" to "#777777")

        val tokens = valid(raw(tokens = seeThrough)).recipe.tokens

        val text = assertIs<TokenValue.Color>(tokens["text"])
        assertTrue(contrastRatio(text.hex, "#757575") >= 4.5, text.hex)
    }

    @Test
    fun `readable text is not changed`() {
        val result = valid(raw(tokens = mapOf("bg" to "#14161F", "text" to "#EDEFF7")))

        assertEquals(TokenValue.Color("#EDEFF7"), result.recipe.tokens["text"])
        assertEquals(emptyList(), result.repairs)
    }

    @Test
    fun `a text that is too long is never cut inside an emoji`() {
        val result = valid(raw(slots = mapOf("title" to "Happy birthday, Granny \uD83C\uDF89")))

        assertEquals("Happy birthday, Granny", result.recipe.slots["title"])
    }
}
