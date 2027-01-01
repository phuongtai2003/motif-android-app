package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReadWidgetTest {
    @Test
    fun `a widget without one of its own blocks is nothing`() {
        assertNull(readWidget("art: 🍓", WidgetKind.CLOCK))
        assertNull(readWidget("label: Strawberry o'clock", WidgetKind.CLOCK))
        assertNull(readWidget("art: strawberry\nlabel: Strawberry o'clock", WidgetKind.CLOCK))
        assertNull(readWidget("art: 📖\nlabel: Today's line", WidgetKind.QUOTE))
        assertNull(readWidget("", WidgetKind.DATE))
    }

    @Test
    fun `repeated lines become one quote`() {
        val quote = checkNotNull(
            readWidget("title: One\nart: 📖\ntitle: Two\nlabel: Today's line\ntitle: Three", WidgetKind.QUOTE),
        )

        assertEquals(ComponentType.WIDGET, quote.type)
        assertEquals(
            listOf(
                Block(BlockKind.PICTURE, listOf(listOf("📖"))),
                Block(BlockKind.CAPTION, listOf(listOf("Today's line"))),
                Block(BlockKind.HEADING, listOf(listOf("One"), listOf("Two"), listOf("Three"))),
            ),
            quote.rows.map { it.blocks.single() },
        )
    }

    @Test
    fun `blocks that the kind does not have are dropped`() {
        val lines = "big: 10:30\n> label: Hoi An || art: ⛅\nbutton: Open"

        val weather = checkNotNull(readWidget(lines, WidgetKind.WEATHER))

        assertEquals(WidgetKind.WEATHER, weather.widget)
        assertEquals(
            listOf(Block(BlockKind.CAPTION, listOf(listOf("Hoi An")))),
            weather.rows.flatMap { it.blocks },
        )
    }
}
