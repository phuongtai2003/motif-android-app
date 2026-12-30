package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.RestReason

sealed interface FillStep {
    data class Stored(val ready: Int, val mixedBecause: RestReason? = null) : FillStep

    data class ModelFailed(val reason: FailureReason) : FillStep

    data object NotStored : FillStep
}
