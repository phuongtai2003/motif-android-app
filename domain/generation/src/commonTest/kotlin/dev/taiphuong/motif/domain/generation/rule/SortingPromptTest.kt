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
}
