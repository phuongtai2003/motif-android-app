package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.widget.WidgetKind

data class SortingCase(val text: String, val component: ComponentType, val widget: WidgetKind? = null)

val ComponentType.requestName: String
    get() = name.lowercase().replace('_', ' ')

val WidgetKind.requestName: String
    get() = if (this == WidgetKind.MONTH) "calendar widget" else "${name.lowercase()} widget"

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
    SortingCase("a clock widget in pastel pink", ComponentType.WIDGET, WidgetKind.CLOCK),
    SortingCase("a widget with the time for night owls, dark", ComponentType.WIDGET, WidgetKind.CLOCK),
    SortingCase("clock for my home screen, retro", ComponentType.WIDGET, WidgetKind.CLOCK),
    SortingCase("date widget with a cat", ComponentType.WIDGET, WidgetKind.DATE),
    SortingCase("a widget that shows what day it is today, minimal", ComponentType.WIDGET, WidgetKind.DATE),
    SortingCase("today's date for my home screen in warm colors", ComponentType.WIDGET, WidgetKind.DATE),
    SortingCase("a month calendar widget for my garden", ComponentType.WIDGET, WidgetKind.MONTH),
    SortingCase("widget with the whole month, playful", ComponentType.WIDGET, WidgetKind.MONTH),
    SortingCase("calendar widget in black and white", ComponentType.WIDGET, WidgetKind.MONTH),
    SortingCase("weather widget for Lisbon", ComponentType.WIDGET, WidgetKind.WEATHER),
    SortingCase("a widget that tells me if I need an umbrella", ComponentType.WIDGET, WidgetKind.WEATHER),
    SortingCase("the temperature in Oslo as a widget, glass", ComponentType.WIDGET, WidgetKind.WEATHER),
    SortingCase("countdown widget for my trip to Japan", ComponentType.WIDGET, WidgetKind.COUNTDOWN),
    SortingCase("a widget that counts the days until Christmas", ComponentType.WIDGET, WidgetKind.COUNTDOWN),
    SortingCase(
        "how many days are left before my wedding, home screen widget",
        ComponentType.WIDGET,
        WidgetKind.COUNTDOWN,
    ),
    SortingCase("a widget that shows how much of the year is over", ComponentType.WIDGET, WidgetKind.PROGRESS),
    SortingCase("year progress widget in neon", ComponentType.WIDGET, WidgetKind.PROGRESS),
    SortingCase("a quote widget about coffee", ComponentType.WIDGET, WidgetKind.QUOTE),
    SortingCase("a widget with a new line about the sea each day", ComponentType.WIDGET, WidgetKind.QUOTE),
    SortingCase("motivational widget for the gym", ComponentType.WIDGET, WidgetKind.QUOTE),
)
