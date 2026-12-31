package dev.taiphuong.motif.domain.design.blocks

internal fun Block.sentence(look: BlockLook): String = when (look) {
    BlockLook.HEADING_LARGE -> "a large bold heading ${quoted(0)}"

    BlockLook.HEADING_COLORED -> "a large bold {primary} heading ${quoted(0)}"

    BlockLook.HEADING_MARKER -> "a large bold heading ${quoted(0)} on a {primary} marker"

    BlockLook.TEXT_PLAIN -> "the text ${quoted(0)}"

    BlockLook.TEXT_QUOTE -> "the text ${quoted(0)} beside a vertical {accent} line"

    BlockLook.CAPTION_PLAIN -> "a small caption ${quoted(0)}"

    BlockLook.CAPTION_CAPITALS -> "a small caption ${quoted(0)} in spaced capitals"

    BlockLook.CAPTION_CHIP -> "a small caption ${quoted(0)} in a {accent} pill"

    BlockLook.BIG_VALUE_PLAIN -> "a huge ${quoted(0)}${withCaption()}"

    BlockLook.BIG_VALUE_COLORED -> "a huge {primary} ${quoted(0)}${withCaption()}"

    BlockLook.BIG_VALUE_FILLED -> "a huge ${quoted(0)} on a {primary} block${withCaption()}"

    BlockLook.TWO_SIDES_LINE ->
        "${quoted(0)} with ${quoted(1)} against ${quoted(2)} with ${quoted(3)}, " +
            "both numbers huge, with a line between them"

    BlockLook.TWO_SIDES_FILLED ->
        "${quoted(0)} with ${quoted(1)} on a {primary} block against ${quoted(2)} with ${quoted(3)} " +
            "on a {accent} block, both numbers huge"

    BlockLook.LINES_LARGE -> "three centered lines ${allQuoted()}, the second one larger and {primary}"

    BlockLook.LINES_MARKER -> "three centered lines ${allQuoted()}, the second one on a {primary} marker"

    BlockLook.PICTURE_CIRCLE -> "a large drawn ${value(0)} on a {accent} circle"

    BlockLook.PICTURE_FLOWER -> "a large drawn ${value(0)} on a {accent} flower shape"

    BlockLook.PICTURE_SCENE -> "a large drawn ${value(0)} on a wide picture that fades from {primary} to {accent}"

    BlockLook.PICTURE_PLAIN -> "a large drawn ${value(0)}"

    BlockLook.LIST_STICKERS ->
        "a list with ${rowCount()}, each with a small picture on a {accent} shape, " +
            "a title, a detail and a value: ${quotedRows()}"

    BlockLook.LIST_LINES ->
        "a list with ${rowCount()} and thin lines between them, each with a small picture, " +
            "a title, a detail and a value: ${quotedRows()}"

    BlockLook.LIST_CARDS ->
        "a list with ${rowCount()}, each on a card of its own in the panel color with a small picture, " +
            "a title, a detail and a value: ${quotedRows()}"

    BlockLook.CHECKLIST_BOXES -> "a checklist with {primary} boxes: ${thingsToDo()}"

    BlockLook.CHECKLIST_CIRCLES ->
        "a checklist with round {primary} marks, done things crossed out: ${thingsToDo()}"

    BlockLook.TABLE_LINES -> tableWithLines()

    BlockLook.TABLE_HEADER ->
        if (hasHeaderRow) "a table with a {primary} header row: ${quotedRows()}" else tableWithLines()

    BlockLook.TAGS_OUTLINED -> "outlined tags ${allQuoted()}"

    BlockLook.TAGS_FILLED -> "tags ${allQuoted()} filled with {accent}"

    BlockLook.CHAT_BUBBLES ->
        "chat bubbles, mine on the right in {primary}, theirs on the left in the panel color: ${messages()}"

    BlockLook.CHAT_LINES ->
        "chat messages with a colored line beside each, mine on the right in {primary}, " +
            "theirs on the left in {accent}: ${messages()}"

    BlockLook.BARS_SOLID -> "a bar chart with ${numberCount()} {accent} bars, the highest one {primary}"

    BlockLook.BARS_SLIM -> "a bar chart with ${numberCount()} slim round {primary} bars"

    BlockLook.BARS_STEPS -> "a bar chart with ${numberCount()} {primary} bars that touch each other"

    BlockLook.CURVE_LINE -> "a smooth {primary} curve through ${numberCount()} values"

    BlockLook.CURVE_AREA ->
        "a smooth {primary} curve through ${numberCount()} values, filled down to the ground with {accent}"

    BlockLook.CURVE_DOTS -> "${numberCount()} {primary} dots joined by a thin line"

    BlockLook.RING_THIN -> "a thin {primary} ring at ${value(0)}%${withCaption()}"

    BlockLook.RING_THICK -> "a thick {primary} ring at ${value(0)}%${withCaption()}"

    BlockLook.RING_GAUGE -> "a half-round {primary} gauge at ${value(0)}%${withCaption()}"

    BlockLook.PROGRESS_BAR -> "a {primary} progress bar at ${value(0)}%${withEnds()}"

    BlockLook.PROGRESS_WAVE -> "a wavy {primary} progress line at ${value(0)}%${withEnds()}"

    BlockLook.PROGRESS_STEPS -> "a progress bar of 8 {primary} pieces at ${value(0)}%${withEnds()}"

    BlockLook.PLAYER_BAR ->
        "a player with a round {primary} play button and a progress bar at ${value(0)}%${withEnds()}"

    BlockLook.PLAYER_SOUND ->
        "a player with a round {primary} play button and a sound wave at ${value(0)}%${withEnds()}"

    BlockLook.STARS_STARS -> "a rating of ${value(0)} out of 5 {primary} stars"

    BlockLook.STARS_NUMBER -> "a large ${quoted(0)} beside a rating with 5 {primary} stars"

    BlockLook.BUTTON_FILLED -> "a large {primary} button ${quoted(0)}"

    BlockLook.BUTTON_OUTLINED -> "a large button ${quoted(0)} with only an outline"

    BlockLook.BUTTON_SHADOW -> "a large {primary} button ${quoted(0)} with a hard shadow"

    BlockLook.SECOND_BUTTON_UNDERLINED -> "an underlined text button ${quoted(0)}"

    BlockLook.SECOND_BUTTON_SOFT -> "a second button ${quoted(0)} in the panel color"

    BlockLook.FIELD_OUTLINED -> "an outlined text field with the hint ${quoted(0)}"

    BlockLook.FIELD_FILLED -> "a text field in the panel color with the hint ${quoted(0)}"

    BlockLook.FIELD_LINE -> "a text field with only a line below and the hint ${quoted(0)}"

    BlockLook.SWITCH_ROUND -> "the setting ${quoted(0)} with a round {primary} switch that is ${value(1)}"

    BlockLook.SWITCH_SQUARE -> "the setting ${quoted(0)} with a square {primary} switch that is ${value(1)}"

    BlockLook.SLIDER_THUMB -> "a {primary} slider ${quoted(0)} at ${value(1)}%"

    BlockLook.SLIDER_BLOCK -> "a thick {primary} slider ${quoted(0)} without a thumb at ${value(1)}%"

    BlockLook.STEPPER_ROUND ->
        "a stepper ${quoted(0)} at ${value(1)} with round {primary} minus and plus buttons"

    BlockLook.STEPPER_JOINED ->
        "a stepper ${quoted(0)} at ${value(1)} with minus and plus joined in one outlined field"

    BlockLook.KEYS_TILES -> "a grid of ${rowCount()} of large keys in the panel color: ${quotedRows()}"

    BlockLook.KEYS_OUTLINED -> "a grid of ${rowCount()} of large outlined keys: ${quotedRows()}"

    BlockLook.KEYS_ROUND -> "a grid of ${rowCount()} of round {accent} keys: ${quotedRows()}"

    BlockLook.CHOICE_JOINED ->
        "joined buttons ${allQuoted()} in the panel color, the first one picked in {primary}"

    BlockLook.CHOICE_CHIPS -> "chips ${allQuoted()} in the panel color, the first one picked in {primary}"

    BlockLook.CHOICE_ROWS -> "rows to pick one from, ${allQuoted()}, each with a round {primary} mark"

    BlockLook.CALENDAR_CIRCLE -> "a calendar of ${quoted(0)} with day ${value(1)} picked on a {primary} circle"

    BlockLook.CALENDAR_TILES ->
        "a calendar of ${quoted(0)} with a small tile in the panel color for each day " +
            "and day ${value(1)} picked in {primary}"

    BlockLook.NAVIGATION_PILL ->
        "a navigation bar in the panel color with ${allQuoted()}, the first one picked on a {primary} pill"

    BlockLook.NAVIGATION_FLOATING ->
        "a floating round navigation bar in the panel color with ${allQuoted()}, the first one picked in {primary}"

    BlockLook.NAVIGATION_LINE ->
        "a navigation bar with ${allQuoted()}, the first one picked with a {primary} line above it"

    BlockLook.LOADER_RING -> "a turning {primary} ring above the text ${quoted(0)}"

    BlockLook.LOADER_DOTS -> "three jumping {primary} dots above the text ${quoted(0)}"

    BlockLook.LOADER_WAVE -> "a wavy {primary} line that keeps moving above the text ${quoted(0)}"
}

