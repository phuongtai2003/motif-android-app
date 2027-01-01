package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.blocks.Frame
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.gapBetweenBlocks
import dev.taiphuong.motif.domain.design.blocks.guessLinesInWidestFont
import dev.taiphuong.motif.domain.design.blocks.pageParts
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.blocks.placeBlocks
import kotlin.math.roundToInt

internal class PlacedRow(val blocks: List<PlacedBlock>) {
    private val widths = blocks.map { it.frame.width }
    private val areEqual = widths.distinctBy { it.roundToInt() }.size == 1

    val gap: Int
        get() {
            val (first, second) = blocks.map { it.frame }
            return (second.x - first.x - first.width).roundToInt()
        }

    fun widthOfNarrow(placed: PlacedBlock): Int? =
        placed.frame.width.takeIf { !areEqual && it == widths.min() }?.roundToInt()
}

internal class PlacedGroup(val rows: List<PlacedRow>, val panel: Frame?) {
    val top: Float = panel?.y ?: rows.first().blocks.minOf { it.frame.y }
    val bottom: Float = panel?.let { it.y + it.height } ?: rows.last().blocks.maxOf { it.frame.y + it.frame.height }
}

internal class PlacedPage(
    val page: BlockPage,
    val intro: List<PlacedGroup>,
    val middle: List<PlacedGroup>,
    val closing: List<PlacedGroup>,
    val isMiddleCentered: Boolean,
    val gap: Int,
) {
    val edgesOfMiddleWithGap: String? = when {
        intro.isNotEmpty() && closing.isNotEmpty() -> "vertical"
        intro.isNotEmpty() -> "top"
        closing.isNotEmpty() -> "bottom"
        else -> null
    }
}

internal fun placedPageOf(arrangement: BlockArrangement, tokens: DesignTokens): PlacedPage {
    val size = pageSizeOf(arrangement.type)
    val space = tokens.space.value.roundToInt()
    val page = placeBlocks(arrangement, space, size.width, size.height, guessLinesInWidestFont)
    val blocks = page.blocks.iterator()
    val panels = page.panels.iterator()
    val parts = arrangement.pageParts()
    return PlacedPage(
        page = page,
        intro = parts.intro.placed(blocks, panels),
        middle = parts.middle.placed(blocks, panels),
        closing = parts.closing.placed(blocks, panels),
        isMiddleCentered = parts.isMiddleCentered,
        gap = gapBetweenBlocks(space).roundToInt(),
    )
}

internal fun List<PlacedGroup>.gapBetweenGroups(): Int? =
    zipWithNext { above, below -> (below.top - above.bottom).roundToInt() }.firstOrNull()

private fun List<List<BlockRow>>.placed(
    blocks: Iterator<PlacedBlock>,
    panels: Iterator<Frame>,
): List<PlacedGroup> = map { rows ->
    PlacedGroup(
        rows = rows.map { row -> PlacedRow(row.blocks.map { blocks.next() }) },
        panel = if (rows.first().isOnPanel) panels.next() else null,
    )
}
