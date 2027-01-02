package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.rule.withNewest
import kotlinx.coroutines.flow.conflate
import kotlinx.datetime.LocalDate

class FollowSavedDesigns(
    private val observeDesignsOfTheDay: ObserveDesignsOfTheDay,
    private val repository: HomeWidgetRepository,
    private val keepWidgetsRight: KeepWidgetsRight,
    private val today: () -> LocalDate = ::today,
) {
    suspend operator fun invoke() = observeDesignsOfTheDay().conflate().collect { follow(it) }

    private suspend fun follow(newest: List<DayDesign>) {
        val widget = repository.widgets().filterIsInstance<DesignOfTheDay>().firstOrNull() ?: return
        val changed = widget.withNewest(newest, today())
        if (changed != widget && repository.changeDesigns(changed)) keepWidgetsRight()
    }
}
