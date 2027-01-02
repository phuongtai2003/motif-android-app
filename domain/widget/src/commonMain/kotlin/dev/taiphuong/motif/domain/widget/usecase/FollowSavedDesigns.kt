package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.rule.withNewest
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate

class FollowSavedDesigns(
    private val observeDesignsOfTheDay: ObserveDesignsOfTheDay,
    private val repository: HomeWidgetRepository,
    private val keepWidgetsRight: KeepWidgetsRight,
    private val today: () -> LocalDate = ::today,
) {
    private val lock = Mutex()

    suspend operator fun invoke() = observeDesignsOfTheDay().conflate().collect { catchUp() }

    suspend fun catchUp() {
        val hasChanged = changeCopy { it.withNewest(observeDesignsOfTheDay().first(), today()) }
        if (hasChanged) keepWidgetsRight()
    }

    suspend fun forgetDesigns() {
        changeCopy { it.copy(designs = emptyList()) }
    }

    private suspend fun changeCopy(change: suspend (DesignOfTheDay) -> DesignOfTheDay): Boolean = lock.withLock {
        val widget = repository.widgets().filterIsInstance<DesignOfTheDay>().firstOrNull() ?: return false
        val changed = change(widget)
        changed != widget && repository.changeDesigns(changed)
    }
}
