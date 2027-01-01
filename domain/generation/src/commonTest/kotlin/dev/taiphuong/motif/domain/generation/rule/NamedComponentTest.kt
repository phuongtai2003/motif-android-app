package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val named = mapOf(
    ComponentType.SCREEN to listOf("a login for a plant shop", ""),
    ComponentType.CARD to listOf("a card for a trip", "CARD: my cat"),
    ComponentType.BUTTON to listOf("the order button of a taco truck", "Button!"),
    ComponentType.INPUT to listOf("an input", "a field for a name", "Search the shop", "a box", "where I type my name"),
    ComponentType.TOGGLE to listOf(
        "a toggle",
        "the light switch",
        "a checkbox",
        "wifi on/off",
        "turn it on and off",
        "lamp: On or Off?",
    ),
    ComponentType.NAVIGATION to listOf("navigation of a bank", "a nav", "a tab-bar", "one tab", "three tabs"),
    ComponentType.LIST to listOf("a packing list", "a checklist for moving house", "rows of plants"),
    ComponentType.CHART to listOf("a chart", "a graph", "spending as bars", "a diagram", "a plot", "a sleep curve"),
    ComponentType.LOADER to listOf(
        "a loader",
        "loading...",
        "a spinner",
        "waiting for a taxi",
        "progress of a copy",
        "an animation",
    ),
    ComponentType.DATE_PICKER to listOf("a calendar", "the date of a wedding", "pick a day"),
    ComponentType.EMPTY_STATE to listOf("an empty fridge", "nothing here", "no messages"),
)

private val notNamed = mapOf(
    ComponentType.CARD to listOf("discard a draft", "cards against boredom", "a scoreboard"),
    ComponentType.BUTTON to listOf("buttons inside an elevator"),
    ComponentType.INPUT to listOf("a mailbox", "a typewriter", "research"),
    ComponentType.TOGGLE to listOf("the lamp is on", "off to the sea", "on my way and off", "a switchboard"),
    ComponentType.NAVIGATION to listOf("a barber", "a table for two", "bars in Hanoi"),
    ComponentType.LIST to listOf("the score of a darts game between friends", "a listener", "a playlist"),
    ComponentType.CHART to listOf("a bar", "photography", "a flowchart"),
    ComponentType.LOADER to listOf("countdown to the start of a rocket", "a download", "a waiter"),
    ComponentType.DATE_PICKER to listOf("an update", "my birthday", "days at the sea"),
    ComponentType.EMPTY_STATE to listOf("a notebook", "snow", "now playing"),
)

class NamedComponentTest {
    @Test
    fun `a request names a component with one of its words in any case and between any signs`() {
        assertEquals(typesKnownToModels.toSet(), named.keys)
        named.forEach { (type, texts) -> texts.forEach { assertTrue(type.isNamedIn(it), "$type: $it") } }
    }

    @Test
    fun `another word or a part of a longer word names no component`() {
        assertEquals(typesKnownToModels.toSet() - ComponentType.SCREEN, notNamed.keys)
        notNamed.forEach { (type, texts) -> texts.forEach { assertFalse(type.isNamedIn(it), "$type: $it") } }
    }

    @Test
    fun `the word widget makes any answer a widget and keeps a found kind`() {
        val clock = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)
        val card = DesignWishes(ComponentType.CARD)

        assertEquals(clock, clock.withWidgetNamedIn("a clock widget"))
        assertEquals(DesignWishes(ComponentType.WIDGET), card.withWidgetNamedIn("a battery widget"))
        assertEquals(DesignWishes(ComponentType.WIDGET), DesignWishes().withWidgetNamedIn("a battery widget"))
    }

    @Test
    fun `widgets and home screen keep what the model answered`() {
        val clock = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)
        val screen = DesignWishes(ComponentType.SCREEN)

        listOf("clock widgets", "a clock for my home screen").forEach { text ->
            assertEquals(clock, clock.withWidgetNamedIn(text), text)
            assertEquals(screen, screen.withWidgetNamedIn(text), text)
            assertEquals(DesignWishes(), DesignWishes().withWidgetNamedIn(text), text)
        }
    }

    @Test
    fun `without the three names a widget answer becomes no answer`() {
        val clock = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)
        val other = DesignWishes(ComponentType.WIDGET)
        val card = DesignWishes(ComponentType.CARD)

        assertEquals(DesignWishes(), clock.withWidgetNamedIn("a clock in pastel pink"))
        assertEquals(DesignWishes(), other.withWidgetNamedIn("a battery status"))
        assertEquals(card, card.withWidgetNamedIn("a card for a trip"))
    }
}
