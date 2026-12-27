package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.model.DesignId

sealed interface DesignWriteResult {
    data class Written(val id: DesignId) : DesignWriteResult

    data object Failed : DesignWriteResult
}
