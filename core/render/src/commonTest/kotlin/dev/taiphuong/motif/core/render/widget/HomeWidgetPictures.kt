package dev.taiphuong.motif.core.render.widget

import dev.taiphuong.motif.core.render.blocks.BlocksPicture
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.cool
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.hottestWeather
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.rule.weatherWithoutForecast

private val homeWidgetAreas = listOf(
    "wide" to WidgetArea(406, 225),
    "small" to WidgetArea(195, 225),
    "large" to WidgetArea(406, 462),
)

private val monoMarkerDate: Recipe = widgetRecipe(
    WidgetKind.DATE,
    "art: 🍋",
    BlocksStyle.RETRO,
    warm,
    BlockLook.HEADING_MARKER,
    BlockLook.CAPTION_CHIP,
    BlockLook.BIG_VALUE_FILLED,
    BlockLook.PICTURE_SCENE,
)

private val homeWidgetSamples: List<Pair<WidgetKind, Recipe>> = listOf(
    WidgetKind.CLOCK to widgetSamples.getValue(WidgetKind.CLOCK),
    WidgetKind.DATE to monoMarkerDate,
    WidgetKind.MONTH to widgetSamples.getValue(WidgetKind.MONTH),
    WidgetKind.COUNTDOWN to widgetSamples.getValue(WidgetKind.COUNTDOWN),
    WidgetKind.PROGRESS to widgetSamples.getValue(WidgetKind.PROGRESS),
    WidgetKind.QUOTE to widgetSamples.getValue(WidgetKind.QUOTE),
)

private val hotCityInChip: Recipe = widgetRecipe(
    WidgetKind.WEATHER,
    "label: Thành phố Hồ Chí Minh",
    BlocksStyle.RETRO,
    cool,
    BlockLook.CAPTION_CHIP,
)

private val cityInCapitalsWithoutForecast: Recipe = widgetRecipe(
    WidgetKind.WEATHER,
    "label: Copenhagen",
    BlocksStyle.PLAYFUL,
    warm,
    BlockLook.CAPTION_CAPITALS,
    BlockLook.BIG_VALUE_COLORED,
)

internal val homeWidgetPictures: List<BlocksPicture> =
    homeWidgetSamples.flatMap { (kind, recipe) -> picturesOf(kind.name.lowercase(), recipe) } +
        picturesOf("weather_hot", hotCityInChip, hottestWeather) +
        picturesOf("weather_unknown", cityInCapitalsWithoutForecast, weatherWithoutForecast(copenhagen.name))

private fun picturesOf(name: String, recipe: Recipe, weather: WeatherTexts? = null): List<BlocksPicture> =
    homeWidgetAreas.map { (sizeName, area) ->
        BlocksPicture(
            name = "${name}_$sizeName",
            widthDp = area.width,
            heightDp = area.height,
            density = 2f,
        ) { modifier ->
            HomeWidgetPage(recipe, area, sampleDay, liveTexts = null, modifier = modifier, weather = weather)
        }
    }
