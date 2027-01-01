package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType

private const val PAGE_MARGIN = 24f
private const val COLUMN_GAP = 48f
private const val LARGEST_SCALE = 1.5f
private const val SMALL_BLOCK_WIDTH = 76f
private const val SMALL_BLOCK_GAP = 14f
private const val EQUAL_BLOCK_GAP = 12f
private const val MOST_EXTRA_GAP = 16f

private val introKinds = setOf(BlockKind.HEADING, BlockKind.CAPTION)
private val closingKinds = setOf(BlockKind.BUTTON, BlockKind.SECOND_BUTTON, BlockKind.NAVIGATION)
private val smallKinds = setOf(BlockKind.PICTURE, BlockKind.RING)
private val kindsReadFromTheTop =
    setOf(BlockKind.LIST, BlockKind.CHECKLIST, BlockKind.TABLE, BlockKind.CHAT, BlockKind.TEXT)

data class PageSize(val width: Float, val height: Float) {
    internal val columnWidth: Float get() = width - 2 * PAGE_MARGIN
}

data class Frame(val x: Float, val y: Float, val width: Float, val height: Float)

data class PlacedBlock(val block: Block, val look: BlockLook, val frame: Frame, val isOnPanel: Boolean)

data class BlockPage(val scale: Float, val panels: List<Frame>, val blocks: List<PlacedBlock>)

fun pageSizeOf(type: ComponentType): PageSize = when (type) {
    ComponentType.SCREEN -> PageSize(360f, 740f)

    ComponentType.BUTTON,
    ComponentType.INPUT,
    ComponentType.TOGGLE,
    ComponentType.NAVIGATION,
    ComponentType.LOADER,
    ComponentType.DATE_PICKER,
    -> PageSize(280f, 350f)

    ComponentType.WIDGET,
    ComponentType.CARD,
    ComponentType.LIST,
    ComponentType.CHART,
    ComponentType.EMPTY_STATE,
    -> PageSize(360f, 450f)
}

class PageParts(
    val intro: List<List<BlockRow>>,
    val middle: List<List<BlockRow>>,
    val closing: List<List<BlockRow>>,
    val isMiddleCentered: Boolean,
)

fun BlockArrangement.pageParts(): PageParts {
    val kindsAtTheBottom = if (BlockKind.CHAT in kinds) closingKinds + BlockKind.FIELD else closingKinds
    val intro = rows.takeWhile { it.isMadeOf(introKinds) }
    val closing = rows.drop(intro.size).takeLastWhile { it.isMadeOf(kindsAtTheBottom) }
    val middle = rows.drop(intro.size).dropLast(closing.size)
    return PageParts(
        intro = intro.groupedByPanel(),
        middle = middle.groupedByPanel(),
        closing = closing.groupedByPanel(),
        isMiddleCentered = middle.none { row -> row.blocks.any { it.kind in kindsReadFromTheTop } },
    )
}

private fun BlockRow.isMadeOf(kinds: Set<BlockKind>): Boolean = !isOnPanel && blocks.all { it.kind in kinds }

fun gapBetweenBlocks(space: Int): Float = 8f + space / 2f

fun gapOnPanel(space: Int): Float = 6f + space / 3f

fun PlacedBlock.extraHeight(countLines: CountLines): Float {
    val heights = BlockHeights(countLines)
    val planned = heights.heightOf(block, look, frame.width).least
    val roomInRows = if (block.kind == BlockKind.LIST) heights.roomInLowListRows(block, look, frame.width) else 0
    return frame.height - planned + roomInRows
}

fun placeBlocks(
    arrangement: BlockArrangement,
    space: Int,
    width: Float,
    height: Float,
    countLines: CountLines,
): BlockPage {
    val heights = BlockHeights(countLines)
    val ruler = RowRuler(pageSizeOf(arrangement.type).columnWidth, space) { block, blockWidth ->
        heights.heightOf(block, arrangement.lookOf(block.kind), blockWidth)
    }
    val planner = PagePlanner(arrangement, ruler, width, height)
    return when {
        arrangement.type != ComponentType.SCREEN -> planner.component()
        width > height && arrangement.hasTwoColumnsWhenWide -> planner.screenWithTwoColumns()
        else -> planner.screenWithOneColumn()
    }
}

