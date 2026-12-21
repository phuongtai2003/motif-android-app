package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.model.DesignId
import kotlinx.coroutines.flow.Flow

interface DesignRepository {
    fun observeDesigns(): Flow<List<Design>>

    fun observeDesign(id: DesignId): Flow<Design?>
}
