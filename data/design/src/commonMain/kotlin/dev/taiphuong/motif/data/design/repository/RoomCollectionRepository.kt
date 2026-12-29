package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.core.database.dao.CollectionDao
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.data.design.mapper.toCollection
import dev.taiphuong.motif.data.design.mapper.toDesigns
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomCollectionRepository(
    private val collectionDao: CollectionDao,
    private val currentTimeMillis: () -> Long,
) : CollectionRepository {
    constructor(collectionDao: CollectionDao) : this(collectionDao, { Clock.System.now().toEpochMilliseconds() })

    override fun observeCollections(): Flow<List<DesignCollection>> =
        collectionDao.observeCollections().map { rows -> rows.map { it.toCollection() } }

    override fun observeCollection(id: CollectionId): Flow<DesignCollection?> =
        collectionDao.observeCollection(id.value).map { it?.toCollection() }

    override fun observeDesigns(id: CollectionId): Flow<List<Design>> =
        collectionDao.observeDesigns(id.value).toDesigns(collectionDao.observeCollectionCounts())

    override fun observeCollectionsOf(design: DesignId): Flow<Set<CollectionId>> =
        collectionDao.observeCollectionIds(design.value).map { ids -> ids.map(::CollectionId).toSet() }

    override suspend fun create(name: String): CollectionWriteResult = writeOr(CollectionWriteResult.Failed) {
        val id = collectionDao.insert(CollectionEntity(name = name, createdAt = currentTimeMillis()))
        CollectionWriteResult.Written(CollectionId(id))
    }

    override suspend fun rename(id: CollectionId, name: String): CollectionWriteResult =
        change(id) { collectionDao.rename(id.value, name) }

    override suspend fun delete(id: CollectionId): CollectionWriteResult =
        change(id) { collectionDao.delete(id.value) }

    override suspend fun addDesign(collection: CollectionId, design: DesignId): CollectionWriteResult =
        change(collection) {
            collectionDao.addAndSaveDesign(CollectionDesignEntity(collection.value, design.value, currentTimeMillis()))
        }

    override suspend fun removeDesign(collection: CollectionId, design: DesignId): CollectionWriteResult =
        change(collection) { collectionDao.removeDesign(collection.value, design.value) }

    private inline fun change(id: CollectionId, write: () -> Unit): CollectionWriteResult =
        writeOr(CollectionWriteResult.Failed) {
            write()
            CollectionWriteResult.Written(id)
        }
}
