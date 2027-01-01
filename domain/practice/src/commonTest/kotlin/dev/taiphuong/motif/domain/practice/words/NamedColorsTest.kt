package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind.BACKGROUND
import dev.taiphuong.motif.domain.design.prompt.DetailKind.MAIN_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.PANELS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.SECOND_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TEXT_COLOR
import dev.taiphuong.motif.domain.practice.model.NamedColor
import kotlin.test.Test
import kotlin.test.assertEquals

private const val DARK_GREEN = "#2B3526"
private const val SALMON = "#F08070"

class NamedColorsTest {
    private val colors = mapOf(
        BACKGROUND to DARK_GREEN,
        MAIN_COLOR to SALMON,
        TEXT_COLOR to "#F3EEDF",
    )

    @Test
    fun `a near color counts for its part and a far one for none`() {
        assertEquals(setOf(MAIN_COLOR), named("salmon"))
        assertEquals(setOf(MAIN_COLOR), named("salmon background"))
        assertEquals(emptySet(), named("blue"))
        assertEquals(setOf(MAIN_COLOR), colorsNamedBy(listOf(NamedColor(SALMON)), colors))
    }

    @Test
    fun `a far color counts when the app calls it the same unless one is dark and the other light`() {
        assertEquals(setOf(BACKGROUND), named("green"))
        assertEquals(setOf(BACKGROUND), named("dark green"))
        assertEquals(emptySet(), named("light green"))
        assertEquals(setOf(SECOND_COLOR), named("gold", mapOf(SECOND_COLOR to "#F59E0B")))
        assertEquals(setOf(SECOND_COLOR), named("purple", mapOf(SECOND_COLOR to "#4C1D95")))
    }

    @Test
    fun `only the nearest color counts together with the ones that look the same or have its name`() {
        val whites = mapOf(BACKGROUND to "#FFFFFF", PANELS to "#FDFDFD", TEXT_COLOR to "#E4E4E4")
        assertEquals(setOf(BACKGROUND, PANELS), named("white", whites))

        val creams = mapOf(BACKGROUND to "#FFF4E0", PANELS to "#FFEFD0", MAIN_COLOR to "#F59E0B")
        assertEquals(setOf(BACKGROUND, PANELS), named("cream", creams))
    }

    private fun named(guess: String, hexByKind: Map<DetailKind, String> = colors): Set<DetailKind> =
        colorsNamedBy(readPhrases(guess).colors, hexByKind)
}
