package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.model.ComponentType
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TemplateManifestTest {
    private fun manifest(
        tokens: Map<String, TokenValue> = mapOf(
            "bg" to TokenValue.Color("#1B1740"),
            "radius" to TokenValue.Number(28),
            "font" to TokenValue.Option("sans"),
        ),
        prompt: String = "Design a card on a {bg} background with {radius} and {font}.",
    ) = TemplateManifest(
        id = "test_card_01",
        type = ComponentType.CARD,
        component = "test card",
        styles = listOf("minimal"),
        slots = mapOf("title" to SlotSpec(maxLength = 24, default = "Slow Harbor")),
        tokens = tokens,
        prompt = prompt,
        responsivePrompt = "Keep the card at most 320px wide.",
        vaguePrompt = "Design a nice card.",
    )

    private fun assertRejected(vararg expected: String, create: () -> TemplateManifest) {
        val message = assertFailsWith<IllegalArgumentException> { create() }.message.orEmpty()
        (expected.toList() + "test_card_01").forEach { assertContains(message, it) }
    }

    @Test
    fun `a manifest whose prompt and values follow the rules is created`() {
        assertEquals("test_card_01", manifest().id)
    }

    @Test
    fun `values at the ends of a range are allowed`() {
        assertEquals(
            TokenValue.Number(0),
            manifest(mapOf("radius" to TokenValue.Number(0)), "{radius}").tokens["radius"],
        )
        assertEquals(
            TokenValue.Number(40),
            manifest(mapOf("radius" to TokenValue.Number(40)), "{radius}").tokens["radius"],
        )
    }

    @Test
    fun `a placeholder that is not a token of the template is rejected`() {
        assertRejected("blur") { manifest(prompt = "Design a card with {blur} and {radius}.") }
    }

    @Test
    fun `a token that is not a shared token is rejected`() {
        assertRejected("glow") { manifest(tokens = mapOf("glow" to TokenValue.Number(4)), prompt = "") }
    }

    @Test
    fun `a number outside its range is rejected`() {
        assertRejected("radius") { manifest(tokens = mapOf("radius" to TokenValue.Number(41)), prompt = "") }
        assertRejected("space") { manifest(tokens = mapOf("space" to TokenValue.Number(7)), prompt = "") }
    }

    @Test
    fun `an unknown option is rejected`() {
        assertRejected("font") { manifest(tokens = mapOf("font" to TokenValue.Option("comic")), prompt = "") }
    }

    @Test
    fun `a value of the wrong kind is rejected`() {
        assertRejected("bg") { manifest(tokens = mapOf("bg" to TokenValue.Number(1)), prompt = "") }
        assertRejected("radius") { manifest(tokens = mapOf("radius" to TokenValue.Option("sans")), prompt = "") }
    }
}
