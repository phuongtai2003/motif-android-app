package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.widget.WidgetKind

data class DesignWishes(
    val component: ComponentType? = null,
    val theme: String? = null,
    val styles: List<String> = emptyList(),
    val tone: String? = null,
    val widget: WidgetKind? = null,
) {
    init {
        require(widget == null || component == ComponentType.WIDGET) { "Only a widget has a kind." }
    }

    val lacksWidgetKind: Boolean get() = component == ComponentType.WIDGET && widget == null
}
