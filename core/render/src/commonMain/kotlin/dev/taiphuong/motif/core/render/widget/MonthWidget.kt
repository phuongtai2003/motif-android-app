package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.blocks.Scaled
import dev.taiphuong.motif.core.render.blocks.touching.CalendarBlock
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.design.widget.weekday

private const val SMALL_CALENDAR_SCALE = 0.74f

@Composable
internal fun MonthWidget(design: WidgetDesign, size: WidgetSize) {
    when (size) {
        WidgetSize.SMALL -> Scaled(SMALL_CALENDAR_SCALE) { Calendar(design) }
        WidgetSize.WIDE -> WideMonth(design)
        WidgetSize.LARGE -> LargeMonth(design)
    }
}

@Composable
private fun WideMonth(design: WidgetDesign) {
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Picture(design, 40.dp)
            Column {
                FittingLine(design.day.weekday, WIDEST_WEEKDAY, boldStyle(19), design.colors.strong, "primary")
                FittingLine("${design.day.day}", WIDEST_DAY, valueStyle(48), design.colors.text)
            }
        }
        Box(Modifier.width(150.dp).fillMaxHeight()) {
            Scaled(SMALL_CALENDAR_SCALE) { Calendar(design) }
        }
    }
}

@Composable
private fun LargeMonth(design: WidgetDesign) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Picture(design, 50.dp)
            Caption(design)
        }
        Calendar(design)
    }
}

@Composable
private fun Calendar(design: WidgetDesign) {
    CalendarBlock(
        block = design.block(BlockKind.CALENDAR),
        look = design.lookOf(BlockKind.CALENDAR),
        tokens = design.tokens,
        colors = design.colors,
    )
}
