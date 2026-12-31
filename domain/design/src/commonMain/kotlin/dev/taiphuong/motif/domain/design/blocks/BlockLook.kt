package dev.taiphuong.motif.domain.design.blocks

enum class BlockLook(val kind: BlockKind, val isLoud: Boolean = false) {
    HEADING_LARGE(BlockKind.HEADING),
    HEADING_COLORED(BlockKind.HEADING),
    HEADING_MARKER(BlockKind.HEADING, isLoud = true),

    TEXT_PLAIN(BlockKind.TEXT),
    TEXT_QUOTE(BlockKind.TEXT),

    CAPTION_PLAIN(BlockKind.CAPTION),
    CAPTION_CAPITALS(BlockKind.CAPTION),
    CAPTION_CHIP(BlockKind.CAPTION),

    BIG_VALUE_PLAIN(BlockKind.BIG_VALUE),
    BIG_VALUE_COLORED(BlockKind.BIG_VALUE),
    BIG_VALUE_FILLED(BlockKind.BIG_VALUE, isLoud = true),

    TWO_SIDES_LINE(BlockKind.TWO_SIDES),
    TWO_SIDES_FILLED(BlockKind.TWO_SIDES, isLoud = true),

    LINES_LARGE(BlockKind.LINES),
    LINES_MARKER(BlockKind.LINES, isLoud = true),

    PICTURE_CIRCLE(BlockKind.PICTURE),
    PICTURE_FLOWER(BlockKind.PICTURE),
    PICTURE_SCENE(BlockKind.PICTURE),
    PICTURE_PLAIN(BlockKind.PICTURE),

    LIST_STICKERS(BlockKind.LIST),
    LIST_LINES(BlockKind.LIST),
    LIST_CARDS(BlockKind.LIST),

    CHECKLIST_BOXES(BlockKind.CHECKLIST),
    CHECKLIST_CIRCLES(BlockKind.CHECKLIST),

    TABLE_LINES(BlockKind.TABLE),
    TABLE_HEADER(BlockKind.TABLE, isLoud = true),

    TAGS_OUTLINED(BlockKind.TAGS),
    TAGS_FILLED(BlockKind.TAGS),

    CHAT_BUBBLES(BlockKind.CHAT),
    CHAT_LINES(BlockKind.CHAT),

    BARS_SOLID(BlockKind.BARS),
    BARS_SLIM(BlockKind.BARS),
    BARS_STEPS(BlockKind.BARS, isLoud = true),

    CURVE_LINE(BlockKind.CURVE),
    CURVE_AREA(BlockKind.CURVE),
    CURVE_DOTS(BlockKind.CURVE),

    RING_THIN(BlockKind.RING),
    RING_THICK(BlockKind.RING, isLoud = true),
    RING_GAUGE(BlockKind.RING),

    PROGRESS_BAR(BlockKind.PROGRESS),
    PROGRESS_WAVE(BlockKind.PROGRESS),
    PROGRESS_STEPS(BlockKind.PROGRESS),

    PLAYER_BAR(BlockKind.PLAYER),
    PLAYER_SOUND(BlockKind.PLAYER),

    STARS_STARS(BlockKind.STARS),
    STARS_NUMBER(BlockKind.STARS),

    BUTTON_FILLED(BlockKind.BUTTON),
    BUTTON_OUTLINED(BlockKind.BUTTON),
    BUTTON_SHADOW(BlockKind.BUTTON, isLoud = true),

    SECOND_BUTTON_UNDERLINED(BlockKind.SECOND_BUTTON),
    SECOND_BUTTON_SOFT(BlockKind.SECOND_BUTTON),

    FIELD_OUTLINED(BlockKind.FIELD),
    FIELD_FILLED(BlockKind.FIELD),
    FIELD_LINE(BlockKind.FIELD),

    SWITCH_ROUND(BlockKind.SWITCH),
    SWITCH_SQUARE(BlockKind.SWITCH, isLoud = true),

    SLIDER_THUMB(BlockKind.SLIDER),
    SLIDER_BLOCK(BlockKind.SLIDER, isLoud = true),

    STEPPER_ROUND(BlockKind.STEPPER),
    STEPPER_JOINED(BlockKind.STEPPER),

    KEYS_TILES(BlockKind.KEYS),
    KEYS_OUTLINED(BlockKind.KEYS),
    KEYS_ROUND(BlockKind.KEYS),

    CHOICE_JOINED(BlockKind.CHOICE),
    CHOICE_CHIPS(BlockKind.CHOICE),
    CHOICE_ROWS(BlockKind.CHOICE),

    CALENDAR_CIRCLE(BlockKind.CALENDAR),
    CALENDAR_TILES(BlockKind.CALENDAR, isLoud = true),

    NAVIGATION_PILL(BlockKind.NAVIGATION),
    NAVIGATION_FLOATING(BlockKind.NAVIGATION),
    NAVIGATION_LINE(BlockKind.NAVIGATION),

    LOADER_RING(BlockKind.LOADER),
    LOADER_DOTS(BlockKind.LOADER),
    LOADER_WAVE(BlockKind.LOADER),
}
