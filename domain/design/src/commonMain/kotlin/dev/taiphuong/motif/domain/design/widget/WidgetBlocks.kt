package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month

data class WeatherHour(val hour: String, val sky: String, val degrees: String)

val exampleHours: List<WeatherHour> = listOf(
    WeatherHour("12:00", "⛅", "30°"),
    WeatherHour("15:00", "🌧️", "29°"),
    WeatherHour("18:00", "🌧️", "26°"),
    WeatherHour("21:00", "🌙", "25°"),
)

const val EXAMPLE_DAYS_LEFT = 12

val LocalDate.weekday: String get() = dayOfWeek.name.asWord()

fun BlockArrangement.blocksAt(day: LocalDate, daysLeft: Int = EXAMPLE_DAYS_LEFT): List<Block> =
    rows.flatMap { it.blocks }.map { it.withLineOf(day) } + checkNotNull(widget).blocksFilledAt(day, daysLeft)

fun BlockArrangement.withCaption(text: String): BlockArrangement = copy(
    rows = rows.map { row ->
        row.copy(
            blocks = row.blocks.map { block ->
                if (block.kind == BlockKind.CAPTION) Block(BlockKind.CAPTION, listOf(listOf(text))) else block
            },
        )
    },
)

private fun Block.withLineOf(day: LocalDate): Block =
    copy(lines = listOf(lines[day.toEpochDays().mod(lines.size)]))

private fun WidgetKind.blocksFilledAt(day: LocalDate, daysLeft: Int): List<Block> = when (this) {
    WidgetKind.CLOCK -> listOf(block(BlockKind.BIG_VALUE, "9:41"))

    WidgetKind.DATE -> listOf(
        block(BlockKind.HEADING, day.weekday),
        block(BlockKind.CAPTION, day.month.name.asWord()),
        block(BlockKind.BIG_VALUE, "${day.day}"),
    )

    WidgetKind.MONTH -> listOf(block(BlockKind.CALENDAR, day.month.name.asWord(), "${day.day}", "${day.year}"))

    WidgetKind.WEATHER -> listOf(
        block(BlockKind.BIG_VALUE, "28°", "▲ 31°  ▼ 24°"),
        block(BlockKind.PICTURE, "⛅"),
    )

    WidgetKind.COUNTDOWN -> listOf(block(BlockKind.BIG_VALUE, "$daysLeft"))

    WidgetKind.PROGRESS -> progressOfYearAt(day)

    WidgetKind.QUOTE -> emptyList()
}

private fun progressOfYearAt(day: LocalDate): List<Block> {
    val daysInYear = LocalDate(day.year, Month.DECEMBER, 31).dayOfYear
    val percent = "${day.dayOfYear * 100 / daysInYear}"
    val daysLeft = daysInYear - day.dayOfYear
    val textOfDaysLeft = if (daysLeft == 1) "1 day left" else "$daysLeft days left"
    return listOf(
        block(BlockKind.RING, percent, "of ${day.year}"),
        block(BlockKind.PROGRESS, percent, "Day ${day.dayOfYear}", textOfDaysLeft),
    )
}

private fun block(kind: BlockKind, vararg values: String) = Block(kind, listOf(values.toList()))

private fun String.asWord(): String = lowercase().replaceFirstChar(Char::uppercase)
