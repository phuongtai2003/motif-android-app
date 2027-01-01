package dev.taiphuong.motif.domain.generation.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SortingPromptTest {
    private val choices = WishChoices(
        themes = listOf("music", "travel"),
        styles = listOf("minimal", "retro"),
        tones = listOf("warm", "midnight", "candlelight"),
    )

    @Test
    fun `a text with quotes and line breaks is one line in the last quotes`() {
        val prompt = buildSortingPrompt("  a \"big\" card\r\n\nfor   my\ttrip ", choices)

        assertEquals("Request: \"a 'big' card for my trip\"", prompt.lines().last())
    }

    @Test
    fun `every component type is in the prompt with its hint`() {
        val line = buildSortingPrompt("a card", choices).lines().single { it.startsWith("component:") }

        assertEquals(
            "component: screen (a whole page with several parts, such as a login, a game, a calculator, a vote, " +
                "a menu, a control panel or a chat), " +
                "card (one small card with a few details, such as a song, a flight or the weather), " +
                "button (one button alone), " +
                "input (a text or search field), toggle (an on and off switch), navigation (a bar or tabs), " +
                "list (only rows, nothing else), chart, loader (a waiting animation), date picker (chooses a day), " +
                "empty state (a screen without content).",
            line,
        )
    }

    @Test
    fun `every theme and style and tone of the lists is in the prompt`() {
        val lines = buildSortingPrompt("a card", choices).lines()

        assertTrue("theme, what it is about: music, travel." in lines)
        assertTrue("styles, at most 2, only when the request names a look: minimal, retro." in lines)
        assertTrue(
            "tone, only when the request names colors or a time of day: " +
                "warm (red, orange, yellow), midnight (dark, night), candlelight." in lines,
        )
    }

    @Test
    fun `a text without the three widget names gives today's prompt as a whole`() {
        val expected = """
            Sort a request for a UI design. Write down only what the request says. Never guess.
            component: screen (a whole page with several parts, such as a login, a game, a calculator, a vote, a menu, a control panel or a chat), card (one small card with a few details, such as a song, a flight or the weather), button (one button alone), input (a text or search field), toggle (an on and off switch), navigation (a bar or tabs), list (only rows, nothing else), chart, loader (a waiting animation), date picker (chooses a day), empty state (a screen without content).
            theme, what it is about: music, travel.
            styles, at most 2, only when the request names a look: minimal, retro.
            tone, only when the request names colors or a time of day: warm (red, orange, yellow), midnight (dark, night), candlelight.
            Everything that the request does not say is "none". That is also so for the component.
            Reply with one line of minified JSON and nothing else.
            Examples:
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
            Request: "a card for my trip"
        """.trimIndent()

        assertEquals(expected, buildSortingPrompt("a card for my trip", choices))
    }

    @Test
    fun `a text naming a widget adds the seven kinds and other widget and both examples`() {
        listOf("a clock widget", "clock widgets", "a clock for my home screen").forEach { text ->
            val prompt = buildSortingPrompt(text, choices)
            val componentLine = prompt.lines().single { it.startsWith("component:") }

            assertTrue(
                componentLine.endsWith(
                    "clock widget (the time), date widget (which day is today), " +
                        "calendar widget (the days of the month), " +
                        "weather widget (the weather of a city, such as sun, rain or temperature), " +
                        "countdown widget (days until something), progress widget (how much of the year is over), " +
                        "quote widget (a line to read each day, such as a saying or some motivation), " +
                        "other widget (any other thing, such as a battery, steps, music, a photo or money).",
                ),
                text,
            )
            assertTrue("""Request: "my unread mail as a widget"""" in prompt, text)
            assertTrue(
                """{"component":"other widget","theme":"none","styles":["none"],"tone":"none"}""" in prompt,
                text,
            )
            assertTrue("""Request: "widget with a daily thought about cooking, retro"""" in prompt, text)
            assertTrue(
                """{"component":"quote widget","theme":"food","styles":["retro"],"tone":"none"}""" in prompt,
                text,
            )
        }
    }
}
