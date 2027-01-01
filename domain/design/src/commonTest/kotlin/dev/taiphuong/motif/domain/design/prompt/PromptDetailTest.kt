package dev.taiphuong.motif.domain.design.prompt

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.prompt.DetailKind.BACKGROUND
import dev.taiphuong.motif.domain.design.prompt.DetailKind.BORDER
import dev.taiphuong.motif.domain.design.prompt.DetailKind.CORNERS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.FONT
import dev.taiphuong.motif.domain.design.prompt.DetailKind.GLASS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.MAIN_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.MOTION
import dev.taiphuong.motif.domain.design.prompt.DetailKind.PANELS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.PART
import dev.taiphuong.motif.domain.design.prompt.DetailKind.SECOND_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.SPACE
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TEXT_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TYPE
import kotlin.test.Test
import kotlin.test.assertEquals

private fun phrase(vararg phrases: TokenPhrase) = TokenWording("px", phrases.toList())

private val color = phrase(TokenPhrase("{name} ({value})"))

private val wording = mapOf(
    "bg" to color,
    "surface" to color,
    "primary" to color,
    "accent" to color,
    "text" to color,
    "surfaceAlpha" to phrase(TokenPhrase("mostly see-through ({value} opacity)", max = 100)),
    "radius" to phrase(
        TokenPhrase("sharp corners", max = 4),
        TokenPhrase("very rounded corners ({value})", max = 40),
    ),
    "blur" to phrase(TokenPhrase("a strong background blur ({value})", max = 32)),
    "space" to phrase(TokenPhrase("comfortable padding ({value})", max = 32)),
    "borderWidth" to phrase(TokenPhrase("a hairline border ({value}) in the text color", max = 4)),
    "font" to phrase(TokenPhrase("an elegant serif font", option = "serif")),
    "pressEase" to phrase(TokenPhrase("a smooth press animation ({pressDuration})", option = "smooth")),
    "pressDuration" to phrase(TokenPhrase("{value}", max = 600)),
)

private val tokens = mapOf(
    "bg" to TokenValue.Color("#FFF4EC"),
    "surface" to TokenValue.Color("#FFFFFF"),
    "primary" to TokenValue.Color("#C8452B"),
    "accent" to TokenValue.Color("#F2A541"),
    "text" to TokenValue.Color("#2B1712"),
    "surfaceAlpha" to TokenValue.Number(20),
    "radius" to TokenValue.Number(28),
    "blur" to TokenValue.Number(24),
    "space" to TokenValue.Number(20),
    "borderWidth" to TokenValue.Number(1),
    "font" to TokenValue.Option("serif"),
    "pressEase" to TokenValue.Option("smooth"),
    "pressDuration" to TokenValue.Number(220),
)

private val colors = listOf(
    PromptDetail(BACKGROUND, "cream background"),
    PromptDetail(PANELS, "white panels"),
    PromptDetail(MAIN_COLOR, "red main color"),
    PromptDetail(SECOND_COLOR, "bright orange second color"),
    PromptDetail(TEXT_COLOR, "dark brown text"),
)

class PromptDetailTest {
    @Test
    fun `a screen with see-through panels lists every detail by kind`() {
        val details = detailsOfBlocks(ComponentType.SCREEN, "title: Soup\n> text: Warm\nbutton: Cook")

        val expected = listOf(PromptDetail(TYPE, "screen")) + colors + listOf(
            PromptDetail(CORNERS, "very rounded corners"),
            PromptDetail(SPACE, "comfortable padding"),
            PromptDetail(BORDER, "hairline border"),
            PromptDetail(GLASS, "mostly see-through panels"),
            PromptDetail(GLASS, "strong background blur"),
            PromptDetail(FONT, "elegant serif font"),
            PromptDetail(MOTION, "smooth press animation"),
            PromptDetail(PART, "heading", BlockKind.HEADING),
            PromptDetail(PART, "text", BlockKind.TEXT),
            PromptDetail(PART, "button", BlockKind.BUTTON),
        )
        assertEquals(expected, details)
    }

    @Test
    fun `a template says surface and its only part is the component`() {
        val recipe = Recipe(musicCard03.id, "Tidal Glass", emptyMap(), tokens, emptyList())

        val details = detailsOf(recipe, musicCard03, wording)

        val expected = listOf(
            PromptDetail(TYPE, "card"),
            PromptDetail(BACKGROUND, "cream background"),
            PromptDetail(PANELS, "white surface"),
            PromptDetail(MAIN_COLOR, "red main color"),
            PromptDetail(SECOND_COLOR, "bright orange second color"),
            PromptDetail(TEXT_COLOR, "dark brown text"),
            PromptDetail(CORNERS, "very rounded corners"),
            PromptDetail(SPACE, "comfortable padding"),
            PromptDetail(GLASS, "mostly see-through surface"),
            PromptDetail(GLASS, "strong background blur"),
            PromptDetail(FONT, "elegant serif font"),
            PromptDetail(MOTION, "smooth press animation"),
            PromptDetail(PART, "music player card"),
        )
        assertEquals(expected, details)
    }

    @Test
    fun `a single button has no panels and does not leave its own type open`() {
        val blocks = checkNotNull(readBlocks("button: Answer", ComponentType.BUTTON))
        val recipe = Recipe(ARRANGED_TEMPLATE, "Ring Ring", emptyMap(), tokens, emptyList(), blocks)
        val manifest = blocks.toManifest(recipe.title)

        val leftOpen = vaguePromptOf(recipe, manifest, wording, emptySet()).leftOpen

        val expected = listOf(
            PromptDetail(BACKGROUND, "cream background"),
            PromptDetail(MAIN_COLOR, "red main color"),
            PromptDetail(TEXT_COLOR, "dark brown text"),
            PromptDetail(CORNERS, "very rounded corners"),
            PromptDetail(SPACE, "comfortable padding"),
            PromptDetail(BORDER, "hairline border"),
            PromptDetail(FONT, "elegant serif font"),
            PromptDetail(MOTION, "smooth press animation"),
        )
        assertEquals(expected, leftOpen)
        assertEquals(
            listOf(PromptDetail(TYPE, "button")) + expected + PromptDetail(PART, "button", BlockKind.BUTTON),
            detailsOf(recipe, manifest, wording),
        )
    }

    private fun detailsOfBlocks(type: ComponentType, lines: String): List<PromptDetail> {
        val blocks = checkNotNull(readBlocks(lines, type))
        val recipe = Recipe(ARRANGED_TEMPLATE, "Soup", emptyMap(), tokens, emptyList(), blocks)
        return detailsOf(recipe, blocks.toManifest(recipe.title), wording)
    }
}
