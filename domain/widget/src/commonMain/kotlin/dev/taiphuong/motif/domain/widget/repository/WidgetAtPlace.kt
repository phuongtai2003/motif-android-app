package dev.taiphuong.motif.domain.widget.repository

import dev.taiphuong.motif.domain.widget.model.WidgetCopy

sealed interface WidgetAtPlace {
    data class Found(val widget: WidgetCopy) : WidgetAtPlace

    data object None : WidgetAtPlace

    data object NotReadable : WidgetAtPlace
}