internal class RowRuler(
    val columnWidth: Float,
    space: Int,
    private val heightOf: (Block, Float) -> BlockHeight,
) {
    val panelPadding = space.toFloat()
    val gap = gapBetweenBlocks(space)
    val gapOnPanel = gapOnPanel(space)
    private val heights = mutableMapOf<BlockRow, BlockHeight>()

    fun heightOf(row: BlockRow): BlockHeight = heights.getOrPut(row) {
        val ofBlocks = row.blocks.zip(spansOf(row)) { block, span -> heightOf(block, span.width) }
        BlockHeight(least = ofBlocks.maxOf { it.least }, most = ofBlocks.maxOf { it.most })
    }

    fun heightOf(rows: List<BlockRow>): Float {
        val groups = rows.groupedByPanel()
        val gaps = (groups.size - 1).coerceAtLeast(0) * gap
        return gaps + groups.sumOf { heightOfGroup(it).toDouble() }.toFloat()
    }

    fun heightOnPage(rows: List<BlockRow>): Float = heightOf(rows) + 2 * PAGE_MARGIN

    fun spansOf(row: BlockRow): List<Span> {
        val start = if (row.isOnPanel) panelPadding else 0f
        val width = columnWidth - 2 * start
        val (first, second) = row.blocks.firstAndSecond() ?: return listOf(Span(start, width))
        val firstIsSmall = first.kind in smallKinds
        val secondIsSmall = second.kind in smallKinds
        val gap = if (firstIsSmall == secondIsSmall) EQUAL_BLOCK_GAP else SMALL_BLOCK_GAP
        val firstWidth = when {
            firstIsSmall == secondIsSmall -> (width - gap) / 2
            firstIsSmall -> SMALL_BLOCK_WIDTH
            else -> width - gap - SMALL_BLOCK_WIDTH
        }
        return listOf(Span(start, firstWidth), Span(start + firstWidth + gap, width - gap - firstWidth))
    }

    private fun heightOfGroup(group: List<BlockRow>): Float {
        val around = if (group.first().isOnPanel) 2 * panelPadding + (group.size - 1) * gapOnPanel else 0f
        return around + group.sumOf { heightOf(it).least.toDouble() }.toFloat()
    }

    private fun List<Block>.firstAndSecond(): Pair<Block, Block>? = if (size < 2) null else Pair(get(0), get(1))
}

internal data class Span(val x: Float, val width: Float)