private val quoteMarks = Regex("[“”]")

internal fun quote(text: String): String = "“${text.replace(quoteMarks, "'")}”"

private fun Block.quoted(index: Int): String = quote(value(index))

private fun Block.allQuoted(): String = lines.first().joinToString(transform = ::quote)

private fun Block.quotedRows(): String = lines.joinToString("; ") { row ->
    quote(row.filter { it.isNotEmpty() }.joinToString())
}

private fun Block.tableWithLines(): String = "a table with lines between the rows: ${quotedRows()}"

private fun Block.thingsToDo(): String = lines.joinToString("; ") { (thing, state) ->
    if (state == "done") "${quote(thing)} (done)" else quote(thing)
}

private fun Block.messages(): String = lines.joinToString("; ") { (writer, message) ->
    if (writer == "me") "mine ${quote(message)}" else "theirs ${quote(message)}"
}

private fun Block.withCaption(): String = if (value(1).isEmpty()) "" else " with the caption ${quoted(1)}"

private fun Block.withEnds(): String {
    val ends = listOf(value(1), value(2)).filter { it.isNotEmpty() }
    return if (ends.isEmpty()) "" else ends.joinToString(" and ", prefix = " with ", transform = ::quote)
}

private fun Block.rowCount(): String = if (lines.size == 1) "1 row" else "${lines.size} rows"

private fun Block.numberCount(): Int = lines.first().size
