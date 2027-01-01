package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind.BACKGROUND
import dev.taiphuong.motif.domain.design.prompt.DetailKind.MAIN_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.PANELS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.SECOND_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TEXT_COLOR
import dev.taiphuong.motif.domain.design.rule.colorName
import dev.taiphuong.motif.domain.practice.model.NamedColor
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

private const val DARK_GREEN = "#2B3526"
private const val SALMON = "#F08070"

private val presetPalettes = listOf(
    "#FFF4EC #FFFFFF #C8452B #F2A541 #2B1712",
    "#FFD8C2 #FFF7F0 #C2410C #E8587A #3A150A",
    "#3B1613 #5A2620 #FF8A4C #D93A3A #FFEFE2",
    "#EAF2F8 #FFFFFF #1F6FB2 #3BB7B0 #10222F",
    "#D6F1EC #FFFFFF #0B7A75 #5B7FF0 #0C2B2A",
    "#0E4467 #195A83 #6FD0F5 #6C63E0 #EFF9FF",
    "#EFE8DC #FBF7EF #6B7A3A #B5653A #2A2418",
    "#E3CDB6 #F7EBDD #96472B #C98A2B #33201A",
    "#2B3526 #3E4A37 #CDAA62 #7F8F48 #F3EEDF",
    "#FBEFF5 #FFFFFF #8E7CC3 #F7B7C8 #33293F",
    "#DDF5E8 #FFFFFF #6DBB9A #FFC9A3 #21382E",
    "#FFF6CC #FFFFFF #F29BB2 #9CD3F0 #43332C",
    "#0B0B14 #16162A #39FF88 #FF3DCB #F5F7FF",
    "#14061F #280F3D #FF3D9A #2E6BFF #FDF2FF",
    "#07151A #0F2A33 #F2FF3D #FF6B1A #F2FEFF",
    "#F4F4F4 #FFFFFF #1A1A1A #8A8A8A #111111",
    "#141414 #282828 #F2F2F2 #8C8C8C #F5F5F5",
    "#BDBDBD #DCDCDC #333333 #6B6B6B #141414",
    "#14161F #1F2330 #8FA3FF #D98BA0 #EDEFF7",
    "#1B1333 #2C214D #C7A0FF #C2683A #F3EDFF",
    "#0A1C24 #15303B #5CC9BE #A9762F #E8F6F6",
)

class NamedColorsTest {
    private val colors = mapOf(
        BACKGROUND to DARK_GREEN,
        MAIN_COLOR to SALMON,
        TEXT_COLOR to "#F3EEDF",
    )

    @Test
    fun `a near color counts for its part and a far one for none`() {
        assertEquals(setOf(MAIN_COLOR), named("salmon"))
        assertEquals(setOf(MAIN_COLOR), named("salmon title"))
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
    fun `only the nearest color counts together with the ones that have its name`() {
        val whites = mapOf(BACKGROUND to "#FFFFFF", PANELS to "#FDFDFD", TEXT_COLOR to "#E4E4E4")
        assertEquals(setOf(BACKGROUND, PANELS), named("white", whites))

        val creams = mapOf(BACKGROUND to "#FFF4E0", PANELS to "#FFEFD0", MAIN_COLOR to "#F59E0B")
        assertEquals(setOf(BACKGROUND, PANELS), named("cream", creams))
    }

    @Test
    fun `a color that only looks like the named one does not count`() {
        val light = mapOf(BACKGROUND to "#EFF6FC", PANELS to "#FFFFFF")
        assertEquals(setOf(BACKGROUND), named("light blue background", light))

        val dark = mapOf(BACKGROUND to "#0A0A0A", PANELS to "#0A0C12")
        assertEquals(setOf(BACKGROUND), named("black background", dark))
    }

    @Test
    fun `a word for a light or dark form counts for the color unless that has the other tone`() {
        val violets = mapOf(BACKGROUND to "#F3EDFF", MAIN_COLOR to "#2A0F5C")
        assertEquals(setOf(BACKGROUND), named("lilac", violets))
        assertEquals(setOf(BACKGROUND), named("lavender", violets))
        assertEquals(setOf(BACKGROUND), named("lilac background", mapOf(BACKGROUND to "#F6E5FF")))
        assertEquals(emptySet(), named("lilac", mapOf(MAIN_COLOR to "#2A0F5C")))
        assertEquals(setOf(MAIN_COLOR), named("dark lilac", violets))

        val blues = mapOf(BACKGROUND to "#DCEBFF", MAIN_COLOR to "#001A66")
        assertEquals(setOf(MAIN_COLOR), named("navy", blues))
        assertEquals(emptySet(), named("navy", mapOf(BACKGROUND to "#DCEBFF")))
    }

    @Test
    fun `the tone of one color does not change the next one`() {
        val colors = mapOf(BACKGROUND to "#14204A", MAIN_COLOR to "#FFA366")

        assertEquals(setOf(BACKGROUND, MAIN_COLOR), named("dark blue, orange buttons", colors))
    }

    @Test
    fun `almost white is a light color`() {
        val colors = mapOf(PANELS to "#F7F5F0", TEXT_COLOR to "#666666")

        assertEquals(setOf(PANELS), named("almost white", colors))
    }

    @Test
    fun `each name that the app gives to a color of the presets finds its detail`() {
        val kinds = listOf(BACKGROUND, PANELS, MAIN_COLOR, SECOND_COLOR, TEXT_COLOR)
        presetPalettes.forEach { palette ->
            val colors = kinds.zip(palette.split(' ')).toMap()
            colors.forEach { (kind, hex) -> assertContains(named("${colorName(hex)} here", colors), kind, palette) }
        }
    }

    @Test
    fun `the exact name of the app wins over a nearer color`() {
        val colors = mapOf(MAIN_COLOR to "#7F1D1D", SECOND_COLOR to "#5A0F0F")

        assertEquals(setOf(MAIN_COLOR), named("deep red", colors))
        assertEquals(setOf(SECOND_COLOR), named("dark red", colors))
    }

    @Test
    fun `a color goes only to the parts that the word right after it names`() {
        val colors = mapOf(
            BACKGROUND to "#FFFFFF",
            PANELS to "#FDFDFD",
            MAIN_COLOR to "#8FB8F5",
            SECOND_COLOR to "#C4B5FD",
            TEXT_COLOR to "#BBD4FC",
        )

        assertEquals(setOf(MAIN_COLOR), named("light blue button", colors))
        assertEquals(setOf(TEXT_COLOR), named("light blue title", colors))
        val whiteText = colors + (TEXT_COLOR to "#FFFFFF")
        assertEquals(setOf(MAIN_COLOR, TEXT_COLOR), named("light blue button, white text", whiteText))
        assertEquals(setOf(SECOND_COLOR), named("lavender accents", colors))
        assertEquals(setOf(BACKGROUND, PANELS), named("white cards", colors))
        assertEquals(setOf(TEXT_COLOR), named("light blue letters", colors))
        assertEquals(setOf(BACKGROUND, PANELS), named("white, text", colors))
    }

    @Test
    fun `a color that looks the same does not count for a part that is not allowed`() {
        val whites = mapOf(BACKGROUND to "#FFFFFF", TEXT_COLOR to "#FFFFFF")

        assertEquals(setOf(TEXT_COLOR), named("white text", whites))
        assertEquals(setOf(BACKGROUND, TEXT_COLOR), named("white title", whites))
    }

    private fun named(guess: String, hexByKind: Map<DetailKind, String> = colors): Set<DetailKind> =
        colorsNamedBy(readPhrases(guess).colors, hexByKind)
}
