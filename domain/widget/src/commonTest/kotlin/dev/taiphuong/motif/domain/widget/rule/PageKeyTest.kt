package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class PageKeyTest {
    private val lastDay = LocalDate(2027, 12, 31)
    private val leapDay = LocalDate(2028, 2, 29)

    @Test
    fun `clock countdown and weather always use the same page key regardless of language`() {
        listOf(WidgetKind.CLOCK, WidgetKind.COUNTDOWN, WidgetKind.WEATHER).forEach { kind ->
            val widget = widgetOf(kind)

            assertEquals(PageKey("always"), widget.pageKeyOn(lastDay, "en-US"), "$kind")
            assertEquals(PageKey("always"), widget.pageKeyOn(leapDay, "vi-VN"), "$kind")
        }
    }

    @Test
    fun `date uses the phone language as its page key`() {
        val date = widgetOf(WidgetKind.DATE)

        assertEquals(PageKey("en-US"), date.pageKeyOn(lastDay, "en-US"))
        assertEquals(PageKey("vi-VN"), date.pageKeyOn(lastDay, "vi-VN"))
        assertEquals(PageKey("de-DE"), date.pageKeyOn(leapDay, "de-DE"))
    }

    @Test
    fun `month and progress use the date as page key`() {
        listOf(WidgetKind.MONTH, WidgetKind.PROGRESS).forEach { kind ->
            val widget = widgetOf(kind)

            assertEquals(PageKey("2027-12-31"), widget.pageKeyOn(lastDay, "en-US"), "$kind")
            assertEquals(PageKey("2028-02-29"), widget.pageKeyOn(leapDay, "vi-VN"), "$kind")
        }
    }

    @Test
    fun `a seven line quote has seven distinct keys and repeats after seven days`() {
        val quote = widgetOf(
            WidgetKind.QUOTE,
            "art: 📖\nlabel: Daily\n" + (1..7).joinToString("\n") { "title: Line $it" },
        )

        listOf(lastDay, leapDay).forEach { start ->
            val keys = (0..7).map { quote.pageKeyOn(start.plus(it, DateTimeUnit.DAY), "en-US") }

            assertEquals(7, keys.take(7).toSet().size, "$start")
            assertEquals(keys.first(), keys.last(), "$start")
            assertEquals(true, keys.all { it.value.startsWith("line ") }, "$start")
        }
    }

    @Test
    fun `the design of the day uses the number of its design as page key`() {
        val designs = listOf(12L, 5L).map { DayDesign(DesignId(it), widgetOf(WidgetKind.CLOCK).recipe) }
        val widget = DesignOfTheDay(HomeWidgetId(1L), designs, firstDay = lastDay)

        assertEquals(PageKey("design 12"), widget.pageKeyOn(lastDay, "en-US"))
        assertEquals(PageKey("design 5"), widget.pageKeyOn(lastDay.plus(1, DateTimeUnit.DAY), "vi-VN"))
    }

    @Test
    fun `the design of the day without a design has a page key of its own`() {
        val widget = DesignOfTheDay(HomeWidgetId(1L), designs = emptyList(), firstDay = lastDay)

        assertEquals(PageKey("none"), widget.pageKeyOn(lastDay, "en-US"))
        assertEquals(PageKey("none"), widget.pageKeyOn(leapDay, "vi-VN"))
    }

    @Test
    fun `the design of the day has pages only for its own designs`() {
        val designs = listOf(12L, 5L).map { DayDesign(DesignId(it), widgetOf(WidgetKind.CLOCK).recipe) }
        val widget = DesignOfTheDay(HomeWidgetId(1L), designs, firstDay = lastDay)

        val keys = listOf("design 12", "design 5", "design 1", "none").map(::PageKey)

        assertEquals(listOf(true, true, false, false), keys.map(widget::canHavePage))
    }

    @Test
    fun `the design of the day without a design has only the page that says so`() {
        val widget = DesignOfTheDay(HomeWidgetId(1L), designs = emptyList(), firstDay = lastDay)

        assertEquals(listOf(true, false), listOf("none", "design 12").map { widget.canHavePage(PageKey(it)) })
    }

    @Test
    fun `any other widget can have each page`() {
        val quote = widgetOf(WidgetKind.QUOTE)

        assertEquals(listOf(true, true), listOf("line 0", "line 9").map { quote.canHavePage(PageKey(it)) })
    }

    private fun widgetOf(kind: WidgetKind, lines: String? = null): HomeWidget {
        val text = lines ?: when (kind) {
            WidgetKind.CLOCK -> "art: 🍓\nlabel: Clock"
            WidgetKind.DATE -> "art: 🌿"
            WidgetKind.MONTH -> "art: 🐢\nlabel: Month"
            WidgetKind.WEATHER -> "label: Hoi An"
            WidgetKind.COUNTDOWN -> "art: ⛩️\nlabel: days until Japan"
            WidgetKind.PROGRESS -> "art: 🚀"
            WidgetKind.QUOTE -> "art: 📖\nlabel: Daily\ntitle: One"
        }
        val recipe = Recipe(
            template = ARRANGED_TEMPLATE,
            title = kind.name,
            slots = emptyMap(),
            tokens = defaultTokens,
            tags = emptyList(),
            blocks = checkNotNull(readWidget(text, kind)),
        )
        return HomeWidget(HomeWidgetId(1L), recipe, WidgetSetup.None)
    }
}
