package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.model.DesignId
import kotlinx.coroutines.flow.Flow

interface DesignRepository {
    fun observeDesigns(): Flow<List<Design>>

    fun observeDesign(id: DesignId): Flow<Design?>

    fun observeSavedDesigns(): Flow<List<Design>>

    suspend fun save(id: DesignId): DesignWriteResult

    suspend fun unsave(id: DesignId): DesignWriteResult

    suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult
}
