package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.bigValueSize
import dev.taiphuong.motif.domain.design.blocks.extraHeight
import dev.taiphuong.motif.domain.design.blocks.guessLinesInWidestFont
import dev.taiphuong.motif.domain.design.blocks.weeksInMonth
import kotlin.math.roundToInt

private const val NARROWEST_SCENE = 200f
private const val LEAST_GAP_IN_LIST = 10
private const val PADDING_OF_FILLED_VALUE = 40f
private const val LARGEST_NUMBER_OF_SIDE = 48f
private const val ROOM_AROUND_NUMBER_OF_SIDE = 22f
private const val WIDEST_MESSAGE = 0.8f
private const val HEIGHT_ABOVE_DAYS = 54
internal const val KEY_GAP = 8

internal fun PlacedBlock.stretchedHeight(): Int? =
    frame.height.roundToInt().takeIf { extraHeight(guessLinesInWidestFont).roundToInt() > 0 }

internal fun PlacedBlock.gapBetween(lineCount: Int): Int =
    (extraHeight(guessLinesInWidestFont) / (lineCount - 1).coerceAtLeast(1)).roundToInt()

internal fun PlacedBlock.gapInList(): Int = LEAST_GAP_IN_LIST + gapBetween(block.lines.size)

internal fun PlacedBlock.sizeOfBigValue(countNumberLines: CountLines): Int {
    val padding = if (look == BlockLook.BIG_VALUE_FILLED) PADDING_OF_FILLED_VALUE else 0f
    return bigValueSize(block.value(0), frame.width - padding, countNumberLines).roundToInt()
}

internal fun PlacedBlock.sizeOfSides(countNumberLines: CountLines): Int {
    val numberWidth = frame.width / 2 - ROOM_AROUND_NUMBER_OF_SIDE
    return listOf(1, 3)
        .minOf { bigValueSize(block.value(it), numberWidth, countNumberLines) }
        .coerceAtMost(LARGEST_NUMBER_OF_SIDE)
        .roundToInt()
}

internal fun PlacedBlock.sizeOfPicture(): Int = minOf(frame.width, frame.height).roundToInt()

internal fun PlacedBlock.hasRoomForScene(): Boolean = frame.width > NARROWEST_SCENE

internal fun PlacedBlock.widestMessage(): Int = (frame.width * WIDEST_MESSAGE).roundToInt()

internal fun PlacedBlock.heightOfKeyRow(): Int {
    val rowCount = block.lines.size
    return ((frame.height - KEY_GAP * (rowCount - 1)) / rowCount).roundToInt()
}

internal fun PlacedBlock.heightOfWeek(): Int =
    ((frame.height - HEIGHT_ABOVE_DAYS) / weeksInMonth(block.value(0))).roundToInt()
