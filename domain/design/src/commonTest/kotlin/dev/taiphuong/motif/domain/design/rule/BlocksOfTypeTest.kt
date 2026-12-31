package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BlocksOfTypeTest {
    @Test
    fun `a list with rows and a table keeps the rows as one block`() {
        val lines = "title: Beach bag\nitem: 🎒 | Towel\ncells: Item | Count\nitem: ☀️ | Sunscreen\ncheck: Map | open"

        val list = arrangement(ComponentType.LIST, lines).onlyBlocksOfType()

        assertEquals(readBlocks("title: Beach bag\nitem: 🎒 | Towel\nitem: ☀️ | Sunscreen", ComponentType.LIST), list)
    }

    @Test
    fun `a block that the type may not have leaves its row and takes its look with it`() {
        val button = arrangement(ComponentType.BUTTON, "button: Order || stars: 4\nlink: Menu\ntext: Hot")

        val cleaned = button.copy(looks = button.kinds.associateWith { it.defaultLook }).onlyBlocksOfType()

        assertEquals(setOf(BlockKind.BUTTON, BlockKind.SECOND_BUTTON), cleaned?.kinds)
        assertEquals(cleaned?.kinds, cleaned?.looks?.keys)
    }

    @Test
    fun `a component without its main block is nothing and a screen keeps everything`() {
        val lines = "title: Runs\nbig: 12 km"

        assertNull(arrangement(ComponentType.CHART, lines).onlyBlocksOfType())
        assertEquals(
            arrangement(ComponentType.SCREEN, lines),
            arrangement(ComponentType.SCREEN, lines).onlyBlocksOfType(),
        )
    }

    private fun arrangement(type: ComponentType, lines: String): BlockArrangement = checkNotNull(
        readBlocks(lines, type),
    )
}
