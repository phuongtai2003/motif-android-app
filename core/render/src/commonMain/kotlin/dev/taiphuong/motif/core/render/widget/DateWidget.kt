package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.blocks.reading.CaptionBlock
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WidgetSize

internal const val WIDEST_WEEKDAY = "Wednesday"
internal const val WIDEST_DAY = "28"

@Composable
internal fun DateWidget(design: WidgetDesign, size: WidgetSize) {
    when (size) {
        WidgetSize.SMALL -> SmallDate(design)
        WidgetSize.WIDE -> WideDate(design)
        WidgetSize.LARGE -> LargeDate(design)
    }
}

@Composable
private fun SmallDate(design: WidgetDesign) {
    val captionLook = design.lookOf(BlockKind.CAPTION).takeIf { it != BlockLook.CAPTION_CHIP }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        WeekdayAndMonth(design, largestSize = 21, captionLook ?: BlockLook.CAPTION_PLAIN)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(Modifier.weight(1f)) { BigValue(design, WIDEST_DAY, largestSize = 70) }
            Picture(design, 42.dp, Modifier.padding(bottom = 6.dp))
        }
    }
}

@Composable
private fun WideDate(design: WidgetDesign) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(124.dp)) { BigValue(design, WIDEST_DAY, largestSize = 100) }
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Picture(design, 50.dp)
            WeekdayAndMonth(design, largestSize = 26, design.lookOf(BlockKind.CAPTION))
        }
    }
}

@Composable
private fun LargeDate(design: WidgetDesign) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        WidePicture(design, 130.dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(140.dp)) { BigValue(design, WIDEST_DAY, largestSize = 116) }
            WeekdayAndMonth(design, largestSize = 28, design.lookOf(BlockKind.CAPTION))
        }
    }
}

@Composable
private fun WeekdayAndMonth(design: WidgetDesign, largestSize: Int, captionLook: BlockLook) {
    Column {
        Weekday(design, largestSize)
        CaptionBlock(design.block(BlockKind.CAPTION), captionLook, design.colors)
    }
}

@Composable
private fun Weekday(design: WidgetDesign, largestSize: Int) {
    val weekday = design.block(BlockKind.HEADING).value(0)
    val style = boldStyle(largestSize)
    val colors = design.colors
    when (design.lookOf(BlockKind.HEADING)) {
        BlockLook.HEADING_MARKER -> Box(
            Modifier
                .padding(bottom = 3.dp)
                .part("primary", "radius")
                .background(colors.primary, design.tokens.shape())
                .padding(horizontal = 9.dp, vertical = 2.dp),
        ) {
            FittingLine(weekday, WIDEST_WEEKDAY, style, colors.onPrimary, "primary")
        }

        BlockLook.HEADING_COLORED -> FittingLine(weekday, WIDEST_WEEKDAY, style, colors.strong, "primary")

        else -> FittingLine(weekday, WIDEST_WEEKDAY, style, colors.text)
    }
}
