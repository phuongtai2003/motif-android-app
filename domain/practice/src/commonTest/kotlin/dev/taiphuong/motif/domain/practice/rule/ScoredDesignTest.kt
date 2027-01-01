package dev.taiphuong.motif.domain.practice.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind.BACKGROUND
import dev.taiphuong.motif.domain.design.prompt.DetailKind.BORDER
import dev.taiphuong.motif.domain.design.prompt.DetailKind.CORNERS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.FONT
import dev.taiphuong.motif.domain.design.prompt.DetailKind.GLASS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.MAIN_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.PANELS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.PART
import dev.taiphuong.motif.domain.design.prompt.DetailKind.SECOND_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.SPACE
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TEXT_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TYPE
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.practice.words.readPhrases
import kotlin.test.Test
import kotlin.test.assertEquals

private const val SCREEN_LINES = "title: Soup\n> text: Warm\n> text: With bread\nbutton: Cook"
private val colors = listOf(BACKGROUND, PANELS, MAIN_COLOR, SECOND_COLOR, TEXT_COLOR)

class ScoredDesignTest {
    @Test
    fun `a screen with solid panels and no border counts neither and each kind of block once`() {
        val design = screenWith("surfaceAlpha" to 100, "blur" to 20, "borderWidth" to 0)

        assertEquals(
            listOf(TYPE) + colors + listOf(CORNERS, SPACE, FONT, PART, PART, PART),
            design.details.map { it.kind },
        )
        assertEquals(
            listOf(BlockKind.HEADING, BlockKind.TEXT, BlockKind.BUTTON),
            design.details.mapNotNull { it.block },
        )
    }

    @Test
    fun `see-through panels and a border count and the blur does not`() {
        val design = screenWith("surfaceAlpha" to 99, "blur" to 20, "borderWidth" to 1)

        assertEquals(
            listOf(TYPE) + colors + listOf(CORNERS, SPACE, BORDER, GLASS, FONT, PART, PART, PART),
            design.details.map { it.kind },
        )
        assertEquals("mostly see-through panels", design.details.single { it.kind == GLASS }.text)
    }

    @Test
    fun `a template counts without its component`() {
        val recipe = Recipe(musicCard03.id, "Tidal Glass", emptyMap(), emptyMap(), emptyList())

        val design = scoredDesignOf(recipe, musicCard03, sampleTokenWording)

        assertEquals(listOf(TYPE) + colors + listOf(CORNERS, SPACE, GLASS, FONT), design.details.map { it.kind })
    }

    @Test
    fun `the part of a single button is its type and does not count`() {
        val design = designOf(ComponentType.BUTTON, "button: Answer", "borderWidth" to 0)

        assertEquals(
            listOf(TYPE, BACKGROUND, MAIN_COLOR, TEXT_COLOR, CORNERS, SPACE, FONT),
            design.details.map { it.kind },
        )
    }

    @Test
    fun `corners and space and border count by the group of their value`() {
        assertEquals(setOf(CORNERS), screenWith("radius" to 4).kindsNamedIn("sharp"))
        assertEquals(setOf(CORNERS), screenWith("radius" to 5).kindsNamedIn("rounded"))
        assertEquals(setOf(SPACE), screenWith("space" to 12).kindsNamedIn("tight"))
        assertEquals(setOf(SPACE), screenWith("space" to 22).kindsNamedIn("comfortable"))
        assertEquals(setOf(SPACE), screenWith("space" to 23).kindsNamedIn("airy"))
        listOf("border", "thin border").forEach { guess ->
            assertEquals(setOf(BORDER), screenWith("borderWidth" to 2).kindsNamedIn(guess))
            assertEquals(emptySet(), screenWith("borderWidth" to 3).kindsNamedIn(guess))
        }
        assertEquals(setOf(BORDER), screenWith("borderWidth" to 3).kindsNamedIn("thick border"))
        assertEquals(emptySet(), screenWith("borderWidth" to 2).kindsNamedIn("no border"))
    }

    @Test
    fun `dark counts for a dark background and a light background for a light one`() {
        val light = screenWith()
        val dark = designOf(ComponentType.SCREEN, SCREEN_LINES, background = "#14061F")

        assertEquals(setOf(BACKGROUND), dark.kindsNamedIn("dark"))
        assertEquals(emptySet(), light.kindsNamedIn("dark"))
        assertEquals(setOf(BACKGROUND), light.kindsNamedIn("light background"))
        assertEquals(emptySet(), dark.kindsNamedIn("light background"))
    }

    @Test
    fun `a quote names the heading of a quote widget and only the text of other designs`() {
        val lines = "art: 💪\nlabel: Fuel\ntitle: Push past limits."
        val quote = scoredDesignOf(checkNotNull(readWidget(lines, WidgetKind.QUOTE)))

        assertEquals(listOf(BlockKind.HEADING), quote.blocksNamedIn("quote"))
        assertEquals(listOf(BlockKind.TEXT), screenWith().blocksNamedIn("quote"))
    }

    private fun ScoredDesign.blocksNamedIn(guess: String): List<BlockKind?> =
        detailsNamedIn(readPhrases(guess)).map { it.block }

    private fun ScoredDesign.kindsNamedIn(guess: String): Set<DetailKind> =
        detailsNamedIn(readPhrases(guess)).map { it.kind }.toSet()

    private fun screenWith(vararg numbers: Pair<String, Int>): ScoredDesign =
        designOf(ComponentType.SCREEN, SCREEN_LINES, *numbers)

    private fun designOf(
        type: ComponentType,
        lines: String,
        vararg numbers: Pair<String, Int>,
        background: String = "#FFF4EC",
    ): ScoredDesign {
        val tokens = numbers.associate { (name, value) -> name to TokenValue.Number(value) } +
            ("bg" to TokenValue.Color(background))
        return scoredDesignOf(checkNotNull(readBlocks(lines, type)), tokens)
    }

    private fun scoredDesignOf(blocks: BlockArrangement, tokens: Map<String, TokenValue> = emptyMap()): ScoredDesign {
        val recipe = Recipe(ARRANGED_TEMPLATE, "Soup", emptyMap(), tokens, emptyList(), blocks)
        return scoredDesignOf(recipe, blocks.toManifest(recipe.title), sampleTokenWording)
    }
}
