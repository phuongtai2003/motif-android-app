package dev.taiphuong.motif.core.render

import dev.taiphuong.motif.core.render.blocks.BlocksPicture
import dev.taiphuong.motif.core.render.blocks.sampleRecipes
import dev.taiphuong.motif.domain.widget.model.WidgetArea

private val areas = listOf(
    "wide" to WidgetArea(406, 225),
    "small" to WidgetArea(195, 225),
    "large" to WidgetArea(406, 462),
)

private val samples = listOf(
    "screen" to sampleRecipes.first { it.title == "Night Train" },
    "component" to sampleRecipes.first { it.title == "Biscuit Alert" },
)

internal val designOfTheDayPictures: List<BlocksPicture> = samples.flatMap { (sampleName, recipe) ->
    areas.map { (sizeName, area) ->
        BlocksPicture("${sampleName}_$sizeName", area.width, area.height, density = 2f) { modifier ->
            DesignOfTheDayPage(recipe, area, modifier)
        }
    }
}
