package dev.taiphuong.motif.domain.widget.repository

import dev.taiphuong.motif.domain.widget.model.HomeWidget

sealed interface WidgetAtPlace {
    data class Found(val widget: HomeWidget) : WidgetAtPlace

    data object None : WidgetAtPlace

    data object NotReadable : WidgetAtPlace
}
