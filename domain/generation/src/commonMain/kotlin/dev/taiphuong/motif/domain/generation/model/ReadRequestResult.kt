package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.generation.engine.FailureReason

sealed interface ReadRequestResult {
    data class Read(val wishes: DesignWishes) : ReadRequestResult

    data class Failed(val reason: FailureReason) : ReadRequestResult
}
