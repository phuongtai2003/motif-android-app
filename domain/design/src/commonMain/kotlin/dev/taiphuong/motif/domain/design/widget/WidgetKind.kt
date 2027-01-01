package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.domain.design.blocks.BlockKind

enum class WidgetKind(val own: List<BlockKind>, val filled: List<BlockKind>) {
    CLOCK(
        own = listOf(BlockKind.PICTURE, BlockKind.CAPTION),
        filled = listOf(BlockKind.BIG_VALUE),
    ),
    DATE(
        own = listOf(BlockKind.PICTURE),
        filled = listOf(BlockKind.HEADING, BlockKind.CAPTION, BlockKind.BIG_VALUE),
    ),
    MONTH(
        own = listOf(BlockKind.PICTURE, BlockKind.CAPTION),
        filled = listOf(BlockKind.CALENDAR),
    ),
    WEATHER(
        own = listOf(BlockKind.CAPTION),
        filled = listOf(BlockKind.BIG_VALUE, BlockKind.PICTURE),
    ),
    COUNTDOWN(
        own = listOf(BlockKind.PICTURE, BlockKind.CAPTION),
        filled = listOf(BlockKind.BIG_VALUE),
    ),
    PROGRESS(
        own = listOf(BlockKind.PICTURE),
        filled = listOf(BlockKind.RING, BlockKind.PROGRESS),
    ),
    QUOTE(
        own = listOf(BlockKind.PICTURE, BlockKind.CAPTION, BlockKind.HEADING),
        filled = emptyList(),
    ),
}
