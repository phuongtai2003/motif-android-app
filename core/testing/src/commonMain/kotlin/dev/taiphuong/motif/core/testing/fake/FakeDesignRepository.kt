package dev.taiphuong.motif.core.testing.fake

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private val everythingLoaded = LoadStates(
    refresh = LoadState.NotLoading(endOfPaginationReached = false),
    prepend = LoadState.NotLoading(endOfPaginationReached = true),
    append = LoadState.NotLoading(endOfPaginationReached = true),
)

class FakeDesignRepository(
    designs: List<Design> = emptyList(),
    private val templates: List<TemplateManifest> = listOf(musicCard03),
) : DesignRepository {
    private val storedDesigns = MutableStateFlow(designs.map { StoredDesign(it) })
    private var saveCount = 0
    var failsWrites = false
    var writeMillis = 0L
    var deleteOldCount = 0
        private set
    val addedPages = mutableListOf<List<Recipe>>()
    val addedSources = mutableListOf<DesignSource>()
    val freshPages = mutableListOf<List<Recipe>>()

    fun setDesigns(designs: List<Design>) {
        storedDesigns.value = designs.map { StoredDesign(it) }
    }

    fun parentOf(id: DesignId): DesignId? = find(id)?.parent

    fun userPromptOf(id: DesignId): String? = find(id)?.userPrompt

    override fun feed(type: ComponentType?): Flow<PagingData<Design>> =
        designsOfFeed(type).map { PagingData.from(it, sourceLoadStates = everythingLoaded) }

    override fun observeFirstOfFeed(type: ComponentType?): Flow<DesignId?> =
        designsOfFeed(type).map { it.firstOrNull()?.id }

    override suspend fun newestOfFeed(count: Int): List<Design> =
        storedDesigns.value.filter { it.isInFeed }.map { it.design }.takeLast(count).reversed()

    override suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult {
        delay(writeMillis)
        if (failsWrites) return FeedWriteResult.Failed
        addedPages += recipes
        addedSources += source
        addAtEndOfFeed(recipes)
        return FeedWriteResult.Written
    }

    override suspend fun startFeedAgain(recipes: List<Recipe>): FeedWriteResult {
        delay(writeMillis)
        if (failsWrites) return FeedWriteResult.Failed
        freshPages += recipes
        storedDesigns.update { stored -> stored.map { it.copy(isInFeed = false) } }
        addAtEndOfFeed(recipes)
        return FeedWriteResult.Written
    }

    override suspend fun design(id: DesignId): Design? = find(id)?.design

    override fun observeDesign(id: DesignId): Flow<Design?> =
        storedDesigns.map { stored -> stored.find { it.design.id == id }?.design }

    override fun observeSavedDesigns(): Flow<List<Design>> = storedDesigns.map { stored ->
        stored.filter { it.design.isSaved }.sortedByDescending { it.saveNumber }.map { it.design }
    }

    override suspend fun save(id: DesignId): DesignWriteResult = setSaved(id, isSaved = true)

    override suspend fun unsave(id: DesignId): DesignWriteResult = setSaved(id, isSaved = false)

    override suspend fun hide(id: DesignId): DesignWriteResult = change(id) { it.copy(isHidden = true) }

    override suspend fun show(id: DesignId): DesignWriteResult = change(id) { it.copy(isHidden = false) }

    override suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult {
        delay(writeMillis)
        if (failsWrites || find(parent) == null) return DesignWriteResult.Failed
        return addSaved(recipe) { it.copy(parent = parent) }
    }

    override suspend fun saveCreated(recipe: Recipe, userPrompt: String): DesignWriteResult {
        delay(writeMillis)
        if (failsWrites) return DesignWriteResult.Failed
        return addSaved(recipe) { it.copy(userPrompt = userPrompt) }
    }

    override suspend fun deleteOldDesigns() {
        deleteOldCount++
    }

    private fun addSaved(recipe: Recipe, complete: (StoredDesign) -> StoredDesign): DesignWriteResult {
        val design = Design(nextId(), recipe, isSaved = true)
        storedDesigns.update { it + complete(StoredDesign(design, saveNumber = ++saveCount, isInFeed = false)) }
        return DesignWriteResult.Written(design.id)
    }

    private fun addAtEndOfFeed(recipes: List<Recipe>) {
        val firstId = nextId().value
        storedDesigns.update { stored ->
            stored + recipes.mapIndexed { index, recipe -> StoredDesign(Design(DesignId(firstId + index), recipe)) }
        }
    }

    private fun designsOfFeed(type: ComponentType?): Flow<List<Design>> = storedDesigns.map { stored ->
        stored.filter { it.isInFeed && !it.isHidden }
            .map { it.design }
            .filter { type == null || typeOf(it) == type }
    }

    private fun typeOf(design: Design): ComponentType? = templates.find { it.id == design.recipe.template }?.type

    private suspend fun setSaved(id: DesignId, isSaved: Boolean): DesignWriteResult =
        change(id) { it.withSaved(isSaved, saveNumber = ++saveCount) }

    private suspend fun change(id: DesignId, change: (StoredDesign) -> StoredDesign): DesignWriteResult {
        delay(writeMillis)
        if (failsWrites) return DesignWriteResult.Failed
        storedDesigns.update { stored -> stored.map { if (it.design.id == id) change(it) else it } }
        return DesignWriteResult.Written(id)
    }

    private fun find(id: DesignId): StoredDesign? = storedDesigns.value.find { it.design.id == id }

    private fun nextId() = DesignId((storedDesigns.value.maxOfOrNull { it.design.id.value } ?: 0) + 1)

    private data class StoredDesign(
        val design: Design,
        val parent: DesignId? = null,
        val userPrompt: String? = null,
        val saveNumber: Int = 0,
        val isHidden: Boolean = false,
        val isInFeed: Boolean = true,
    ) {
        fun withSaved(isSaved: Boolean, saveNumber: Int) =
            copy(design = design.copy(isSaved = isSaved), saveNumber = saveNumber)
    }
}
