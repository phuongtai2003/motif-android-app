package dev.taiphuong.motif.domain.widget.model

import kotlinx.datetime.LocalDate

data class WidgetDay(
    val day: LocalDate,
    val page: PageKey,
    val texts: Map<LiveTextName, List<String>>,
    val sentence: String,
)

data class WidgetDays(
    val areas: List<WidgetArea>,
    val background: Int,
    val textColor: Int,
    val days: List<WidgetDay>,
    val weather: City? = null,
)
