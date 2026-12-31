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
    val everSmaller = generateSequence(this) { it.withoutLastLine() }
    return everSmaller.firstOrNull { smaller -> rulers.all { it.heightOnPage(smaller.rows) <= mostHeight } }
        ?: everSmaller.last()
}

private fun BlockArrangement.withoutLastLine(): BlockArrangement? {
    val remainingRows = rows.dropLast(1) + listOfNotNull(rows.last().withoutLastLine())
    if (remainingRows.isEmpty()) return null
    val smaller = BlockArrangement(type, remainingRows)
    return smaller.copy(looks = looks.filterKeys { it in smaller.kinds })
}

private fun BlockRow.withoutLastLine(): BlockRow? {
    val block = blocks.singleOrNull() ?: return null
    val fewestLines = if (block.hasHeaderRow) 2 else 1
    if (block.lines.size <= fewestLines) return null
    return copy(blocks = listOf(block.copy(lines = block.lines.dropLast(1))))
}

private fun highestLook(block: Block, width: Float): BlockHeight =
    heightsInAnyFont.flatMap { heights -> block.kind.looks.map { heights.heightOf(block, it, width) } }
        .maxBy { it.least }
