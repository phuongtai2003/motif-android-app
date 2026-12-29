package dev.taiphuong.motif.domain.design.repository

import dev.taiphuong.motif.core.model.DesignId

sealed interface DesignWriteResult {
    data class Written(val id: DesignId) : DesignWriteResult

    data object Failed : DesignWriteResult
}
