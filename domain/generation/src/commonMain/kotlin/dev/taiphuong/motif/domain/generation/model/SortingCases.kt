package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.core.model.ComponentType

data class SortingCase(val text: String, val component: ComponentType)

val ComponentType.requestName: String
    get() = name.lowercase().replace('_', ' ')

internal val sortableTypes: List<ComponentType> = ComponentType.entries - ComponentType.SCREEN

val sortingCases: List<SortingCase> = listOf(
    SortingCase("a music player for late night radio", ComponentType.CARD),
    SortingCase("something that shows my next flight", ComponentType.CARD),
    SortingCase("a big order button for a taco truck", ComponentType.BUTTON),
    SortingCase("sign up button, neon and loud", ComponentType.BUTTON),
    SortingCase("where people type their email for a book club", ComponentType.INPUT),
    SortingCase("search field for a recipe app, pastel", ComponentType.INPUT),
    SortingCase("dark mode switch for a space game", ComponentType.TOGGLE),
    SortingCase("turn notifications on and off, minimal", ComponentType.TOGGLE),
    SortingCase("bottom bar for a fitness app", ComponentType.NAVIGATION),
    SortingCase("tabs for a fashion shop, black and white", ComponentType.NAVIGATION),
    SortingCase("my packing list for a weekend at the sea", ComponentType.LIST),
    SortingCase("rows of songs with a small cover each", ComponentType.LIST),
    SortingCase("how much I spent each month, as bars", ComponentType.CHART),
    SortingCase("weekly running distance graph, retro", ComponentType.CHART),
    SortingCase("a spinner that looks like a planet", ComponentType.LOADER),
    SortingCase("waiting animation while food is cooking", ComponentType.LOADER),
    SortingCase("pick a day for the camping trip", ComponentType.DATE_PICKER),
    SortingCase("calendar to choose my vacation start, warm colors", ComponentType.DATE_PICKER),
    SortingCase("what to show when there are no saved games yet", ComponentType.EMPTY_STATE),
    SortingCase("the screen for an empty shopping cart", ComponentType.EMPTY_STATE),
)
