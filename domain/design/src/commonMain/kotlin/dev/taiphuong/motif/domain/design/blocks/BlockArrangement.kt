package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.widget.WidgetKind

internal const val MOST_BLOCKS_IN_ROW = 2
private const val MOST_ROWS_IN_ONE_COLUMN = 2
private val widgetsWithoutScene = setOf(WidgetKind.MONTH, WidgetKind.WEATHER, WidgetKind.PROGRESS)

data class BlockArrangement(
    val type: ComponentType,
    val rows: List<BlockRow>,
    val looks: Map<BlockKind, BlockLook> = emptyMap(),
    val widget: WidgetKind? = null,
) {
    init {
        require((type == ComponentType.WIDGET) == (widget != null)) {
            "Only a widget has a kind, not $type with $widget."
        }
        require(rows.isNotEmpty()) { "An arrangement needs a block." }
        require(looks.all { (kind, look) -> look.kind == kind }) { "A look belongs to another kind: $looks" }
        require(looks.keys.all { it in kinds }) { "A look belongs to no block: $looks" }
    }

    val kinds: Set<BlockKind>
        get() = (rows.flatMap { row -> row.blocks.map { it.kind } } + widget?.filled.orEmpty()).toSet()

    internal val hasTwoColumnsWhenWide: Boolean
        get() = type == ComponentType.SCREEN && rows.size > MOST_ROWS_IN_ONE_COLUMN

    fun lookOf(kind: BlockKind): BlockLook = looks[kind] ?: kind.defaultLook

    fun looksFor(kind: BlockKind): List<BlockLook> =
        if (widget in widgetsWithoutScene) kind.looks - BlockLook.PICTURE_SCENE else kind.looks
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
