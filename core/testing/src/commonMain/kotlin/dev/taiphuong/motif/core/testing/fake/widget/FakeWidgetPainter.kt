package dev.taiphuong.motif.core.testing.fake.widget

import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlinx.datetime.LocalDate

class FakeWidgetPainter(
    var language: () -> String = { "en-US" },
    var onPaint: (suspend (WidgetCopy, WidgetArea, LocalDate) -> WidgetPage?)? = null,
    var onPaintPreview: (suspend (WidgetCopy, WidgetArea, LocalDate) -> WidgetPage?)? = null,
) : WidgetPainter {
    val painted: MutableList<Triple<WidgetCopy, WidgetArea, LocalDate>> = mutableListOf()
    val paintedPreviews: MutableList<Triple<WidgetCopy, WidgetArea, LocalDate>> = mutableListOf()
    val weatherOfPreviews: MutableList<WeatherTexts?> = mutableListOf()

    override suspend fun paint(widget: WidgetCopy, area: WidgetArea, day: LocalDate): WidgetPage? {
        painted += Triple(widget, area, day)
        val custom = onPaint
        return if (custom != null) custom(widget, area, day) else defaultPage(widget, area, day)
    }

    override suspend fun paintPreview(
        widget: WidgetCopy,
        area: WidgetArea,
        day: LocalDate,
        weather: WeatherTexts?,
    ): WidgetPage? {
        paintedPreviews += Triple(widget, area, day)
        weatherOfPreviews += weather
        val custom = onPaintPreview
        return if (custom != null) custom(widget, area, day) else defaultPage(widget, area, day)
    }

    private fun defaultPage(widget: WidgetCopy, area: WidgetArea, day: LocalDate): WidgetPage =
        WidgetPage(area, widget.pageKeyOn(day, language()), emptyList(), byteArrayOf(1))
}
