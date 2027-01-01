package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.RequestedBy

data class ArrangeRequest(
    val type: ComponentType,
    val text: String,
    val asksForColors: Boolean,
    val requestedBy: RequestedBy,
    val widget: WidgetKind? = null,
)
