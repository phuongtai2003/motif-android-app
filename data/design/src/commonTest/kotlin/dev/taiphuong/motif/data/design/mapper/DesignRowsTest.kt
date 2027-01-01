package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.data.design.repository.sampleRecipes
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DesignRowsTest {
    private val row = sampleRecipes.first().toRow(ComponentType.CARD, DesignSource.SAMPLE, createdAt = 5)

    @Test
    fun `every sample recipe is the same after a way through a row`() {
        sampleRecipes.forEach { recipe ->
            val design = recipe.toRow(ComponentType.CARD, DesignSource.SAMPLE, createdAt = 5).toDesign()

            assertEquals(recipe, design?.recipe)
        }
    }

    @Test
    fun `a row holds its tokens and slots and tags as JSON`() {
        assertEquals(
            """{"bg":"#0E2A33","primary":"#2FA8A0","accent":"#F2C38B","radius":32,"blur":24}""",
            row.tokensJson,
        )
        assertEquals("""{"title":"Slow Harbor","subtitle":"Evening Mix"}""", row.slotsJson)
        assertEquals("""["glassmorphism","calm","ocean"]""", row.tagsJson)
    }

    @Test
    fun `a row holds its blocks as JSON and is empty for a template`() {
        val arrangement = readBlocks("> big: 2.4 m | High tide", ComponentType.SCREEN)
            ?.copy(looks = mapOf(BlockKind.BIG_VALUE to BlockLook.BIG_VALUE_PLAIN))

        val arranged = sampleRecipes.first().copy(blocks = arrangement)
            .toRow(ComponentType.SCREEN, DesignSource.FEED, createdAt = 5)

        assertEquals(
            """{"type":"SCREEN","rows":[{"isOnPanel":true,"blocks":[{"kind":"BIG_VALUE",""" +
                """"lines":[["2.4 m","High tide"]]}]}],"looks":{"BIG_VALUE":"BIG_VALUE_PLAIN"}}""",
            arranged.blocksJson,
        )
        assertNull(row.blocksJson)
    }

    @Test
    fun `a widget is the same after a way through a row`() {
        val quote = readWidget("art: 📖\nlabel: Today's line\ntitle: One\ntitle: Two", WidgetKind.QUOTE)
            ?.copy(looks = mapOf(BlockKind.HEADING to BlockLook.HEADING_MARKER))
        val recipe = sampleRecipes.first().copy(blocks = checkNotNull(quote))

        val widgetRow = recipe.toRow(ComponentType.WIDGET, DesignSource.FEED, createdAt = 5)

        assertEquals(recipe, widgetRow.toDesign()?.recipe)
        assertNull(widgetRow.copy(blocksJson = widgetRow.blocksJson?.replace("QUOTE", "POEM")).toDesign())
    }

    @Test
    fun `a design that was stored before widgets reads as it was`() {
        val stored = """{"type":"SCREEN","rows":[{"isOnPanel":true,"blocks":[{"kind":"BIG_VALUE",""" +
            """"lines":[["2.4 m","High tide"]]}]}],"looks":{"BIG_VALUE":"BIG_VALUE_PLAIN"}}"""

        val expected = readBlocks("> big: 2.4 m | High tide", ComponentType.SCREEN)
            ?.copy(looks = mapOf(BlockKind.BIG_VALUE to BlockLook.BIG_VALUE_PLAIN), widget = null)
        assertEquals(expected, row.copy(blocksJson = stored).toDesign()?.recipe?.blocks)
    }

    @Test
    fun `blocks that can't be read give no design`() {
        val blocks = """{"type":"CARD","rows":[{"isOnPanel":true,"blocks":[{"kind":"TEXT","lines":[["Hi"]]}]}],""" +
            """"looks":{"TEXT":"TEXT_QUOTE"}}"""
        val changes = listOf(
            "CARD" to "HOLOGRAM",
            "true" to "\"true\"",
            "\"kind\":\"TEXT\"" to "\"kind\":\"VIDEO\"",
            "[[\"Hi\"]]" to "[]",
            "[[\"Hi\"]]" to "[[]]",
            "[[\"Hi\"]]" to "[[7]]",
            "TEXT_QUOTE" to "BUTTON_FILLED",
            "TEXT_QUOTE" to "TEXT_GOLDEN",
            "looks" to "faces",
        )

        assertEquals(true, row.copy(blocksJson = blocks).toDesign() != null)
        changes.forEach { (old, new) ->
            assertNull(row.copy(blocksJson = blocks.replace(old, new)).toDesign(), "$old became $new")
        }
    }

    @Test
    fun `a design has the id of its row`() {
        assertEquals(DesignId(7), row.copy(id = 7).toDesign()?.id)
    }

    @Test
    fun `a design is saved when its row has the time of a save`() {
        assertEquals(true, row.copy(bookmarkedAt = 9).toDesign()?.isSaved)
        assertEquals(false, row.copy(bookmarkedAt = null).toDesign()?.isSaved)
    }

    @Test
    fun `a row with JSON that does not parse gives no design`() {
        val unreadableRows = listOf(
            row.copy(tokensJson = "{"),
            row.copy(tokensJson = "[]"),
            row.copy(slotsJson = "not JSON"),
            row.copy(tagsJson = "{}"),
        )

        unreadableRows.forEach { assertNull(it.toDesign(), "$it") }
    }

    @Test
    fun `a token with a value of the wrong type gives no design`() {
        assertNull(row.copy(tokensJson = """{"radius":"wide"}""").toDesign())
    }

    @Test
    fun `an unknown token is dropped`() {
        val design = row.copy(tokensJson = """{"radius":32,"glow":{"size":4}}""").toDesign()

        assertEquals(mapOf<String, TokenValue>("radius" to TokenValue.Number(32)), design?.recipe?.tokens)
    }
}
