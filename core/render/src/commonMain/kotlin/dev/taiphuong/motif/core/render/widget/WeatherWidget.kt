package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.reading.CapitalsStyle
import dev.taiphuong.motif.core.render.blocks.reading.CaptionChip
import dev.taiphuong.motif.core.render.blocks.reading.ChipPadding
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WeatherHour
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.design.widget.exampleHours
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.WeatherTexts

private const val WIDEST_EXAMPLE_TEMPERATURE = "-00°"
private const val WIDEST_EXAMPLE_HIGH_AND_LOW = "▲ 00°  ▼ -00°"
private const val SMALLEST_NAME_SIZE = 10f
private const val STEP_OF_NAME_SIZE = 0.5f

internal val widestWeather = WeatherTexts(
    temperature = "000°",
    highAndLow = "▲ 000°  ▼ 000°",
    sky = "⛅",
    source = "00:00 PM · Open-Meteo.com",
    hours = List(exampleHours.size) { WeatherHour("00:00 PM", "⛅", "000°") },
    sentence = "",
)

@Composable
internal fun WeatherWidget(design: WidgetDesign, size: WidgetSize) {
    val style = LocalTextStyle.current
    val unroundedStyle = style.copy(textMotion = TextMotion.Animated)
    CompositionLocalProvider(LocalTextStyle provides if (design.weather == null) style else unroundedStyle) {
        when (size) {
            WidgetSize.SMALL -> SmallWeather(design)
            WidgetSize.WIDE -> WideWeather(design)
            WidgetSize.LARGE -> LargeWeather(design)
        }
    }
}

@Composable
private fun SmallWeather(design: WidgetDesign) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { CityName(design, BlockLook.CAPTION_PLAIN, mostLines = 2) }
            Picture(design, 44.dp, live = LiveTextName.SKY)
        }
        Temperature(design, largestSize = if (design.weather == null) 54 else 48)
        HighAndLow(design, largestSize = 13)
        Source(design, largestSize = 9)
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
            CityName(design)
            Spacer(Modifier.weight(1f))
            Temperature(design, largestSize = if (design.weather == null) 70 else 62)
            HighAndLow(design, largestSize = 14)
            Source(design, largestSize = 10)
        }
        Picture(design, 118.dp, live = LiveTextName.SKY)
    }
}

@Composable
private fun LargeWeather(design: WidgetDesign) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1f)) {
                CityName(design)
                Spacer(Modifier.height(10.dp))
                Temperature(design, largestSize = 84)
                HighAndLow(design, largestSize = 15)
                Source(design, largestSize = 11)
            }
            Picture(design, 128.dp, live = LiveTextName.SKY)
        }
        NextHours(design)
    }
}

@Composable
private fun CityName(
    design: WidgetDesign,
    look: BlockLook = design.lookOf(BlockKind.CAPTION),
    mostLines: Int = 1,
) {
    if (design.weather == null) {
        Caption(design, look)
        return
    }
    val name = design.block(BlockKind.CAPTION).value(0)
    BoxWithConstraints {
        val room = constraints.maxWidth
        val roomInChip = room - with(LocalDensity.current) { (ChipPadding * 2).roundToPx() }
        val styleOfLook = when (look) {
            BlockLook.CAPTION_CHIP -> rememberFittingName(name, BlockTextStyle.SmallBold, roomInChip)
            BlockLook.CAPTION_CAPITALS -> rememberFittingName(name.uppercase(), CapitalsStyle, room)
            else -> null
        }
        when {
            styleOfLook == null -> PlainCityName(name, design.colors.quiet, room, mostLines)
            look == BlockLook.CAPTION_CHIP -> CaptionChip(name, design.colors, styleOfLook)
            else -> BlockText(name.uppercase(), styleOfLook, design.colors.quiet)
        }
    }
}

@Composable
private fun PlainCityName(name: String, color: Color, room: Int, mostLines: Int) {
    val style = rememberFittingName(name, BlockTextStyle.Small, room, mostLines)
        ?: nameStyle(BlockTextStyle.Small, SMALLEST_NAME_SIZE)
    BlockText(name, style, color, mostLines = mostLines + 1)
}

@Composable
private fun rememberFittingName(name: String, largest: TextStyle, room: Int, mostLines: Int = 1): TextStyle? {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val styleWithFont = LocalTextStyle.current
    return remember(measurer, name, styleWithFont, room, mostLines) {
        generateSequence(largest.fontSize.value) { it - STEP_OF_NAME_SIZE }
            .takeWhile { it >= SMALLEST_NAME_SIZE }
            .map { nameStyle(largest, it) }
            .firstOrNull { measurer.fits(name, styleWithFont.merge(it), room, mostLines) }
    }
}

private fun nameStyle(largest: TextStyle, size: Float): TextStyle =
    largest.copy(fontSize = size.sp, lineHeight = 1.25.em)

private fun TextMeasurer.fits(name: String, style: TextStyle, room: Int, mostLines: Int): Boolean {
    val isEachWordWhole = name.split(' ', '-').all { measure(it, style, softWrap = false).size.width <= room }
    return isEachWordWhole && measure(name, style, constraints = Constraints(maxWidth = room)).lineCount <= mostLines
}

@Composable
private fun Temperature(design: WidgetDesign, largestSize: Int) {
    val widest = if (design.weather == null) WIDEST_EXAMPLE_TEMPERATURE else widestWeather.temperature
    BigValue(design, widest, largestSize, LiveTextName.TEMPERATURE)
}

@Composable
private fun HighAndLow(design: WidgetDesign, largestSize: Int) {
    FittingLine(
        text = design.block(BlockKind.BIG_VALUE).value(1),
        widestText = if (design.weather == null) WIDEST_EXAMPLE_HIGH_AND_LOW else widestWeather.highAndLow,
        style = TextStyle(fontSize = largestSize.sp, lineHeight = 1.14.em),
        color = design.colors.quiet,
        live = LiveTextName.HIGH_AND_LOW,
    )
}

@Composable
private fun Source(design: WidgetDesign, largestSize: Int) {
    val weather = design.weather ?: return
    FittingLine(
        text = weather.source,
        widestText = widestWeather.source,
        style = TextStyle(fontSize = largestSize.sp, lineHeight = 1.3.em),
        color = design.colors.quiet,
        live = LiveTextName.SOURCE,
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
        val hours = design.weather?.hours ?: exampleHours
        hours.forEachIndexed { number, hour -> Hour(hour, number, design) }
    }
}

@Composable
private fun Hour(hour: WeatherHour, number: Int, design: WidgetDesign) {
    Column(
        modifier = Modifier.width(58.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FittingLine(
            text = hour.hour,
            widestText = if (design.weather == null) hour.hour else widestWeather.hours[number].hour,
            style = BlockTextStyle.Small,
            color = design.colors.quietOnFill,
            live = LiveTextName.HOUR,
            isCentered = true,
            number = number,
        )
        LiveEmoji(hour.sky, 25.sp, LiveTextName.HOUR_SKY, number)
        FittingLine(
            text = hour.degrees,
            widestText = if (design.weather == null) hour.degrees else widestWeather.hours[number].degrees,
            style = BlockTextStyle.RowTitle,
            color = design.colors.textOnFill,
            live = LiveTextName.HOUR_DEGREES,
            isCentered = true,
            number = number,
        )
    }
}
