package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.generation.engine.FailureReason

sealed interface CreateDesignResult {
    data class Created(val id: DesignId) : CreateDesignResult

    data class NoTemplate(val component: ComponentType) : CreateDesignResult

    data object NoWidgetKind : CreateDesignResult

    data class Failed(val reason: FailureReason) : CreateDesignResult

    data object NotStored : CreateDesignResult
}
