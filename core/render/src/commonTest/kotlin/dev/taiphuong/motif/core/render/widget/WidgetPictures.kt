package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.core.render.blocks.BlocksPicture
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.cool
import dev.taiphuong.motif.core.render.blocks.midnight
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlinx.datetime.LocalDate

private val marketDate = widgetRecipe(
    WidgetKind.DATE,
    "art: 🍋",
    BlocksStyle.BRUTALIST,
    warm,
    BlockLook.HEADING_MARKER,
    BlockLook.CAPTION_CHIP,
    BlockLook.BIG_VALUE_FILLED,
    BlockLook.PICTURE_SCENE,
)

private val nightMonth = widgetRecipe(
    WidgetKind.MONTH,
    "art: 🌙\nlabel: Until the moon is full",
    BlocksStyle.RETRO,
    midnight,
    BlockLook.CALENDAR_TILES,
    BlockLook.CAPTION_CAPITALS,
)

private val longQuote = widgetRecipe(
    WidgetKind.QUOTE,
    "art: 💪\nlabel: Fuel your will\ntitle: Push past limits to unlock new power at dawn.",
    BlocksStyle.PLAYFUL_WITH_BORDER,
    cool,
    BlockLook.HEADING_MARKER,
    BlockLook.CAPTION_CHIP,
    BlockLook.PICTURE_SCENE,
)

private val glassWeather = widgetRecipe(WidgetKind.WEATHER, "label: Da Lat", BlocksStyle.GLASS, midnight)

internal val widgetPictures: List<BlocksPicture> =
    widgetSamples.map { (kind, recipe) -> threeSizes("kind_${kind.name.lowercase()}", recipe) } +
        listOf(
            threeSizes("style_brutalist", marketDate),
            threeSizes("style_retro", nightMonth, LocalDate(2026, 8, 31)),
            threeSizes("style_playful", longQuote),
            threeSizes("style_glass", glassWeather),
            threeSizes("second_of_january", widgetSamples.getValue(WidgetKind.PROGRESS), LocalDate(2027, 1, 2)),
            widgetPicture("phone", widthDp = 412, heightDp = 915) { modifier ->
                DesignView(widgetSamples.getValue(WidgetKind.CLOCK), highlightedToken = null, modifier.fillMaxSize())
            },
            widgetPicture("grid_cell", widthDp = 180, heightDp = 225) { modifier ->
                DesignPreview(widgetSamples.getValue(WidgetKind.CLOCK), modifier)
            },
        )

private fun threeSizes(name: String, recipe: Recipe, day: LocalDate = sampleDay): BlocksPicture =
    widgetPicture(name, widthDp = 714, heightDp = 358, day) { modifier ->
        DesignView(recipe, highlightedToken = null, modifier.fillMaxSize())
    }

private fun widgetPicture(
    name: String,
    widthDp: Int,
    heightDp: Int,
    day: LocalDate = sampleDay,
    content: @Composable (Modifier) -> Unit,
) = BlocksPicture(name, widthDp, heightDp, density = 2f) { modifier ->
    CompositionLocalProvider(LocalClock provides clockAt(day)) { content(modifier) }
}
