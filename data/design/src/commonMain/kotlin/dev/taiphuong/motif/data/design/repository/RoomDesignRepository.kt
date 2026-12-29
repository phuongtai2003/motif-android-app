package dev.taiphuong.motif.data.design.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.flatMap
import dev.taiphuong.motif.core.database.dao.CollectionDao
import dev.taiphuong.motif.core.database.dao.DesignDao
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.entity.FeedRow
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.data.design.mapper.toDesign
import dev.taiphuong.motif.data.design.mapper.toDesigns
import dev.taiphuong.motif.data.design.mapper.toRow
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val feedPaging = PagingConfig(
    pageSize = 20,
    prefetchDistance = 10,
    enablePlaceholders = true,
    initialLoadSize = 40,
    maxSize = 100,
    jumpThreshold = 60,
)

internal class RoomDesignRepository(
    private val designDao: DesignDao,
    private val collectionDao: CollectionDao,
    private val currentTimeMillis: () -> Long,
) : DesignRepository {
    constructor(designDao: DesignDao, collectionDao: CollectionDao) :
        this(designDao, collectionDao, { Clock.System.now().toEpochMilliseconds() })

    override fun observeDesigns(): Flow<List<Design>> =
        designDao.observeFeed().toDesigns(collectionDao.observeCollectionCounts())

    override fun feed(type: ComponentType?): Flow<PagingData<Design>> =
        Pager(feedPaging) { designDao.feedPages(type?.name) }.flow
            .map { rows -> rows.flatMap { listOfNotNull(it.toDesign()) } }

    override fun observeFirstOfFeed(type: ComponentType?): Flow<DesignId?> =
        designDao.observeFirstOfFeed(type?.name).map { id -> id?.let(::DesignId) }

    override fun observeDesign(id: DesignId): Flow<Design?> =
        designDao.observeDesign(id.value).map { listOfNotNull(it) }
            .toDesigns(collectionDao.observeCollectionCounts())
            .map { it.firstOrNull() }

    override fun observeSavedDesigns(): Flow<List<Design>> =
        designDao.observeSaved().toDesigns(collectionDao.observeCollectionCounts())

    override suspend fun save(id: DesignId): DesignWriteResult = writeOr(DesignWriteResult.Failed) {
        designDao.setBookmarkedAt(id.value, currentTimeMillis())
        DesignWriteResult.Written(id)
    }

    override suspend fun unsave(id: DesignId): DesignWriteResult = writeOr(DesignWriteResult.Failed) {
        collectionDao.unsaveAndLeaveCollections(id.value)
        DesignWriteResult.Written(id)
    }

    override suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult =
        writeOr(DesignWriteResult.Failed) {
            val parentRow = designDao.design(parent.value) ?: return DesignWriteResult.Failed
            val type = componentTypeOf(parentRow) ?: return DesignWriteResult.Failed
            val copyId = designDao.insert(copyRow(parentRow, type, recipe))
            DesignWriteResult.Written(DesignId(copyId))
        }

    private fun FeedRow.toDesign(): Design? = design.toDesign()?.copy(collectionCount = collectionCount)

    private fun componentTypeOf(row: DesignEntity): ComponentType? =
        ComponentType.entries.find { it.name == row.componentType }

    private fun copyRow(parentRow: DesignEntity, type: ComponentType, recipe: Recipe): DesignEntity {
        val now = currentTimeMillis()
        return recipe.toRow(type, DesignSource.EDIT, createdAt = now)
            .copy(title = parentRow.title, parentId = parentRow.id, bookmarkedAt = now)
    }
}
