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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.widget.model.LiveTextName

internal const val WIDEST_WEEKDAY = "Wednesday"
internal const val WIDEST_DAY = "00"
private const val MARKER_MAX_RADIUS = 14f
private const val CHIP_RADIUS = 100f
private val MonthCapitalsStyle = BlockTextStyle.SmallBold.copy(fontSize = 11.5.sp, letterSpacing = 1.1.sp)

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
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        WeekdayAndMonth(design, largestSize = 21, BlockLook.CAPTION_PLAIN)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(Modifier.weight(1f)) { BigValue(design, WIDEST_DAY, largestSize = 70, LiveTextName.DAY) }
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
        Box(Modifier.width(124.dp)) { BigValue(design, WIDEST_DAY, largestSize = 100, LiveTextName.DAY) }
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
            Box(Modifier.width(140.dp)) { BigValue(design, WIDEST_DAY, largestSize = 116, LiveTextName.DAY) }
            WeekdayAndMonth(design, largestSize = 28, design.lookOf(BlockKind.CAPTION))
        }
    }
}

@Composable
private fun WeekdayAndMonth(design: WidgetDesign, largestSize: Int, captionLook: BlockLook) {
    Column {
        Weekday(design, largestSize)
        MonthName(design, captionLook)
    }
}

@Composable
private fun Weekday(design: WidgetDesign, largestSize: Int) {
    val weekday = design.weekday
    val style = boldStyle(largestSize)
    val widest = rememberWidestLine(design.weekdayCandidates, style)
    val colors = design.colors
    when (design.lookOf(BlockKind.HEADING)) {
        BlockLook.HEADING_MARKER -> Box(
            Modifier
                .padding(bottom = 3.dp)
                .livePlate(LiveTextName.WEEKDAY, colors.primary, minOf(design.tokens.radius.value, MARKER_MAX_RADIUS))
                .part("primary", "radius")
                .background(colors.primary, design.tokens.shape())
                .padding(horizontal = 9.dp, vertical = 2.dp),
        ) {
            FittingLine(weekday, widest, style, colors.onPrimary, "primary", LiveTextName.WEEKDAY)
        }

        BlockLook.HEADING_COLORED ->
            FittingLine(weekday, widest, style, colors.strong, "primary", LiveTextName.WEEKDAY)

        else -> FittingLine(weekday, widest, style, colors.text, live = LiveTextName.WEEKDAY)
    }
}

@Composable
private fun MonthName(design: WidgetDesign, look: BlockLook) {
    val month = design.month
    val colors = design.colors
    when (look) {
        BlockLook.CAPTION_CAPITALS -> BlockText(
            text = month.uppercase(),
            style = MonthCapitalsStyle,
            color = colors.quiet,
            modifier = Modifier.liveText(LiveTextName.MONTH, MonthCapitalsStyle, colors.quiet, isCapitals = true),
            mostLines = 2,
        )

        BlockLook.CAPTION_CHIP -> Box(
            Modifier
                .livePlate(LiveTextName.MONTH, colors.accent, CHIP_RADIUS)
                .part("accent")
                .background(colors.accent, CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            BlockText(
                text = month,
                style = BlockTextStyle.SmallBold,
                color = colors.onAccent,
                modifier = Modifier.liveText(LiveTextName.MONTH, BlockTextStyle.SmallBold, colors.onAccent),
                colorToken = "accent",
            )
        }

        else -> BlockText(
            text = month,
            style = BlockTextStyle.Small,
            color = colors.quiet,
            modifier = Modifier.liveText(LiveTextName.MONTH, BlockTextStyle.Small, colors.quiet),
            mostLines = 2,
        )
    }
}
