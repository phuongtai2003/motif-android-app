package dev.taiphuong.motif.core.testing.fake.widget

import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlinx.datetime.LocalDate

class FakeWidgetPainter(
    var language: () -> String = { "en-US" },
    var onPaint: (suspend (HomeWidget, WidgetArea, LocalDate) -> WidgetPage?)? = null,
    var onPaintPreview: (suspend (HomeWidget, WidgetArea, LocalDate) -> WidgetPage?)? = null,
) : WidgetPainter {
    val painted: MutableList<Triple<HomeWidget, WidgetArea, LocalDate>> = mutableListOf()
    val paintedPreviews: MutableList<Triple<HomeWidget, WidgetArea, LocalDate>> = mutableListOf()

    override suspend fun paint(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? {
        painted += Triple(widget, area, day)
        val custom = onPaint
        return if (custom != null) custom(widget, area, day) else defaultPage(widget, area, day)
    }

    override suspend fun paintPreview(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? {
        paintedPreviews += Triple(widget, area, day)
        val custom = onPaintPreview
        return if (custom != null) custom(widget, area, day) else defaultPage(widget, area, day)
    }

    private fun defaultPage(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage =
        WidgetPage(area, widget.pageKeyOn(day, language()), emptyList(), byteArrayOf(1))
}
