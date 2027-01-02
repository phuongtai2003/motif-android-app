package dev.taiphuong.motif.domain.widget

import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import kotlinx.datetime.LocalDate

interface WidgetPainter {
    suspend fun paint(widget: WidgetCopy, area: WidgetArea, day: LocalDate): WidgetPage?

    suspend fun paintPreview(
        widget: WidgetCopy,
        area: WidgetArea,
        day: LocalDate,
        weather: WeatherTexts? = null,
    ): WidgetPage?
}
