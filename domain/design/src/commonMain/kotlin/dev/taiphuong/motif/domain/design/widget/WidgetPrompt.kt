package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.quote
import dev.taiphuong.motif.domain.design.blocks.sentence
import kotlinx.datetime.LocalDate

private val exampleDay = LocalDate(2027, 5, 14)

private val looksWithCorners = setOf(
    BlockLook.HEADING_MARKER,
    BlockLook.BIG_VALUE_FILLED,
    BlockLook.PICTURE_SCENE,
    BlockLook.PROGRESS_BAR,
    BlockLook.PROGRESS_STEPS,
    BlockLook.CALENDAR_TILES,
)

private val looksWithBorder = setOf(
    BlockLook.BIG_VALUE_FILLED,
    BlockLook.PICTURE_CIRCLE,
    BlockLook.PICTURE_SCENE,
)

internal fun BlockArrangement.widgetPrompt(title: String): String {
    val kind = checkNotNull(widget)
    val looks = kinds.map { lookOf(it) }
    return listOfNotNull(
        "Design a home screen widget ${quote(title)}, ${kind.meaning}, on a {bg} background, " +
            "with {text} text in {font}.",
        "It shows ${partsAt(exampleDay)}.",
        kind.exampleSentence,
        panelSentence(kind, looks),
        "It has {space}.",
        shapesSentence(
            hasCorners = kind == WidgetKind.WEATHER || looks.any { it in looksWithCorners },
            hasBorder = kind == WidgetKind.WEATHER || looks.any { it in looksWithBorder },
        ),
        "The widget itself is {surfaceAlpha}, with {blur} behind it. " +
            "Where it is see-through, a large {accent} circle and a large {primary} circle lie behind it.",
    ).joinToString(" ")
}

private fun BlockArrangement.partsAt(day: LocalDate): String {
    val parts = blocksAt(day).map { it.sentence(lookOf(it.kind)) }
    return "${parts.dropLast(1).joinToString()} and ${parts.last()}"
}

private fun panelSentence(kind: WidgetKind, looks: List<BlockLook>): String? = when {
    kind == WidgetKind.WEATHER -> {
        val (hour, sky, degrees) = exampleHours.first()
        "Its largest size has a {surface} panel with the next four times, " +
            "such as ${quote(hour)}, $sky and ${quote(degrees)}."
    }

    BlockLook.CALENDAR_TILES in looks -> "The panel color is {surface}."

    else -> null
}

private fun shapesSentence(hasCorners: Boolean, hasBorder: Boolean): String? {
    val shapes = listOfNotNull("{radius}".takeIf { hasCorners }, "{borderWidth}".takeIf { hasBorder })
    return if (shapes.isEmpty()) null else "Its shapes have ${shapes.joinToString(" and ")}."
}

private val WidgetKind.meaning: String
    get() = when (this) {
        WidgetKind.CLOCK -> "a clock"
        WidgetKind.DATE -> "today's date"
        WidgetKind.MONTH -> "a calendar of the month"
        WidgetKind.WEATHER -> "the weather of a city"
        WidgetKind.COUNTDOWN -> "a countdown to a day"
        WidgetKind.PROGRESS -> "the progress of the year"
        WidgetKind.QUOTE -> "a new line to read each day"
    }

private val WidgetKind.exampleSentence: String
    get() = when (this) {
        WidgetKind.CLOCK -> "The time is an example: the widget always shows the current one."
        WidgetKind.DATE -> "The date is an example: the widget always shows today."
        WidgetKind.MONTH -> "The month is an example: the widget always shows the current one, with today picked."
        WidgetKind.WEATHER -> "The weather is an example: the widget shows the forecast of now."
        WidgetKind.COUNTDOWN -> "The number is an example: the widget counts down each day."
        WidgetKind.PROGRESS -> "The numbers are examples: the widget counts on each day."
        WidgetKind.QUOTE -> "The line is an example: each day brings another one."
    }

internal fun WidgetKind.sizesPrompt(): String = "Show it in three sizes: 4 by 2 cells " + when (this) {
    WidgetKind.CLOCK, WidgetKind.COUNTDOWN, WidgetKind.QUOTE ->
        "with the words on the left and the picture on the right, 2 by 2 with a small picture in the top corner, " +
            "and 4 by 4 with everything larger and the picture on top."

    WidgetKind.WEATHER ->
        "with the words on the left and the picture on the right, 2 by 2 with a small picture in the top corner, " +
            "and 4 by 4 with the picture on the right and the panel with the next four times below."

    WidgetKind.DATE ->
        "with the day on the left and the rest beside it, 2 by 2 with a small picture in the bottom corner, " +
            "and 4 by 4 with the picture on top."

    WidgetKind.MONTH ->
        "with today's weekday and day beside the calendar, 2 by 2 with only the calendar, " +
            "and 4 by 4 with the picture and the caption above the calendar."

    WidgetKind.PROGRESS ->
        "with the percent, the picture and the progress bar, 2 by 2 with only the ring, " +
            "and 4 by 4 with the ring above the progress bar."
}
