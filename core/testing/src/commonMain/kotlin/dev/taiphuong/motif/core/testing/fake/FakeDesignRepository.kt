package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeDesignRepository(designs: List<Design> = emptyList()) : DesignRepository {
    private val storedDesigns = MutableStateFlow(designs.map { StoredDesign(it) })
    private var saveCount = 0
    var failsWrites = false
    var writeMillis = 0L

    fun setDesigns(designs: List<Design>) {
        storedDesigns.value = designs.map { StoredDesign(it) }
    }

    fun parentOf(id: DesignId): DesignId? = find(id)?.parent

    override fun observeDesigns(): Flow<List<Design>> =
        storedDesigns.map { stored -> stored.filter { it.parent == null }.map { it.design } }

    override fun observeDesign(id: DesignId): Flow<Design?> =
        storedDesigns.map { stored -> stored.find { it.design.id == id }?.design }

    override fun observeSavedDesigns(): Flow<List<Design>> = storedDesigns.map { stored ->
        stored.filter { it.design.isSaved }.sortedByDescending { it.saveNumber }.map { it.design }
    }

    override suspend fun save(id: DesignId): DesignWriteResult = setSaved(id, isSaved = true)

    override suspend fun unsave(id: DesignId): DesignWriteResult = setSaved(id, isSaved = false)

    override suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult {
        delay(writeMillis)
        if (failsWrites || find(parent) == null) return DesignWriteResult.Failed
        val copy = StoredDesign(Design(nextId(), recipe, isSaved = true), parent, saveNumber = ++saveCount)
        storedDesigns.update { it + copy }
        return DesignWriteResult.Written(copy.design.id)
    }

    private suspend fun setSaved(id: DesignId, isSaved: Boolean): DesignWriteResult {
        delay(writeMillis)
        if (failsWrites) return DesignWriteResult.Failed
        val saveNumber = ++saveCount
        storedDesigns.update { stored ->
            stored.map { if (it.design.id == id) it.withSaved(isSaved, saveNumber) else it }
        }
        return DesignWriteResult.Written(id)
    }

    private fun find(id: DesignId): StoredDesign? = storedDesigns.value.find { it.design.id == id }

    private fun nextId() = DesignId(storedDesigns.value.maxOf { it.design.id.value } + 1)

    private data class StoredDesign(val design: Design, val parent: DesignId? = null, val saveNumber: Int = 0) {
        fun withSaved(isSaved: Boolean, saveNumber: Int) =
            copy(design = design.copy(isSaved = isSaved), saveNumber = saveNumber)
    }
}
