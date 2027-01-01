package dev.taiphuong.motif.core.render.widget

import dev.taiphuong.motif.core.render.blocks.BlocksPalette
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.arrangedRecipe
import dev.taiphuong.motif.core.render.blocks.cool
import dev.taiphuong.motif.core.render.blocks.pastel
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant

internal val sampleDay = LocalDate(2027, 5, 14)

internal fun clockAt(day: LocalDate): Clock = object : Clock {
    override fun now(): Instant = day.atTime(hour = 12, minute = 0).toInstant(TimeZone.currentSystemDefault())
}

internal fun widgetRecipe(
    kind: WidgetKind,
    lines: String,
    style: BlocksStyle,
    palette: BlocksPalette,
    vararg looks: BlockLook,
): Recipe {
    val widget = checkNotNull(readWidget(lines, kind)).copy(looks = looks.associateBy { it.kind })
    return arrangedRecipe(widget, style, palette)
}

internal val widgetSamples: Map<WidgetKind, Recipe> = mapOf(
    WidgetKind.CLOCK to widgetRecipe(
        WidgetKind.CLOCK,
        "art: 🍓\nlabel: Strawberry o'clock",
        BlocksStyle.PLAYFUL,
        pastel,
        BlockLook.PICTURE_FLOWER,
        BlockLook.BIG_VALUE_COLORED,
    ),
    WidgetKind.DATE to widgetRecipe(
        WidgetKind.DATE,
        "art: 🌿",
        BlocksStyle.EDITORIAL,
        BlocksPalette("#EFE8DC", "#FBF7EF", "#6B7A3A", "#B5653A", "#2A2418"),
        BlockLook.BIG_VALUE_FILLED,
        BlockLook.HEADING_COLORED,
    ),
    WidgetKind.MONTH to widgetRecipe(
        WidgetKind.MONTH,
        "art: 🐢\nlabel: Slow and steady",
        BlocksStyle.PLAYFUL,
        BlocksPalette("#DDF5E8", "#FFFFFF", "#0B7A75", "#FFC9A3", "#21382E"),
        BlockLook.PICTURE_FLOWER,
    ),
    WidgetKind.WEATHER to widgetRecipe(WidgetKind.WEATHER, "label: Hoi An", BlocksStyle.MINIMAL, cool),
    WidgetKind.COUNTDOWN to widgetRecipe(
        WidgetKind.COUNTDOWN,
        "art: ⛩️\nlabel: days until Japan",
        BlocksStyle.PLAYFUL,
        BlocksPalette("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
        BlockLook.PICTURE_SCENE,
        BlockLook.BIG_VALUE_COLORED,
    ),
    WidgetKind.PROGRESS to widgetRecipe(
        WidgetKind.PROGRESS,
        "art: 🚀",
        BlocksStyle.FUTURISTIC,
        BlocksPalette("#0E4467", "#195A83", "#6FD0F5", "#6C63E0", "#EFF9FF"),
        BlockLook.RING_THICK,
        BlockLook.PROGRESS_WAVE,
    ),
    WidgetKind.QUOTE to widgetRecipe(
        WidgetKind.QUOTE,
        "art: 📖\nlabel: Today's line\ntitle: Ink brings imagination alive",
        BlocksStyle.EDITORIAL,
        BlocksPalette("#3B1613", "#5A2620", "#FF8A4C", "#D93A3A", "#FFEFE2"),
        BlockLook.PICTURE_FLOWER,
        BlockLook.CAPTION_CAPITALS,
        BlockLook.HEADING_COLORED,
    ),
)

internal val cityInChip: Recipe =
    widgetRecipe(WidgetKind.WEATHER, "label: Copenhagen", BlocksStyle.PLAYFUL, warm, BlockLook.CAPTION_CHIP)
