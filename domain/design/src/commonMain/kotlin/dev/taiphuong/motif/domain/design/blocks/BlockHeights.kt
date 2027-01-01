package dev.taiphuong.motif.domain.design.blocks

import kotlin.math.ceil
import kotlin.math.min

private const val NARROW_BLOCK = 200f
private const val NARROW_BIG_VALUE = 260f
private const val NARROWEST_TEXT = 20f
private const val BIG_VALUE_LINE_HEIGHT = 1.18f
private const val LIST_VALUE_STEP = 0.06f
private const val LIST_VALUE_STEPS = 6
private const val CELL_GAP = 8
private const val HEADER_CELL_PADDING = 16
private const val CHIP_GAP = 8
private const val TAG_PADDING = 26
private const val CHOICE_PADDING = 34

internal data class BlockHeight(val least: Float, val most: Float = least) {
    val growth: Float get() = most - least
}

private data class TextStyle(val size: Float, val lineHeight: Int, val isBold: Boolean = false)

private val headingStyle = TextStyle(30f, 36, isBold = true)
private val bodyStyle = TextStyle(16f, 24)
private val smallStyle = TextStyle(13f, 18)
private val smallBoldStyle = TextStyle(13f, 18, isBold = true)
private val capitalsStyleWithLetterSpacing = TextStyle(13.5f, 18, isBold = true)
private val litLineStyle = TextStyle(26f, 34, isBold = true)
private val quietLineStyle = TextStyle(17f, 26)
private val rowTitleStyle = TextStyle(15f, 20, isBold = true)
private val cellStyle = TextStyle(14f, 20)
private val messageStyle = TextStyle(15f, 21)

fun bigValueSize(value: String, width: Float, countLines: CountLines): Float {
    val largest = if (width < NARROW_BIG_VALUE) 40 else 68
    val sizes = (largest downTo 20 step 2).map { it.toFloat() }
    return sizes.firstOrNull { size -> countLines(value, size, width, true) == 1 } ?: sizes.last()
}

fun listValueWidth(value: String, rowWidth: Float, countLines: CountLines): Float {
    if (value.isEmpty()) return 0f
    val widths = (1..LIST_VALUE_STEPS).map { step -> step * LIST_VALUE_STEP * rowWidth }
    return widths.firstOrNull { countLines(value, smallBoldStyle.size, it, true) == 1 } ?: widths.last()
}

internal class BlockHeights(private val countLines: CountLines) {
    fun heightOf(block: Block, look: BlockLook, width: Float): BlockHeight = when (block.kind) {
        BlockKind.HEADING -> fixed(headingHeight(block, look, width))
        BlockKind.TEXT -> fixed(paragraphHeight(block, look, width))
        BlockKind.CAPTION -> fixed(captionHeight(block, look, width))
        BlockKind.BIG_VALUE -> fixed(bigValueHeight(block, look, width))
        BlockKind.TWO_SIDES -> fixed(if (look == BlockLook.TWO_SIDES_FILLED) 118 else 90)
        BlockKind.LINES -> fixed(threeLinesHeight(block, look, width))
        BlockKind.PICTURE -> pictureHeight(look, width)
        BlockKind.LIST -> listHeight(block, look, width)
        BlockKind.CHECKLIST -> checklistHeight(block, width)
        BlockKind.TABLE -> fixed(tableHeight(block, look, width))
        BlockKind.TAGS -> fixed(chipRows(block.lines.first(), width, TAG_PADDING) * 40 - CHIP_GAP)
        BlockKind.CHAT -> fixed(chatHeight(block, width))
        BlockKind.BARS -> BlockHeight(110f, 220f)
        BlockKind.CURVE -> BlockHeight(96f, 190f)
        BlockKind.RING -> ringHeight(block, look, width)
        BlockKind.PROGRESS -> fixed(if (block.value(1).isEmpty() && block.value(2).isEmpty()) 16 else 42)
        BlockKind.PLAYER -> fixed(64)
        BlockKind.STARS -> fixed(if (look == BlockLook.STARS_NUMBER) 52 else 40)
        BlockKind.BUTTON -> fixed(if (look == BlockLook.BUTTON_SHADOW) 58 else 52)
        BlockKind.SECOND_BUTTON -> fixed(if (look == BlockLook.SECOND_BUTTON_SOFT) 48 else 34)
        BlockKind.FIELD -> fixed(52)
        BlockKind.SWITCH -> fixed(maxOf(40, textHeight(block.value(0), bodyStyle, width - 68, mostLines = 2)))
        BlockKind.SLIDER -> fixed(56)
        BlockKind.STEPPER -> fixed(48)
        BlockKind.KEYS -> BlockHeight(block.lines.size * 58f - 8, block.lines.size * 84f - 8)
        BlockKind.CHOICE -> fixed(choiceHeight(block, look, width))
        BlockKind.CALENDAR -> weeksInMonth(block.value(0)).let { BlockHeight(54f + it * 32, 54f + it * 44) }
        BlockKind.NAVIGATION -> fixed(68)
        BlockKind.LOADER -> fixed(loaderHeight(block, look, width))
    }

