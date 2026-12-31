package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.generation.engine.FailureReason

sealed interface ArrangeResult {
    data class Arranged(
        val name: String,
        val colors: Map<String, TokenValue>,
        val blocks: BlockArrangement,
    ) : ArrangeResult

    data class Failed(val reason: FailureReason) : ArrangeResult
}
