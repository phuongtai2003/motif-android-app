package dev.taiphuong.motif.domain.widget.model

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlinx.datetime.LocalDate

sealed interface WidgetCopy {
    val id: HomeWidgetId
    val title: String
}

data class DayDesign(val id: DesignId, val recipe: Recipe)

data class DesignOfTheDay(
    override val id: HomeWidgetId,
    val designs: List<DayDesign>,
    val firstDay: LocalDate,
) : WidgetCopy {
    override val title: String get() = "Design of the day"
}
