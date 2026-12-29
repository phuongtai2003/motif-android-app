package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.data.design.repository.sampleRecipes
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.TokenValue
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
