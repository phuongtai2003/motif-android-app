package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.blocks.addRow
import dev.taiphuong.motif.domain.design.widget.WidgetKind

data class BlocksOfType(val main: List<BlockKind>, val others: List<BlockKind>)

val ComponentType.blocks: BlocksOfType
    get() = when (this) {
        ComponentType.SCREEN -> BlocksOfType(main = emptyList(), others = BlockKind.entries)

        ComponentType.WIDGET -> BlocksOfType(
            main = emptyList(),
            others = WidgetKind.entries.flatMap { it.own }.distinct(),
        )

        ComponentType.CARD -> BlocksOfType(
            main = listOf(BlockKind.HEADING),
            others = listOf(
                BlockKind.PICTURE,
                BlockKind.CAPTION,
                BlockKind.TEXT,
                BlockKind.STARS,
                BlockKind.PLAYER,
                BlockKind.TAGS,
                BlockKind.SWITCH,
                BlockKind.BUTTON,
            ),
        )

        ComponentType.BUTTON -> BlocksOfType(
            main = listOf(BlockKind.BUTTON),
            others = listOf(BlockKind.SECOND_BUTTON, BlockKind.CAPTION),
        )

        ComponentType.INPUT -> BlocksOfType(
            main = listOf(BlockKind.FIELD),
            others = listOf(BlockKind.CAPTION, BlockKind.TAGS, BlockKind.BUTTON),
        )

        ComponentType.TOGGLE -> BlocksOfType(
            main = listOf(BlockKind.SWITCH, BlockKind.CHOICE),
            others = listOf(BlockKind.CAPTION),
        )

        ComponentType.NAVIGATION -> BlocksOfType(main = listOf(BlockKind.NAVIGATION), others = emptyList())

        ComponentType.LIST -> BlocksOfType(
            main = listOf(BlockKind.LIST, BlockKind.CHECKLIST, BlockKind.TABLE),
            others = listOf(BlockKind.HEADING, BlockKind.CAPTION),
        )

        ComponentType.CHART -> BlocksOfType(
            main = listOf(BlockKind.BARS, BlockKind.CURVE, BlockKind.RING),
            others = listOf(BlockKind.HEADING, BlockKind.CAPTION, BlockKind.BIG_VALUE),
        )

        ComponentType.LOADER -> BlocksOfType(
            main = listOf(BlockKind.LOADER),
            others = listOf(BlockKind.CAPTION),
        )

        ComponentType.DATE_PICKER -> BlocksOfType(
            main = listOf(BlockKind.CALENDAR),
            others = listOf(BlockKind.CAPTION, BlockKind.BUTTON),
        )

        ComponentType.EMPTY_STATE -> BlocksOfType(
            main = listOf(BlockKind.PICTURE),
            others = listOf(BlockKind.HEADING, BlockKind.TEXT, BlockKind.BUTTON),
        )
    }

fun BlockArrangement.onlyBlocksOfType(): BlockArrangement? {
    if (type == ComponentType.SCREEN) return this
    val mainKind = kinds.firstOrNull { it in type.blocks.main } ?: return null
    val allowedKinds = type.blocks.others + mainKind
    val allowedRows = rows.mapNotNull { it.only(allowedKinds) }.fold(emptyList(), ::addRow)
    return copy(rows = allowedRows, looks = looks.filterKeys { it in allowedKinds })
}

private fun BlockRow.only(allowedKinds: List<BlockKind>): BlockRow? {
    val allowedBlocks = blocks.filter { it.kind in allowedKinds }
    return if (allowedBlocks.isEmpty()) null else copy(blocks = allowedBlocks)
}
