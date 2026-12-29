package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.core.database.dao.CollectionDao
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.CollectionRow
import dev.taiphuong.motif.core.database.entity.DesignCollectionCount
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.data.design.mapper.toRow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class FakeCollectionDao(private val designDao: FakeDesignDao) : CollectionDao {
    private val collectionTable = MutableStateFlow(emptyList<CollectionEntity>())
    private val pairTable = MutableStateFlow(emptyList<CollectionDesignEntity>())
    val collections: List<CollectionEntity> get() = collectionTable.value
    val pairs: List<CollectionDesignEntity> get() = pairTable.value

    init {
        designDao.collectionCountOf = { designId -> pairs.count { it.designId == designId } }
    }

    override fun observeCollections(): Flow<List<CollectionRow>> =
        collectionTable.combine(pairTable) { collections, pairs ->
            collections.sortedWith(compareByDescending(CollectionEntity::createdAt).thenByDescending { it.id })
                .map { collection -> collection.toRow(pairs.count { it.collectionId == collection.id }) }
        }

    override fun observeCollection(id: Long): Flow<CollectionRow?> =
        observeCollections().map { rows -> rows.find { it.id == id } }

    override fun observeDesigns(collectionId: Long): Flow<List<DesignEntity>> = pairTable.map { pairs ->
        pairs.filter { it.collectionId == collectionId }
            .sortedByDescending { it.addedAt }
            .mapNotNull { designDao.design(it.designId) }
    }

    override fun observeCollectionIds(designId: Long): Flow<List<Long>> =
        pairTable.map { pairs -> pairs.filter { it.designId == designId }.map { it.collectionId } }

    override fun observeCollectionCounts(): Flow<List<DesignCollectionCount>> = pairTable.map { pairs ->
        pairs.groupBy { it.designId }.map { (designId, pairsOfDesign) ->
            DesignCollectionCount(designId, pairsOfDesign.size)
        }
    }

    override suspend fun insert(collection: CollectionEntity): Long {
        designDao.checkWritable()
        val id = (collections.maxOfOrNull { it.id } ?: 0) + 1
        collectionTable.update { it + collection.copy(id = id) }
        return id
    }

    override suspend fun rename(id: Long, name: String) {
        designDao.checkWritable()
        collectionTable.update { rows -> rows.map { if (it.id == id) it.copy(name = name) else it } }
    }

    override suspend fun delete(id: Long) {
        designDao.checkWritable()
        collectionTable.update { rows -> rows.filter { it.id != id } }
        pairTable.update { pairs -> pairs.filter { it.collectionId != id } }
    }

    override suspend fun removeDesign(collectionId: Long, designId: Long) {
        designDao.checkWritable()
        pairTable.update { pairs -> pairs.filterNot { it.isPairOf(collectionId, designId) } }
    }

    override suspend fun saveWhenNotSaved(designId: Long, bookmarkedAt: Long) {
        designDao.checkWritable()
        if (designDao.design(designId)?.bookmarkedAt == null) designDao.setBookmarkedAt(designId, bookmarkedAt)
    }

    override suspend fun insertWhenNew(pair: CollectionDesignEntity) {
        designDao.checkWritable()
        if (pairs.none { it.isPairOf(pair.collectionId, pair.designId) }) pairTable.update { it + pair }
    }

    override suspend fun removeSaveMark(designId: Long) = designDao.setBookmarkedAt(designId, null)

    override suspend fun leaveCollections(designId: Long) {
        designDao.checkWritable()
        pairTable.update { pairs -> pairs.filter { it.designId != designId } }
    }

    private fun CollectionEntity.toRow(designCount: Int) = CollectionRow(id, name, designCount)

    private fun CollectionDesignEntity.isPairOf(collectionId: Long, designId: Long) =
        this.collectionId == collectionId && this.designId == designId
}
