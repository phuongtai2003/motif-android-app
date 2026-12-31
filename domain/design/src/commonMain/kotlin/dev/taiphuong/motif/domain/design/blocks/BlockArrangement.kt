package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType

internal const val MOST_BLOCKS_IN_ROW = 2

data class BlockArrangement(
    val type: ComponentType,
    val rows: List<BlockRow>,
    val looks: Map<BlockKind, BlockLook> = emptyMap(),
) {
    init {
        require(rows.isNotEmpty()) { "An arrangement needs a block." }
        require(looks.all { (kind, look) -> look.kind == kind }) { "A look belongs to another kind: $looks" }
        require(looks.keys.all { it in kinds }) { "A look belongs to no block: $looks" }
    }

    val kinds: Set<BlockKind> get() = rows.flatMap { row -> row.blocks.map { it.kind } }.toSet()

    fun lookOf(kind: BlockKind): BlockLook = looks[kind] ?: kind.defaultLook

    fun withFirstRows(count: Int): BlockArrangement {
        val firstRows = copy(rows = rows.take(count), looks = emptyMap())
        return firstRows.copy(looks = looks.filterKeys { it in firstRows.kinds })
    }
}

data class BlockRow(val blocks: List<Block>, val isOnPanel: Boolean) {
    init {
        require(blocks.size in 1..MOST_BLOCKS_IN_ROW) { "A row has one or two blocks, not ${blocks.size}." }
    }
}

data class Block(val kind: BlockKind, val lines: List<List<String>>) {
    init {
        require(lines.isNotEmpty()) { "A block needs a line." }
        require(lines.all { it.size >= kind.fewestValues }) { "A line of $kind has too few values: $lines" }
    }

    val hasHeaderRow: Boolean
        get() = kind == BlockKind.TABLE && lines.first().none { cell -> cell.any(Char::isDigit) }

    fun value(index: Int): String = lines.first().getOrElse(index) { "" }
}

internal fun List<BlockRow>.groupedByPanel(): List<List<BlockRow>> =
    fold(emptyList()) { groups, row ->
        val lastGroup = groups.lastOrNull()
        if (row.isOnPanel && lastGroup?.last()?.isOnPanel == true) {
            groups.dropLast(1).plusElement(lastGroup + row)
        } else {
            groups.plusElement(listOf(row))
        }
    }
