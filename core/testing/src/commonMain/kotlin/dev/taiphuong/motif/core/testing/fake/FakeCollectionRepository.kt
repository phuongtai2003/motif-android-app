package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeCollectionRepository(private val designs: List<Design> = emptyList()) : CollectionRepository {
    private val storedCollections = MutableStateFlow(emptyList<StoredCollection>())
    private var lastId = 0L
    var failsWrites = false

    override fun observeCollections(): Flow<List<DesignCollection>> =
        storedCollections.map { stored -> stored.map { it.toCollection() } }

    override fun observeCollection(id: CollectionId): Flow<DesignCollection?> =
        storedCollections.map { stored -> stored.find { it.id == id }?.toCollection() }

    override fun observeDesigns(id: CollectionId): Flow<List<Design>> = storedCollections.map { stored ->
        val designIds = stored.find { it.id == id }?.designIds.orEmpty()
        designIds.map { designId ->
            designs.first { it.id == designId }
                .copy(isSaved = true, collectionCount = stored.count { designId in it.designIds })
        }
    }

    override fun observeCollectionsOf(design: DesignId): Flow<Set<CollectionId>> =
        storedCollections.map { stored -> stored.filter { design in it.designIds }.map { it.id }.toSet() }

    override suspend fun create(name: String): CollectionWriteResult {
        val id = CollectionId(++lastId)
        return write(id) { stored -> listOf(StoredCollection(id, name)) + stored }
    }

    override suspend fun rename(id: CollectionId, name: String): CollectionWriteResult =
        change(id) { it.copy(name = name) }

    override suspend fun delete(id: CollectionId): CollectionWriteResult =
        write(id) { stored -> stored.filter { it.id != id } }

    override suspend fun addDesign(collection: CollectionId, design: DesignId): CollectionWriteResult =
        change(collection) { it.copy(designIds = (listOf(design) + it.designIds).distinct()) }

    override suspend fun removeDesign(collection: CollectionId, design: DesignId): CollectionWriteResult =
        change(collection) { it.copy(designIds = it.designIds - design) }

    private fun change(id: CollectionId, change: (StoredCollection) -> StoredCollection): CollectionWriteResult =
        write(id) { stored -> stored.map { if (it.id == id) change(it) else it } }

    private fun write(
        id: CollectionId,
        change: (List<StoredCollection>) -> List<StoredCollection>,
    ): CollectionWriteResult {
        if (failsWrites) return CollectionWriteResult.Failed
        storedCollections.update(change)
        return CollectionWriteResult.Written(id)
    }

    private data class StoredCollection(
        val id: CollectionId,
        val name: String,
        val designIds: List<DesignId> = emptyList(),
    ) {
        fun toCollection() = DesignCollection(id, name, designIds.size)
    }
}
