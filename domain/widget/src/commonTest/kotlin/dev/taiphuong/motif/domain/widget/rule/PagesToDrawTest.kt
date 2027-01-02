package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class PagesToDrawTest {
    private val today = LocalDate(2027, 5, 14)

    @Test
    fun `draws forty days ahead when fewer than thirty are covered`() {
        val month = HomeWidget(HomeWidgetId(1L), slowMonth, WidgetSetup.None)
        val existing = (0 until 29).map { PageKey(today.plus(it, DateTimeUnit.DAY).toString()) }.toSet()

        val toDraw = month.daysToDrawAhead(today, existing, "en-US")

        assertEquals((29 until 40).map { today.plus(it, DateTimeUnit.DAY) }, toDraw)
    }

    @Test
    fun `draws nothing when thirty or more days are covered`() {
        val month = HomeWidget(HomeWidgetId(1L), slowMonth, WidgetSetup.None)
        val existing = (0 until 30).map { PageKey(today.plus(it, DateTimeUnit.DAY).toString()) }.toSet()

        assertEquals(emptyList(), month.daysToDrawAhead(today, existing, "en-US"))
    }

    @Test
    fun `clock draws nothing once always page exists`() {
        val clock = HomeWidget(HomeWidgetId(1L), strawberryClock, WidgetSetup.None)

        assertEquals(emptyList(), clock.daysToDrawAhead(today, setOf(PageKey("always")), "en-US"))
    }

    @Test
    fun `quote draws only the missing line pages`() {
        val recipe = Recipe(
            template = ARRANGED_TEMPLATE,
            title = "Quote",
            slots = emptyMap(),
            tokens = defaultTokens,
            tags = emptyList(),
            blocks = checkNotNull(
                readWidget(
                    "art: 📖\nlabel: Daily\n" + (1..7).joinToString("\n") {
                        "title: Line $it"
                    },
                    WidgetKind.QUOTE,
                ),
            ),
        )
        val quote = HomeWidget(HomeWidgetId(2L), recipe, WidgetSetup.None)
        val existing = setOf(quote.pageKeyOn(today, "en-US"))

        val toDraw = quote.daysToDrawAhead(today, existing, "en-US")

        assertEquals(6, toDraw.size)
        assertEquals(7, (existing + toDraw.map { quote.pageKeyOn(it, "en-US") }).size)
    }

    @Test
    fun `seven designs of the day need seven pages for four hundred days`() {
        val widget = designOfTheDay(count = MAX_DESIGNS_OF_THE_DAY)

        val toDraw = widget.daysToDrawAhead(today, existing = emptySet(), language = "en-US")

        val keysOfLongList = List(400) { widget.pageKeyOn(today.plus(it, DateTimeUnit.DAY), "en-US") }.toSet()
        assertEquals(7, toDraw.size)
        assertEquals(keysOfLongList, toDraw.map { widget.pageKeyOn(it, "en-US") }.toSet())
    }

    @Test
    fun `the design of the day without a design needs one page`() {
        assertEquals(listOf(today), designOfTheDay(count = 0).daysToDrawAhead(today, emptySet(), "en-US"))
    }

    private fun designOfTheDay(count: Int) = DesignOfTheDay(
        id = HomeWidgetId(3L),
        designs = List(count) { DayDesign(DesignId(it + 1L), strawberryClock) },
        firstDay = today,
    )

    @Test
    fun `area picks wide small or large from its dimensions`() {
        assertEquals(WidgetSize.WIDE, WidgetArea(406, 225).size)
        assertEquals(WidgetSize.WIDE, WidgetArea(300, 200).size)
        assertEquals(WidgetSize.SMALL, WidgetArea(195, 225).size)
        assertEquals(WidgetSize.LARGE, WidgetArea(406, 462).size)
    }
}
