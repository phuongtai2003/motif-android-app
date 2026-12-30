package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.domain.generation.engine.FailureReason

sealed interface FillStep {
    data class Stored(val ready: Int) : FillStep

    data class ModelFailed(val reason: FailureReason) : FillStep

    data object NotStored : FillStep
}
