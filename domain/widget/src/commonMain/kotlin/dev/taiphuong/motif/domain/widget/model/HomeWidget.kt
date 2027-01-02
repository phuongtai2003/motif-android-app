package dev.taiphuong.motif.domain.widget.model

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlin.jvm.JvmInline
import kotlinx.datetime.LocalDate

@JvmInline
value class HomeWidgetId(val value: Long)

@JvmInline
value class PlaceId(val value: Int)

sealed interface WidgetSetup {
    data object None : WidgetSetup

    data class Countdown(val day: LocalDate) : WidgetSetup

    data class Weather(val city: City) : WidgetSetup
}

data class HomeWidget(override val id: HomeWidgetId, val recipe: Recipe, val setup: WidgetSetup) : WidgetCopy {
    init {
        require(recipe.blocks?.widget != null) { "A home widget needs a widget recipe." }
    }

    override val title: String get() = recipe.title

    val kind: WidgetKind get() = checkNotNull(recipe.blocks?.widget)
}
