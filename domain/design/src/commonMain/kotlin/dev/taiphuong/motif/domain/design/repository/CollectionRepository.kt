package dev.taiphuong.motif.domain.design.repository

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignCollection
import kotlinx.coroutines.flow.Flow

interface CollectionRepository {
    fun observeCollections(): Flow<List<DesignCollection>>

    fun observeCollection(id: CollectionId): Flow<DesignCollection?>

    fun observeDesigns(id: CollectionId): Flow<List<Design>>

    fun observeCollectionsOf(design: DesignId): Flow<Set<CollectionId>>

    suspend fun create(name: String): CollectionWriteResult

    suspend fun rename(id: CollectionId, name: String): CollectionWriteResult

    suspend fun delete(id: CollectionId): CollectionWriteResult

    suspend fun addDesign(collection: CollectionId, design: DesignId): CollectionWriteResult

    suspend fun removeDesign(collection: CollectionId, design: DesignId): CollectionWriteResult
}
