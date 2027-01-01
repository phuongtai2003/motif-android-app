package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.model.requestName

internal const val MOST_STYLES = 2
internal const val OTHER_WIDGET = "other widget"

private val whitespace = Regex("\\s+")

internal val toneHints = mapOf(
    "warm" to "red, orange, yellow",
    "cool" to "blue, ice",
    "earthy" to "brown, green",
    "pastel" to "soft, light colors",
    "neon" to "glowing colors",
    "mono" to "black and white",
    "midnight" to "dark, night",
)

private val sortingExamples = """
    Request: "rows of recipes, retro"
    {"component":"list","theme":"food","styles":["retro"],"tone":"none"}
    Request: "a switch in soft pink"
    {"component":"toggle","theme":"none","styles":["none"],"tone":"pastel"}
    Request: "minimal calendar to plan my week"
    {"component":"date picker","theme":"planning","styles":["minimal"],"tone":"none"}
    Request: "remote control for the TV, neon"
    {"component":"screen","theme":"none","styles":["none"],"tone":"neon"}
    Request: "something about hiking"
    {"component":"none","theme":"nature","styles":["none"],"tone":"none"}
""".trimIndent()

private val widgetExamples = """
    Request: "my unread mail as a widget"
    {"component":"other widget","theme":"none","styles":["none"],"tone":"none"}
    Request: "widget with a daily thought about cooking, retro"
    {"component":"quote widget","theme":"food","styles":["retro"],"tone":"none"}
""".trimIndent()

internal data class WishChoices(val themes: List<String>, val styles: List<String>, val tones: List<String>)

internal fun buildSortingPrompt(text: String, choices: WishChoices): String = buildString {
    val types = typesKnownToModels.map { withHint(it.requestName, hintOf(it)) }
    val namesWidget = ComponentType.WIDGET.isNamedIn(text)
    val widgets = WidgetKind.entries.map { withHint(it.requestName, hintOf(it)) } +
        withHint(OTHER_WIDGET, "any other thing, such as a battery, steps, music, a photo or money")
    val components = (if (namesWidget) types + widgets else types).joinToString()
    val tones = choices.tones.joinToString { withHint(it, toneHints[it]) }
    appendLine("Sort a request for a UI design. Write down only what the request says. Never guess.")
    appendLine("component: $components.")
    appendLine("theme, what it is about: ${choices.themes.joinToString()}.")
    appendLine(
        "styles, at most $MOST_STYLES, only when the request names a look: ${choices.styles.joinToString()}.",
    )
    appendLine("tone, only when the request names colors or a time of day: $tones.")
    appendLine("Everything that the request does not say is \"none\". That is also so for the component.")
    appendLine("Reply with one line of minified JSON and nothing else.")
    appendLine("Examples:")
    appendLine(sortingExamples)
    if (namesWidget) appendLine(widgetExamples)
    append("Request: \"${asOneLineWithoutQuotes(text)}\"")
}

fun asOneLineWithoutQuotes(text: String): String =
    text.trim().replace(whitespace, " ").replace('"', '\'')

internal fun withHint(name: String, hint: String?): String = if (hint == null) name else "$name ($hint)"

private fun hintOf(kind: WidgetKind): String = when (kind) {
    WidgetKind.CLOCK -> "the time"
    WidgetKind.DATE -> "which day is today"
    WidgetKind.MONTH -> "the days of the month"
    WidgetKind.WEATHER -> "the weather of a city, such as sun, rain or temperature"
    WidgetKind.COUNTDOWN -> "days until something"
    WidgetKind.PROGRESS -> "how much of the year is over"
    WidgetKind.QUOTE -> "a line to read each day, such as a saying or some motivation"
}

private fun hintOf(component: ComponentType): String? = when (component) {
    ComponentType.SCREEN ->
        "a whole page with several parts, such as a login, a game, a calculator, a vote, a menu, " +
            "a control panel or a chat"

    ComponentType.WIDGET -> null

    ComponentType.CARD -> "one small card with a few details, such as a song, a flight or the weather"

    ComponentType.BUTTON -> "one button alone"

    ComponentType.INPUT -> "a text or search field"

    ComponentType.TOGGLE -> "an on and off switch"

    ComponentType.NAVIGATION -> "a bar or tabs"

    ComponentType.LIST -> "only rows, nothing else"

    ComponentType.CHART -> null

    ComponentType.LOADER -> "a waiting animation"

    ComponentType.DATE_PICKER -> "chooses a day"

    ComponentType.EMPTY_STATE -> "a screen without content"
}
