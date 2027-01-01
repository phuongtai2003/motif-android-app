package dev.taiphuong.motif.feature.widget.impl.homescreen

import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage

internal class IosHomeScreen : HomeScreen {
    override val showsWidgets: Boolean = false

    override val language: String = ""

    override suspend fun places(): Map<PlaceId, Set<WidgetArea>> = emptyMap()

    override suspend fun askToAdd(widget: HomeWidget, preview: WidgetPage): Boolean = false

    override suspend fun update(place: PlaceId) = Unit
}