    fun roomInLowListRows(list: Block, look: BlockLook, width: Float): Int = list.lines
        .filter { row -> row.first().isEmpty() }
        .sumOf { row -> (pictureHeightInList(look) - listTextHeight(row, look, width)).coerceAtLeast(0) }

    private fun fixed(height: Int) = BlockHeight(height.toFloat())

    private fun headingHeight(block: Block, look: BlockLook, width: Float): Int =
        if (look == BlockLook.HEADING_MARKER) {
            textHeight(block.value(0), headingStyle, width - 28, mostLines = 2) + 16
        } else {
            textHeight(block.value(0), headingStyle, width, mostLines = 3)
        }

    private fun paragraphHeight(block: Block, look: BlockLook, width: Float): Int =
        if (look == BlockLook.TEXT_QUOTE) {
            textHeight(block.value(0), bodyStyle, width - 18, mostLines = 6) + 8
        } else {
            textHeight(block.value(0), bodyStyle, width, mostLines = 6)
        }

    private fun captionHeight(block: Block, look: BlockLook, width: Float): Int = when (look) {
        BlockLook.CAPTION_CHIP -> 28

        BlockLook.CAPTION_CAPITALS ->
            textHeight(block.value(0).uppercase(), capitalsStyleWithLetterSpacing, width, mostLines = 2)

        else -> textHeight(block.value(0), smallStyle, width, mostLines = 2)
    }

    private fun bigValueHeight(block: Block, look: BlockLook, width: Float): Int {
        val isFilled = look == BlockLook.BIG_VALUE_FILLED
        val textWidth = if (isFilled) width - 40 else width
        val valueHeight = ceil(bigValueSize(block.value(0), textWidth, countLines) * BIG_VALUE_LINE_HEIGHT).toInt()
        val captionHeight = textHeight(block.value(1), smallStyle, textWidth, mostLines = 2)
        val captionGap = if (captionHeight > 0) 4 else 0
        return valueHeight + captionGap + captionHeight + if (isFilled) 36 else 0
    }

    private fun threeLinesHeight(block: Block, look: BlockLook, width: Float): Int {
        val quietHeight = listOf(0, 2).sumOf { textHeight(block.value(it), quietLineStyle, width, mostLines = 2) }
        val litHeight = if (look == BlockLook.LINES_MARKER) {
            textHeight(block.value(1), litLineStyle, width - 32, mostLines = 3) + 16
        } else {
            textHeight(block.value(1), litLineStyle, width, mostLines = 3)
        }
        return quietHeight + litHeight + 20
    }

    private fun pictureHeight(look: BlockLook, width: Float): BlockHeight = when {
        width < NARROW_BLOCK -> BlockHeight(min(width, 72f))
        look == BlockLook.PICTURE_SCENE -> BlockHeight(132f, 230f)
        else -> BlockHeight(116f, 200f)
    }

    private fun ringHeight(block: Block, look: BlockLook, width: Float): BlockHeight = when {
        width < NARROW_BLOCK -> BlockHeight(if (block.value(1).isEmpty()) 84f else 108f)

        look == BlockLook.RING_GAUGE ->
            BlockHeight(128f + textHeight(block.value(1), smallStyle, width, mostLines = 1))

        else -> BlockHeight(140f, 200f)
    }

    private fun listHeight(block: Block, look: BlockLook, width: Float): BlockHeight {
        val gaps = block.lines.size - 1
        val gap = if (look == BlockLook.LIST_LINES) 1 else 10
        val least = block.lines.sumOf { listRowHeight(it, look, width) } + gaps * gap
        return BlockHeight(least.toFloat(), least + gaps * 12f)
    }

