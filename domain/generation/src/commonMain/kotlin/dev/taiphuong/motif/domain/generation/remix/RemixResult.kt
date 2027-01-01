package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.generation.engine.FailureReason

sealed interface RemixResult {
    data class Remixed(val design: Design) : RemixResult

    data object NothingChanged : RemixResult

    data object EverythingLocked : RemixResult

    data object NotStored : RemixResult

    data class Failed(val reason: FailureReason) : RemixResult
}
