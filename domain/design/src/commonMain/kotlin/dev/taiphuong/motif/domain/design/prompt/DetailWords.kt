package dev.taiphuong.motif.domain.design.prompt

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetKind

internal val ComponentType.word: String
    get() = if (this == ComponentType.NAVIGATION) "navigation bar" else name.lowercase().replace('_', ' ')

internal val WidgetKind.word: String
    get() = when (this) {
        WidgetKind.CLOCK -> "clock"
        WidgetKind.DATE -> "date"
        WidgetKind.MONTH -> "calendar"
        WidgetKind.WEATHER -> "weather"
        WidgetKind.COUNTDOWN -> "countdown"
        WidgetKind.PROGRESS -> "year progress"
        WidgetKind.QUOTE -> "daily quote"
    }

internal val BlockKind.word: String
    get() = when (this) {
        BlockKind.HEADING -> "heading"
        BlockKind.TEXT -> "text"
        BlockKind.CAPTION -> "caption"
        BlockKind.BIG_VALUE -> "big number"
        BlockKind.TWO_SIDES -> "two sides"
        BlockKind.LINES -> "centered lines"
        BlockKind.PICTURE -> "picture"
        BlockKind.LIST -> "list"
        BlockKind.CHECKLIST -> "checklist"
        BlockKind.TABLE -> "table"
        BlockKind.TAGS -> "tags"
        BlockKind.CHAT -> "chat"
        BlockKind.BARS -> "bar chart"
        BlockKind.CURVE -> "line chart"
        BlockKind.RING -> "ring"
        BlockKind.PROGRESS -> "progress bar"
        BlockKind.PLAYER -> "player"
        BlockKind.STARS -> "star rating"
        BlockKind.BUTTON -> "button"
        BlockKind.SECOND_BUTTON -> "second button"
        BlockKind.FIELD -> "text field"
        BlockKind.SWITCH -> "switch"
        BlockKind.SLIDER -> "slider"
        BlockKind.STEPPER -> "stepper"
        BlockKind.KEYS -> "keypad"
        BlockKind.CHOICE -> "choices"
        BlockKind.CALENDAR -> "calendar"
        BlockKind.NAVIGATION -> "navigation bar"
        BlockKind.LOADER -> "loader"
    }

internal fun tokenDetail(token: String, words: String, panels: String): PromptDetail = when (token) {
    "bg" -> PromptDetail(DetailKind.BACKGROUND, "$words background")
    "surface" -> PromptDetail(DetailKind.PANELS, "$words $panels")
    "primary" -> PromptDetail(DetailKind.MAIN_COLOR, "$words main color")
    "accent" -> PromptDetail(DetailKind.SECOND_COLOR, "$words second color")
    "text" -> PromptDetail(DetailKind.TEXT_COLOR, "$words text")
    "radius" -> PromptDetail(DetailKind.CORNERS, words)
    "space" -> PromptDetail(DetailKind.SPACE, words)
    "borderWidth" -> PromptDetail(DetailKind.BORDER, words)
    "surfaceAlpha" -> PromptDetail(DetailKind.GLASS, "$words $panels")
    "blur" -> PromptDetail(DetailKind.GLASS, words)
    "font" -> PromptDetail(DetailKind.FONT, words)
    "pressEase" -> PromptDetail(DetailKind.MOTION, words)
    else -> error("Token $token is no detail.")
}