    private fun listRowHeight(row: List<String>, look: BlockLook, width: Float): Int {
        val padding = when (look) {
            BlockLook.LIST_CARDS -> 24
            BlockLook.LIST_LINES -> 20
            else -> 0
        }
        return maxOf(pictureHeightInList(look), listTextHeight(row, look, width)) + padding
    }

    private fun pictureHeightInList(look: BlockLook): Int = if (look == BlockLook.LIST_STICKERS) 44 else 28

    private fun listTextHeight(row: List<String>, look: BlockLook, width: Float): Int {
        val rowWidth = if (look == BlockLook.LIST_CARDS) width - 28 else width
        val pictureWidth = when {
            row.first().isEmpty() -> 0
            look == BlockLook.LIST_STICKERS -> 56
            else -> 44
        }
        val value = row.getOrElse(3) { "" }
        val valueWidth = listValueWidth(value, rowWidth, countLines)
        val valueGap = if (value.isEmpty()) 0 else 12
        val textWidth = rowWidth - pictureWidth - valueWidth - valueGap
        val textHeight = textHeight(row[1], rowTitleStyle, textWidth, mostLines = 2) +
            textHeight(row.getOrElse(2) { "" }, smallStyle, textWidth, mostLines = 1)
        val valueHeight = textHeight(value, smallBoldStyle, valueWidth, mostLines = 2)
        return maxOf(textHeight, valueHeight)
    }

    private fun checklistHeight(block: Block, width: Float): BlockHeight {
        val least = block.lines.sumOf { textHeight(it.first(), bodyStyle, width - 38, mostLines = 2) + 16 }
        return BlockHeight(least.toFloat(), least + block.lines.size * 10f)
    }

    private fun tableHeight(block: Block, look: BlockLook, width: Float): Int {
        val columns = block.lines.maxOf { it.size }
        val padding = if (look == BlockLook.TABLE_HEADER) HEADER_CELL_PADDING else 0
        val cellWidth = (width - (columns - 1) * CELL_GAP) / columns - padding
        return block.lines.withIndex().sumOf { (rowIndex, row) ->
            val isHeader = rowIndex == 0 && block.hasHeaderRow
            row.withIndex().maxOf { (column, cell) ->
                val style = cellStyle.copy(isBold = isHeader || column == 0)
                maxOf(textHeight(cell, style, cellWidth, mostLines = 2), style.lineHeight)
            } + 20
        }
    }

    private fun chatHeight(block: Block, width: Float): Int {
        val messageWidth = width * 0.8f - 30
        val messagesHeight = block.lines.sumOf { (_, message) ->
            textHeight(message, messageStyle, messageWidth, mostLines = 4) + 20
        }
        return messagesHeight + (block.lines.size - 1) * 8
    }

    private fun choiceHeight(block: Block, look: BlockLook, width: Float): Int = when (look) {
        BlockLook.CHOICE_ROWS -> block.lines.first().size * 44
        BlockLook.CHOICE_CHIPS -> chipRows(block.lines.first(), width, CHOICE_PADDING) * 48 - CHIP_GAP
        else -> 46
    }

    private fun loaderHeight(block: Block, look: BlockLook, width: Float): Int {
        val pictureHeight = if (look == BlockLook.LOADER_RING) 84 else 48
        return pictureHeight + textHeight(block.value(0), rowTitleStyle, width, mostLines = 2)
    }

    private fun chipRows(words: List<String>, width: Float, padding: Int): Int {
        var rows = 1
        var wordsInRow = emptyList<String>()
        words.forEach { word ->
            val isFull = wordsInRow.isNotEmpty() && !fitsIntoRow(wordsInRow + word, width, padding)
            if (isFull) rows++
            wordsInRow = if (isFull) listOf(word) else wordsInRow + word
        }
        return rows
    }

    private fun fitsIntoRow(words: List<String>, width: Float, padding: Int): Boolean {
        val textWidth = width - words.size * padding - (words.size - 1) * CHIP_GAP
        return textWidth > 0 && countLines(words.joinToString(""), smallBoldStyle.size, textWidth, true) == 1
    }

    private fun textHeight(text: String, style: TextStyle, width: Float, mostLines: Int): Int {
        if (text.isEmpty()) return 0
        val lines = countLines(text, style.size, maxOf(width, NARROWEST_TEXT), style.isBold)
        return min(lines, mostLines) * style.lineHeight
    }
}
