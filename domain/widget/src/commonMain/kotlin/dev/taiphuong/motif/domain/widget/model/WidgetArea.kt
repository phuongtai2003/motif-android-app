package dev.taiphuong.motif.domain.widget.model

import dev.taiphuong.motif.domain.design.widget.WidgetSize

private const val SMALL_BELOW_DP = 250

data class WidgetArea(val width: Int, val height: Int) {
    init {
        require(width > 0 && height > 0) { "An area needs positive sides, not ${width}x$height." }
    }

    val size: WidgetSize
        get() = when {
            width * 2 >= height * 3 -> WidgetSize.WIDE
            minOf(width, height) < SMALL_BELOW_DP -> WidgetSize.SMALL
            else -> WidgetSize.LARGE
        }
}
