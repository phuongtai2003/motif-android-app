package dev.taiphuong.motif.feature.widget.impl.homescreen

import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import kotlinx.datetime.LocalDate

internal class IosWidgetPainter : WidgetPainter {
    override suspend fun paint(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? = null

    override suspend fun paintPreview(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? = null
}