private class PagePlanner(
    private val arrangement: BlockArrangement,
    private val ruler: RowRuler,
    private val width: Float,
    private val height: Float,
) {
    private val rows = arrangement.rows
    private val columnWidth = ruler.columnWidth

    fun component(): BlockPage {
        val scale = scaleFor(columnWidth + 2 * PAGE_MARGIN, ruler.heightOnPage(rows))
        val column = ColumnPlanner(arrangement, ruler, x = (width / scale - columnWidth) / 2)
        column.place(rows, PAGE_MARGIN, height / scale - 2 * PAGE_MARGIN, isCentered = true)
        return BlockPage(scale, column.panels, column.blocks)
    }

    fun screenWithOneColumn(): BlockPage {
        val scale = scaleFor(columnWidth + 2 * PAGE_MARGIN, ruler.heightOnPage(rows))
        val column = ColumnPlanner(arrangement, ruler, x = (width / scale - columnWidth) / 2)
        val parts = arrangement.pageParts()
        val intro = parts.intro.flatten()
        val middle = parts.middle.flatten()
        val closing = parts.closing.flatten()
        val introHeight = ruler.heightOf(intro)
        val closingHeight = ruler.heightOf(closing)
        val bottom = height / scale - PAGE_MARGIN
        val middleTop = PAGE_MARGIN + if (intro.isEmpty()) 0f else introHeight + ruler.gap
        val middleBottom = bottom - if (closing.isEmpty()) 0f else closingHeight + ruler.gap
        column.place(intro, PAGE_MARGIN, introHeight, isCentered = false)
        column.place(middle, middleTop, middleBottom - middleTop, parts.isMiddleCentered)
        column.place(closing, bottom - closingHeight, closingHeight, isCentered = false)
        return BlockPage(scale, column.panels, column.blocks)
    }

    fun screenWithTwoColumns(): BlockPage {
        val rowsOnTheLeft = rowsOnTheLeft()
        val left = rows.take(rowsOnTheLeft)
        val right = rows.drop(rowsOnTheLeft)
        val contentWidth = 2 * columnWidth + COLUMN_GAP
        val scale = scaleFor(
            contentWidth + 2 * PAGE_MARGIN,
            maxOf(ruler.heightOnPage(left), ruler.heightOnPage(right)),
        )
        val x = (width / scale - contentWidth) / 2
        val room = height / scale - 2 * PAGE_MARGIN
        val leftColumn = ColumnPlanner(arrangement, ruler, x)
        val rightColumn = ColumnPlanner(arrangement, ruler, x + columnWidth + COLUMN_GAP)
        leftColumn.place(left, PAGE_MARGIN, room, isCentered = true)
        rightColumn.place(right, PAGE_MARGIN, room, isCentered = true)
        return BlockPage(
            scale = scale,
            panels = leftColumn.panels + rightColumn.panels,
            blocks = leftColumn.blocks + rightColumn.blocks,
        )
    }

    private fun scaleFor(neededWidth: Float, neededHeight: Float): Float =
        minOf(width / neededWidth, height / neededHeight, LARGEST_SCALE)

    private fun rowsOnTheLeft(): Int {
        val middle = rows.size / 2
        return (1 until rows.size)
            .filter { count -> count == middle || !(rows[count - 1].isOnPanel && rows[count].isOnPanel) }
            .minBy { count -> maxOf(ruler.heightOf(rows.take(count)), ruler.heightOf(rows.drop(count))) }
    }
}

private class ColumnPlanner(
    private val arrangement: BlockArrangement,
    private val ruler: RowRuler,
    private val x: Float,
) {
    val panels = mutableListOf<Frame>()
    val blocks = mutableListOf<PlacedBlock>()

    fun place(rows: List<BlockRow>, top: Float, room: Float, isCentered: Boolean) {
        val groups = rows.groupedByPanel()
        val gaps = (groups.size - 1).coerceAtLeast(0)
        val freeRoom = (room - ruler.heightOf(rows)).coerceAtLeast(0f)
        val mostGrowth = rows.sumOf { row -> ruler.heightOf(row).growth.toDouble() }.toFloat()
        val growthPart = if (mostGrowth > 0) (freeRoom / mostGrowth).coerceAtMost(1f) else 0f
        val roomForGaps = freeRoom - mostGrowth * growthPart
        val extraGap = if (gaps > 0) (roomForGaps / gaps).coerceAtMost(MOST_EXTRA_GAP) else 0f
        var y = top + if (isCentered) (roomForGaps - extraGap * gaps) / 2 else 0f
        groups.forEach { group ->
            val bottom = placeGroup(group, y, growthPart)
            y = bottom + ruler.gap + extraGap
        }
    }

    private fun placeGroup(group: List<BlockRow>, top: Float, growthPart: Float): Float {
        val isOnPanel = group.first().isOnPanel
        val padding = if (isOnPanel) ruler.panelPadding else 0f
        var y = top + padding
        group.forEachIndexed { index, row ->
            if (index > 0) y += ruler.gapOnPanel
            val rowHeight = ruler.heightOf(row).let { it.least + it.growth * growthPart }
            placeRow(row, y, rowHeight)
            y += rowHeight
        }
        val bottom = y + padding
        if (isOnPanel) panels += Frame(x, top, ruler.columnWidth, bottom - top)
        return bottom
    }

    private fun placeRow(row: BlockRow, y: Float, height: Float) {
        blocks += row.blocks.zip(ruler.spansOf(row)) { block, span ->
            val frame = Frame(x + span.x, y, span.width, height)
            PlacedBlock(block, arrangement.lookOf(block.kind), frame, row.isOnPanel)
        }
    }
}
