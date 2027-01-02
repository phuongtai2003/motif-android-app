package dev.taiphuong.motif.feature.widget.impl.homescreen

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.render.widget.DayNames
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import kotlinx.datetime.LocalDate

internal val smallArea = WidgetArea(195, 225)
internal val wideArea = WidgetArea(406, 225)
internal val largeArea = WidgetArea(406, 462)

private val sampleDay = LocalDate(2027, 5, 14)
private val noNames = DayNames(weekdays = List(7) { "" }, months = List(12) { "" })

@Composable
internal fun NoDesignPicture(area: WidgetArea) {
    val widget = DesignOfTheDay(HomeWidgetId(1), designs = emptyList(), firstDay = sampleDay)
    WidgetCopyPage(widget, area, sampleDay, liveTexts = null, names = noNames)
}
