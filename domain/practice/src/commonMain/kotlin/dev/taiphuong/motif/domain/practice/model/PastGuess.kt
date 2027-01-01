package dev.taiphuong.motif.domain.practice.model

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.prompt.DetailKind

data class PastGuess(val design: DesignId, val found: Int, val total: Int, val missedKinds: Set<DetailKind>) {
    init {
        require(total > 0 && found in 0..total) { "A guess can't find $found of $total details" }
    }
}

data class PastGuesses(val count: Int, val averagePercent: Int, val oftenLeftOut: List<DetailKind>)
