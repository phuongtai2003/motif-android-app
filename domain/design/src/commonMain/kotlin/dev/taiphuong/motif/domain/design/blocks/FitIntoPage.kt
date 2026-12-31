package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.sharedTokens

private const val SMALLEST_SCALE = 0.75f

private val spaces = (sharedTokens.getValue("space") as TokenSpec.Number).let { it.min..it.max }
private val heightsInAnyFont = listOf(
    BlockHeights(guessLinesInWidestFont),
    BlockHeights { _, _, _, _ -> 1 },
)

fun BlockArrangement.fitIntoPage(): BlockArrangement {
    val page = pageSizeOf(type)
    val mostHeight = page.height / SMALLEST_SCALE
    val rulers = spaces.map { space -> RowRuler(page.columnWidth, space, ::highestLook) }
    val rowsThatFit = (rows.size downTo 2).firstOrNull { count ->
        rulers.all { it.heightOnPage(rows.take(count)) <= mostHeight }
    }
    return withFirstRows(rowsThatFit ?: 1)
}

private fun highestLook(block: Block, width: Float): BlockHeight =
    heightsInAnyFont.flatMap { heights -> block.kind.looks.map { heights.heightOf(block, it, width) } }
        .maxBy { it.least }
