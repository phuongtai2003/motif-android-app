package dev.taiphuong.motif.core.ui

import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.resolved
import kotlin.test.assertEquals
import org.junit.Test

class DesignCellTest {
    private val buttonTemplate = musicCard03.copy(id = "cta_button_01", type = ComponentType.BUTTON)
    private val templates = listOf(musicCard03, buttonTemplate).associateBy { it.id }

    private val card = sampleDesign(1, "Tidal Glass").copy(isSaved = true, collectionCount = 2)
    private val button = sampleDesign(2, "Lemon Press").let { design ->
        design.copy(recipe = design.recipe.copy(template = buttonTemplate.id))
    }

    @Test
    fun `a design becomes a cell with its type, resolved recipe, save mark and number of collections`() {
        val cells = listOf(button, card).toCells(templates)

        val expected = listOf(
            DesignCell(
                button.id,
                "Lemon Press",
                ComponentType.BUTTON,
                button.recipe.resolved(buttonTemplate),
                false,
                0,
            ),
            DesignCell(card.id, "Tidal Glass", ComponentType.CARD, card.recipe.resolved(musicCard03), true, 2),
        )
        assertEquals(expected, cells)
    }

    @Test
    fun `a design with an unknown template is left out`() {
        val unknown = card.copy(recipe = card.recipe.copy(template = "unknown_01"))

        val cells = listOf(unknown, button).toCells(templates)

        assertEquals(listOf(button.id), cells.map { it.id })
    }
}
