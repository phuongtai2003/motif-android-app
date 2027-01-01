package dev.taiphuong.motif.domain.generation.rule

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NamedColorTest {
    @Test
    fun `common English color words match as whole words in any case`() {
        listOf(
            "a clock widget in pastel pink",
            "Red button",
            "calendar in BLACK and white",
            "mint-green card",
            "lavender sky",
            "teal, gold!",
        ).forEach { text -> assertTrue(namesColor(text), text) }
    }

    @Test
    fun `parts of longer words and non-color words name no color`() {
        listOf(
            "Fred",
            "a bored cat",
            "a login screen for a plant shop",
            "a widget with the time for night owls, dark",
            "pastel tones",
            "tanning salon",
        ).forEach { text -> assertFalse(namesColor(text), text) }
    }
}
