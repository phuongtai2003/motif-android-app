package dev.taiphuong.motif.core.testing.fake.widget

import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlinx.datetime.LocalDate

class FakeWidgetPainter(
    var onPaint: suspend (HomeWidget, WidgetArea, LocalDate) -> WidgetPage? = { widget, area, day ->
        WidgetPage(area, widget.pageKeyOn(day), emptyList(), byteArrayOf(1))
    },
    var onPaintPreview: suspend (HomeWidget, WidgetArea, LocalDate) -> WidgetPage? = { widget, area, day ->
        WidgetPage(area, widget.pageKeyOn(day), emptyList(), byteArrayOf(1))
    },
) : WidgetPainter {
    val painted: MutableList<Triple<HomeWidget, WidgetArea, LocalDate>> = mutableListOf()
    val paintedPreviews: MutableList<Triple<HomeWidget, WidgetArea, LocalDate>> = mutableListOf()

    override suspend fun paint(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? {
        painted += Triple(widget, area, day)
        return onPaint(widget, area, day)
    }

    override suspend fun paintPreview(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? {
        paintedPreviews += Triple(widget, area, day)
        return onPaintPreview(widget, area, day)
    }
}
