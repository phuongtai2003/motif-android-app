package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.blocks.readBlocks

fun readWidget(lines: String, kind: WidgetKind): BlockArrangement? {
    val blocks = readBlocks(lines, ComponentType.SCREEN)?.rows.orEmpty().flatMap { it.blocks }
    val linesByKind = blocks.groupBy({ it.kind }, { it.lines }).mapValues { (_, lines) -> lines.flatten() }
    val rows = kind.own.map { own ->
        val linesOfBlock = linesByKind[own] ?: return null
        BlockRow(listOf(Block(own, linesOfBlock)), isOnPanel = false)
    }
    return BlockArrangement(ComponentType.WIDGET, rows, widget = kind)
}
