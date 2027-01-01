package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.model.requestName
import kotlin.test.Test
import kotlin.test.assertEquals

private const val WHOLE_REPLY =
    """{"component":"date picker","theme":"travel","styles":["retro","minimal"],"tone":"warm"}"""

class WishParserTest {
    private val choices = WishChoices(
        themes = listOf("music", "travel"),
        styles = listOf("minimal", "retro", "playful"),
        tones = listOf("warm", "cool"),
    )
    private val allWishes = DesignWishes(ComponentType.DATE_PICKER, "travel", listOf("retro", "minimal"), "warm")

    private fun parse(reply: String) = parseWishes(reply, choices)

    @Test
    fun `a whole reply gives all four wishes`() {
        assertEquals(allWishes, parse(WHOLE_REPLY))
    }

    @Test
    fun `a reply in a code fence gives all four wishes`() {
        assertEquals(allWishes, parse("```json\n$WHOLE_REPLY\n```"))
    }

    @Test
    fun `names match without case and outer spaces`() {
        val reply = """{"component":" Date Picker ","theme":"TRAVEL","styles":["Retro "," MINIMAL"],"tone":"Warm"}"""

        assertEquals(allWishes, parse(reply))
    }

    @Test
    fun `the first JSON object counts`() {
        assertEquals(allWishes, parse("$WHOLE_REPLY\n" + """{"component":"card"}"""))
    }

    @Test
    fun `none for every wish gives empty wishes`() {
        val reply = """{"component":"none","theme":"none","styles":["none"],"tone":"none"}"""

        assertEquals(DesignWishes(), parse(reply))
    }

    @Test
    fun `an unknown name empties only its own wish`() {
        assertEquals(allWishes.copy(component = null), parse(WHOLE_REPLY.replace("date picker", "carousel")))
        assertEquals(allWishes.copy(component = null), parse(WHOLE_REPLY.replace("date picker", "widget")))
        assertEquals(allWishes.copy(theme = null), parse(WHOLE_REPLY.replace("travel", "dinosaurs")))
        assertEquals(allWishes.copy(styles = listOf("minimal")), parse(WHOLE_REPLY.replace("retro", "baroque")))
        assertEquals(allWishes.copy(tone = null), parse(WHOLE_REPLY.replace("warm", "sepia")))
    }

    @Test
    fun `a screen is a component that can be asked for`() {
        assertEquals(
            allWishes.copy(component = ComponentType.SCREEN),
            parse(WHOLE_REPLY.replace("date picker", "screen")),
        )
    }

    @Test
    fun `a missing key empties only that wish`() {
        assertEquals(allWishes.copy(theme = null), parse(WHOLE_REPLY.replace(""""theme":"travel",""", "")))
    }

    @Test
    fun `a number empties only that wish`() {
        assertEquals(allWishes.copy(tone = null), parse(WHOLE_REPLY.replace("\"warm\"", "7")))
    }

    @Test
    fun `text in place of the list of styles empties only the styles`() {
        val reply = WHOLE_REPLY.replace("""["retro","minimal"]""", "\"retro\"")

        assertEquals(allWishes.copy(styles = emptyList()), parse(reply))
    }

    @Test
    fun `a cut off reply gives empty wishes`() {
        assertEquals(DesignWishes(), parse(WHOLE_REPLY.dropLast(8)))
    }

    @Test
    fun `a reply without JSON gives empty wishes`() {
        assertEquals(DesignWishes(), parse("That sounds like a card."))
    }

    @Test
    fun `three styles with one twice give the first two different ones`() {
        val reply = WHOLE_REPLY.replace("""["retro","minimal"]""", """["retro","Retro","playful","minimal"]""")

        assertEquals(listOf("retro", "playful"), parse(reply).styles)
    }

    @Test
    fun `each widget kind is read as widget with its kind`() {
        WidgetKind.entries.forEach { kind ->
            val reply = WHOLE_REPLY.replace("date picker", kind.requestName)

            assertEquals(allWishes.copy(component = ComponentType.WIDGET, widget = kind), parse(reply), kind.name)
        }
    }

    @Test
    fun `other widget is read as widget without a kind`() {
        val reply = WHOLE_REPLY.replace("date picker", "other widget")

        assertEquals(allWishes.copy(component = ComponentType.WIDGET, widget = null), parse(reply))
    }

    @Test
    fun `any other widget text is no widget`() {
        listOf("widget", "month widget", "battery widget").forEach { name ->
            val reply = WHOLE_REPLY.replace("date picker", name)

            assertEquals(allWishes.copy(component = null, widget = null), parse(reply), name)
        }
    }
}
