package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignWishes

internal fun DesignWishes.withWidgetNamedIn(text: String): DesignWishes {
    val words = wordsOf(text)
    return when {
        " widget " in words -> copy(component = ComponentType.WIDGET)
        ComponentType.WIDGET.isNamedIn(text) -> this
        component == ComponentType.WIDGET -> copy(component = null, widget = null)
        else -> this
    }
}

internal fun ComponentType.isNamedIn(text: String): Boolean {
    val words = wordsOf(text)
    return this == ComponentType.SCREEN || namesOf(this).any { " $it " in words }
}

private fun wordsOf(text: String): String =
    text.lowercase().map { if (it.isLetter()) it else ' ' }.joinToString("")
        .split(' ').filter { it.isNotEmpty() }
        .joinToString(" ", prefix = " ", postfix = " ")

private fun namesOf(type: ComponentType): List<String> = when (type) {
    ComponentType.SCREEN -> emptyList()
    ComponentType.WIDGET -> listOf("widget", "widgets", "home screen")
    ComponentType.CARD -> listOf("card")
    ComponentType.BUTTON -> listOf("button")
    ComponentType.INPUT -> listOf("input", "field", "search", "box", "type")
    ComponentType.TOGGLE -> listOf("toggle", "switch", "checkbox", "on and off", "on or off", "on off")
    ComponentType.NAVIGATION -> listOf("navigation", "nav", "bar", "tab", "tabs")
    ComponentType.LIST -> listOf("list", "checklist", "rows")
    ComponentType.CHART -> listOf("chart", "graph", "bars", "diagram", "plot", "curve")
    ComponentType.LOADER -> listOf("loader", "loading", "spinner", "waiting", "progress", "animation")
    ComponentType.DATE_PICKER -> listOf("calendar", "date", "day")
    ComponentType.EMPTY_STATE -> listOf("empty", "nothing", "no")
}
