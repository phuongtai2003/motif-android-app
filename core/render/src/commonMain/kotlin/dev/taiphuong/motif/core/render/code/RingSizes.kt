package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

private const val NARROWEST_LARGE_RING = 200f
private const val GAUGE_WIDTH = 220f
private const val GAUGE_HEIGHT = 122f
private const val CAPTION_HEIGHT = 24f

internal fun PlacedBlock.isSmallRing(): Boolean = frame.width < NARROWEST_LARGE_RING

internal fun PlacedBlock.sizeOfRing(): Int {
    val height = if (isSmallRing()) heightAboveCaption() else frame.height
    return minOf(frame.width, height).roundToInt()
}

internal fun PlacedBlock.sizeOfGauge(): Int {
    val scale = if (isSmallRing()) minOf(frame.width / GAUGE_WIDTH, heightAboveCaption() / GAUGE_HEIGHT) else 1f
    return (GAUGE_WIDTH * scale).roundToInt()
}

private fun PlacedBlock.heightAboveCaption(): Float =
    if (block.value(1).isEmpty()) frame.height else frame.height - CAPTION_HEIGHT
