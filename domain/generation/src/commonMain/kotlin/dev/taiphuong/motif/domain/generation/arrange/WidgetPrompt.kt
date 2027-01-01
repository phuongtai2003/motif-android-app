package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.rule.asOneLineWithoutQuotes

private const val PICTURE_LINE = "art: one emoji that fits the subject"

internal fun buildWidgetPrompt(request: ArrangeRequest, kind: WidgetKind, examples: List<ArrangeExample>): String =
    buildString {
        val task = "one ${kind.requestName}: ${asOneLineWithoutQuotes(request.text)}"
        appendLine("You are a designer. Design $task")
        appendLine()
        appendLine(
            "It stands on the home screen of a phone. The app itself puts ${kind.valueOfApp} into it. You write:",
        )
        appendLine("name: a short name")
        if (request.asksForColors) {
            appendLine(
                "colors: five colors #RRGGBB that fit the subject: a calm background, panels, buttons, " +
                    "a second color and texts",
            )
        }
        kind.linesOfModel.forEach { appendLine(it) }
        appendLine()
        appendLine("Write only these lines, in this order, then stop. Never write a time, a date or a number.")
        appendLine()
        examples.forEach {
            appendLine(textOf(it, request.asksForColors))
            appendLine()
        }
        appendLine("Now design $task")
    }

private val WidgetKind.valueOfApp: String
    get() = when (this) {
        WidgetKind.CLOCK -> "the time"
        WidgetKind.DATE -> "the day of today"
        WidgetKind.MONTH -> "the calendar"
        WidgetKind.WEATHER -> "the weather"
        WidgetKind.COUNTDOWN -> "the number of days"
        WidgetKind.PROGRESS -> "how much of the year is over"
        WidgetKind.QUOTE -> "one of your lines each day"
    }

private val WidgetKind.linesOfModel: List<String>
    get() = when (this) {
        WidgetKind.CLOCK, WidgetKind.MONTH -> listOf(PICTURE_LINE, "label: a small caption, two or three words")

        WidgetKind.DATE, WidgetKind.PROGRESS -> listOf(PICTURE_LINE)

        WidgetKind.WEATHER -> listOf("label: the city of the request, or a real city that fits")

        WidgetKind.COUNTDOWN -> listOf(
            PICTURE_LINE,
            "label: days to the event of the request, such as days to the fair",
        )

        WidgetKind.QUOTE -> listOf(
            PICTURE_LINE,
            "label: a small caption, two or three words",
            "title: a line to read, at most eight words   (seven of them, each new, in your own words, without names)",
        )
    }
