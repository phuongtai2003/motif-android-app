package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.generation.engine.FailureReason

internal sealed interface WrittenDesign {
    data class Done(val recipe: Recipe) : WrittenDesign
    data object Unusable : WrittenDesign
    data class ModelFailed(val reason: FailureReason) : WrittenDesign
}
