package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.Emoji
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WeatherHour
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.design.widget.exampleHours

private const val WIDEST_TEMPERATURE = "-00°"
private const val WIDEST_HIGH_AND_LOW = "▲ 00°  ▼ -00°"

@Composable
internal fun WeatherWidget(design: WidgetDesign, size: WidgetSize) {
    when (size) {
        WidgetSize.SMALL -> SmallWeather(design)
        WidgetSize.WIDE -> WideWeather(design)
        WidgetSize.LARGE -> LargeWeather(design)
    }
}

@Composable
private fun SmallWeather(design: WidgetDesign) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { Caption(design, BlockLook.CAPTION_PLAIN) }
            Picture(design, 44.dp)
        }
        BigValue(design, WIDEST_TEMPERATURE, largestSize = 54)
        HighAndLow(design, largestSize = 13)
    }
}

@Composable
private fun WideWeather(design: WidgetDesign) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Caption(design)
            Spacer(Modifier.weight(1f))
            BigValue(design, WIDEST_TEMPERATURE, largestSize = 70)
            HighAndLow(design, largestSize = 14)
        }
        Picture(design, 118.dp)
    }
}

@Composable
private fun LargeWeather(design: WidgetDesign) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1f)) {
                Caption(design)
                Spacer(Modifier.height(10.dp))
                BigValue(design, WIDEST_TEMPERATURE, largestSize = 84)
                HighAndLow(design, largestSize = 15)
            }
            Picture(design, 128.dp)
        }
        NextHours(design)
    }
}

@Composable
private fun HighAndLow(design: WidgetDesign, largestSize: Int) {
    FittingLine(
        text = design.block(BlockKind.BIG_VALUE).value(1),
        widestText = WIDEST_HIGH_AND_LOW,
        style = TextStyle(fontSize = largestSize.sp, lineHeight = 1.14.em),
        color = design.colors.quiet,
    )
}

@Composable
private fun NextHours(design: WidgetDesign) {
    val shape = design.tokens.shape(largestRadius = design.tokens.radius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .part("surface", "radius", "borderWidth")
            .background(design.colors.fill, shape)
            .borderOfDesign(design.tokens, design.colors.text, shape),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        exampleHours.forEach { Hour(it, design) }
    }
}

@Composable
private fun Hour(hour: WeatherHour, design: WidgetDesign) {
    Column(
        modifier = Modifier.width(58.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BlockText(hour.hour, BlockTextStyle.Small, design.colors.quietOnFill)
        Emoji(hour.sky, 25.sp)
        BlockText(hour.degrees, BlockTextStyle.RowTitle, design.colors.textOnFill)
    }
}
