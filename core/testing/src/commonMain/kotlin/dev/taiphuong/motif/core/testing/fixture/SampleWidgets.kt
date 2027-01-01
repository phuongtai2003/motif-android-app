package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlin.time.Clock
import kotlin.time.Instant

val sampleClock: Clock = object : Clock {
    override fun now(): Instant = Instant.parse("2027-05-14T12:00:00Z")
}

val strawberryClock: Recipe = widgetOf(
    kind = WidgetKind.CLOCK,
    title = "Strawberry O'Clock",
    lines = "art: 🍓\nlabel: Strawberry o'clock",
    colors = listOf("#FBEFF5", "#FFFFFF", "#6F5FA8", "#F7B7C8", "#33293F"),
    tags = listOf("playful", "pastel"),
    BlockLook.PICTURE_FLOWER,
    BlockLook.BIG_VALUE_COLORED,
)

val slowMonth: Recipe = widgetOf(
    kind = WidgetKind.MONTH,
    title = "Slow Month",
    lines = "art: 🐢\nlabel: Slow and steady",
    colors = listOf("#DDF5E8", "#FFFFFF", "#0B7A75", "#FFC9A3", "#21382E"),
    tags = listOf("playful", "earthy"),
    BlockLook.PICTURE_FLOWER,
)

val sampleWidgets: List<Recipe> = listOf(
    strawberryClock,
    widgetOf(
        kind = WidgetKind.WEATHER,
        title = "Lagoon Weather",
        lines = "label: Hoi An",
        colors = listOf("#DDF3F1", "#FFFFFF", "#2F8F8B", "#5B7FF0", "#0C2B2A"),
        tags = listOf("minimal", "cool"),
    ),
    slowMonth,
    widgetOf(
        kind = WidgetKind.COUNTDOWN,
        title = "Red Gate",
        lines = "art: ⛩️\nlabel: days until Japan",
        colors = listOf("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
        tags = listOf("playful", "warm"),
        BlockLook.BIG_VALUE_COLORED,
    ),
    widgetOf(
        kind = WidgetKind.PROGRESS,
        title = "Launch Year",
        lines = "art: 🚀",
        colors = listOf("#0E4467", "#195A83", "#6FD0F5", "#6C63E0", "#EFF9FF"),
        tags = listOf("futuristic", "cool"),
        BlockLook.PROGRESS_WAVE,
    ),
    widgetOf(
        kind = WidgetKind.QUOTE,
        title = "Ember Pages",
        lines = "art: 📖\nlabel: Today's line\ntitle: Ink brings imagination alive",
        colors = listOf("#3B1613", "#5A2620", "#FF8A4C", "#D93A3A", "#FFEFE2"),
        tags = listOf("editorial", "warm"),
        BlockLook.PICTURE_FLOWER,
        BlockLook.HEADING_COLORED,
    ),
)

private fun widgetOf(
    kind: WidgetKind,
    title: String,
    lines: String,
    colors: List<String>,
    tags: List<String>,
    vararg looks: BlockLook,
): Recipe {
    val blocks = checkNotNull(readWidget(lines, kind)) { "$title lacks a block." }
    return Recipe(
        template = ARRANGED_TEMPLATE,
        title = title,
        slots = emptyMap(),
        tokens = defaultTokens + listOf(
            "bg",
            "surface",
            "primary",
            "accent",
            "text",
        ).zip(colors.map(TokenValue::Color)),
        tags = tags,
        blocks = blocks.copy(looks = looks.associateBy { it.kind }),
    )
}
