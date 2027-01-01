package dev.taiphuong.motif.domain.widget

import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import kotlinx.datetime.LocalDate

interface WidgetPainter {
    suspend fun paint(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage?

    suspend fun paintPreview(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage?
}
