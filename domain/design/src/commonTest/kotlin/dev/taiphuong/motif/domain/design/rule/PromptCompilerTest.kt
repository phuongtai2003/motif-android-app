package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.PromptSegment.Phrase
import dev.taiphuong.motif.domain.design.model.PromptSegment.Plain
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class PromptCompilerTest {
    private val wording = mapOf(
        "bg" to TokenWording("", listOf(TokenPhrase("{name} ({value})"))),
        "primary" to TokenWording("", listOf(TokenPhrase("{name} ({value})"))),
        "surfaceAlpha" to TokenWording("%", listOf(TokenPhrase("see-through ({value})", max = 100))),
        "radius" to TokenWording(
            "px",
            listOf(
                TokenPhrase("sharp corners", max = 4),
                TokenPhrase("slightly rounded corners ({value})", max = 16),
                TokenPhrase("very rounded corners ({value})", max = 40),
            ),
        ),
        "font" to TokenWording(
            "",
            listOf(TokenPhrase("a clean font", option = "sans"), TokenPhrase("an elegant font", option = "serif")),
        ),
        "pressEase" to TokenWording(
            "",
            listOf(
                TokenPhrase("a springy press animation", option = "spring"),
                TokenPhrase("a smooth press animation ({pressDuration})", option = "smooth"),
            ),
        ),
        "pressDuration" to TokenWording("ms", listOf(TokenPhrase("{value}", max = 600))),
    )

    private fun manifest(prompt: String) = TemplateManifest(
        id = "test_card_01",
        type = ComponentType.CARD,
        component = "test card",
        styles = emptyList(),
        slots = emptyMap(),
        tokens = mapOf(
            "bg" to TokenValue.Color("#1B1740"),
            "primary" to TokenValue.Color("#6C5CE7"),
            "surfaceAlpha" to TokenValue.Number(14),
            "radius" to TokenValue.Number(28),
            "font" to TokenValue.Option("sans"),
            "pressEase" to TokenValue.Option("spring"),
            "pressDuration" to TokenValue.Number(220),
        ),
        prompt = prompt,
        responsivePrompt = "Keep it at most 320px wide.",
    )

    private fun compile(
        prompt: String,
        vararg tokens: Pair<String, TokenValue>,
        wording: Map<String, TokenWording> = this.wording,
        includeScreenSizes: Boolean = false,
    ): CompiledPrompt {
        val recipe = Recipe("test_card_01", "Slow Harbor", emptyMap(), mapOf(*tokens), emptyList())
        return compilePrompt(recipe, manifest(prompt), wording, includeScreenSizes)
    }

    @Test
    fun `a number gets the first phrase whose max is at or above it`() {
        val phrases = listOf(4, 5, 16, 17).map { compile("{radius}", "radius" to TokenValue.Number(it)).text }

        assertEquals(
            listOf(
                "sharp corners",
                "slightly rounded corners (5px)",
                "slightly rounded corners (16px)",
                "very rounded corners (17px)",
            ),
            phrases,
        )
    }

    @Test
    fun `a color gives its name and its hex in capitals`() {
        assertEquals("soft pink (#FF8FB1)", compile("{primary}", "primary" to TokenValue.Color("#ff8fb1")).text)
    }

    @Test
    fun `a soft color name does not double a word in the prompt of blocks`() {
        val accent = mapOf("accent" to TokenValue.Color("#FF8FB1"))

        listOf(
            checkNotNull(readBlocks("title: Tide\n> big: 2.4 m", ComponentType.CARD)),
            checkNotNull(readWidget("art: 🍓\nlabel: Tide", WidgetKind.CLOCK)),
        ).forEach { arrangement ->
            val recipe = Recipe(ARRANGED_TEMPLATE, "Tide", emptyMap(), accent, emptyList(), arrangement)
            val text = compilePrompt(recipe, arrangement.toManifest(recipe.title), sampleTokenWording, false).text

            assertContains(text, "soft pink")
            assertFalse(Regex("\\b(\\w+) \\1\\b").containsMatchIn(text), text)
        }
    }

    @Test
    fun `an option gives its own phrase`() {
        assertEquals("an elegant font", compile("{font}", "font" to TokenValue.Option("serif")).text)
    }

    @Test
    fun `an opacity is written in percent`() {
        assertEquals("see-through (14%)", compile("{surfaceAlpha}").text)
    }

    @Test
    fun `a smooth press names its duration and a springy press does not`() {
        val prompt = "Add a button with {pressEase}."
        val smooth = compile(prompt, "pressEase" to TokenValue.Option("smooth"))
        val spring = compile(prompt, "pressEase" to TokenValue.Option("spring"))

        assertEquals("Add a button with a smooth press animation (220ms).", smooth.text)
        assertFalse("ms" in spring.text, spring.text)
    }

    @Test
    fun `a token missing from the recipe uses the default of the manifest`() {
        assertEquals("very rounded corners (28px)", compile("{radius}").text)
    }

    @Test
    fun `the segments join to the prompt and each phrase knows its token`() {
        val compiled = compile("Use {bg} behind {primary} with {radius}. Repeat {primary}.")

        assertEquals(
            listOf(
                Plain("Use "),
                Phrase("dark violet (#1B1740)", "bg"),
                Plain(" behind "),
                Phrase("soft violet (#6C5CE7)", "primary"),
                Plain(" with "),
                Phrase("very rounded corners (28px)", "radius"),
                Plain(". Repeat "),
                Phrase("soft violet (#6C5CE7)", "primary"),
                Plain("."),
            ),
            compiled.segments,
        )
        assertEquals(
            "Use dark violet (#1B1740) behind soft violet (#6C5CE7) with very rounded corners (28px). " +
                "Repeat soft violet (#6C5CE7).",
            compiled.text,
        )
    }

    @Test
    fun `the screen sizes sentence is added only when asked for`() {
        assertEquals("A card. Keep it at most 320px wide.", compile("A card.", includeScreenSizes = true).text)
        assertEquals("A card.", compile("A card.", includeScreenSizes = false).text)
    }

    @Test
    fun `a becomes an before a phrase that starts with a vowel`() {
        val prompt = "Put it on a {bg} background."

        assertEquals(
            "Put it on an off-white (#F4F4F4) background.",
            compile(prompt, "bg" to TokenValue.Color("#F4F4F4")).text,
        )
        assertEquals("Put it on a dark violet (#1B1740) background.", compile(prompt).text)
    }

    @Test
    fun `wording without a phrase fails and names the token`() {
        fun failure(prompt: String, wording: Map<String, TokenWording>) =
            assertFailsWith<IllegalStateException> { compile(prompt, wording = wording) }.message.orEmpty()

        assertContains(failure("{radius}", wording - "radius"), "radius")
        assertContains(failure("{radius}", wording + ("radius" to TokenWording("px", emptyList()))), "radius")
        assertContains(failure("{font}", wording + ("font" to TokenWording("", emptyList()))), "font")
    }
}
