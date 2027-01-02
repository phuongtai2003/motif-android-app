package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified
import dev.taiphuong.motif.core.render.blocks.Emoji
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.EXAMPLE_DAYS_LEFT
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import kotlinx.datetime.LocalDate

private const val WEEKDAYS_IN_WEEK = 7
private const val MONTHS_IN_YEAR = 12

class DayNames(val weekdays: List<String>, val months: List<String>) {
    init {
        require(weekdays.size == WEEKDAYS_IN_WEEK) { "Seven weekday names are needed, not ${weekdays.size}." }
        require(months.size == MONTHS_IN_YEAR) { "Twelve month names are needed, not ${months.size}." }
    }
}

class LiveTexts {
    internal var rootDensity: Float = 1f
    internal var scale: Float = 1f
    internal var originX: Float = 0f
    internal var originY: Float = 0f
    internal val texts = linkedMapOf<Pair<LiveTextName, Int>, LiveText>()
    internal val plates = mutableMapOf<LiveTextName, TextPlate>()

    fun all(): List<LiveText> = texts.values.map { text ->
        val plate = plates[text.name] ?: return@map text
        text.copy(plate = plate)
    }
}

internal val LocalLiveTexts = staticCompositionLocalOf<LiveTexts?> { null }

@Composable
fun HomeWidgetPage(
    recipe: Recipe,
    area: WidgetArea,
    day: LocalDate,
    liveTexts: LiveTexts?,
    modifier: Modifier = Modifier,
    daysLeft: Int = EXAMPLE_DAYS_LEFT,
    names: DayNames? = null,
    weather: WeatherTexts? = null,
) {
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    val size = area.size
    val scale = minOf(area.width.toFloat() / size.width, area.height.toFloat() / size.height)
    val rootDensity = LocalDensity.current.density
    if (liveTexts != null) {
        liveTexts.rootDensity = rootDensity
        liveTexts.scale = scale
    }
    Box(
        modifier.onGloballyPositioned { coordinates ->
            if (liveTexts != null) {
                val (x, y) = coordinates.positionInRoot()
                liveTexts.originX = x
                liveTexts.originY = y
            }
        },
    ) {
        CompositionLocalProvider(
            LocalLiveTexts provides liveTexts,
            LocalDensity provides Density(rootDensity * scale, fontScale = 1f),
        ) {
            WidgetView(
                arrangement = checkNotNull(recipe.blocks),
                tokens = tokens,
                size = size,
                area = DpSize((area.width / scale).dp, (area.height / scale).dp),
                day = day,
                daysLeft = daysLeft,
                names = names,
                weather = if (liveTexts == null) weather else weather?.let { widestWeather },
            )
        }
    }
}

@Composable
internal fun Modifier.livePlate(name: LiveTextName, color: Color, radiusDp: Float): Modifier {
    val live = LocalLiveTexts.current ?: return this
    return drawWithContent { }.onGloballyPositioned { coordinates ->
        val (x, y) = coordinates.positionInRoot()
        live.plates[name] = TextPlate(
            color = color.toArgb(),
            radius = radiusDp * live.scale,
            left = (x - live.originX) / live.rootDensity,
            top = (y - live.originY) / live.rootDensity,
            height = coordinates.size.height / live.rootDensity,
        )
    }
}

@Composable
internal fun Modifier.liveText(
    name: LiveTextName?,
    style: TextStyle,
    color: Color,
    isCentered: Boolean = false,
    isCapitals: Boolean = false,
    number: Int = 0,
): Modifier {
    val live = LocalLiveTexts.current ?: return this
    if (name == null) return this
    val baseline = remember { FloatArray(1) }
    val fontSizeAreaDp = style.fontSize.value * live.scale
    val letterSpacingAreaDp = when {
        style.letterSpacing.isUnspecified -> 0f
        style.letterSpacing.isEm -> style.letterSpacing.value * fontSizeAreaDp
        else -> style.letterSpacing.value * live.scale
    }
    return drawWithContent { }
        .onGloballyPositioned { coordinates ->
            val (x, y) = coordinates.positionInRoot()
            live.texts[name to number] = LiveText(
                name = name,
                left = (x - live.originX) / live.rootDensity,
                baseline = (y + baseline[0] - live.originY) / live.rootDensity,
                width = coordinates.size.width / live.rootDensity,
                size = fontSizeAreaDp,
                isBold = style.fontWeight == FontWeight.Bold,
                letterSpacing = letterSpacingAreaDp,
                color = color.toArgb(),
                isCentered = isCentered,
                isCapitals = isCapitals,
                plate = null,
                number = number,
            )
        }
        .layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            baseline[0] = placeable[FirstBaseline].toFloat()
            layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        }
}

@Composable
internal fun LiveEmoji(emoji: String, size: TextUnit, live: LiveTextName?, number: Int = 0) {
    val style = TextStyle(fontSize = size)
    Emoji(emoji, size, Modifier.liveText(live, style, Color.Black, isCentered = true, number = number))
}
