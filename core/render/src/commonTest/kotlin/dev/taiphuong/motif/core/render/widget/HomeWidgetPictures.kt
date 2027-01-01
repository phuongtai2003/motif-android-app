package dev.taiphuong.motif.core.render.widget

import dev.taiphuong.motif.core.render.blocks.BlocksPicture
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.WidgetArea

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

internal val homeWidgetPictures: List<BlocksPicture> = homeWidgetSamples.flatMap { (kind, recipe) ->
    homeWidgetAreas.map { (sizeName, area) ->
        BlocksPicture(
            name = "${kind.name.lowercase()}_$sizeName",
            widthDp = area.width,
            heightDp = area.height,
            density = 2f,
        ) { modifier ->
            HomeWidgetPage(recipe, area, sampleDay, liveTexts = null, modifier = modifier)
        }
    }
}
