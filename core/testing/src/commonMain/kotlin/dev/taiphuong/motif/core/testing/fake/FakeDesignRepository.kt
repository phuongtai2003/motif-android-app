package dev.taiphuong.motif.core.testing.fake

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.VersionKind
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
    private var visitCount = 0
    var failsReads = false
    var failsWrites = false
    var writeMillis = 0L
    var deleteOldCount = 0
        private set
    val addedPages = mutableListOf<List<Recipe>>()
    val addedSources = mutableListOf<DesignSource>()
    val freshPages = mutableListOf<List<Recipe>>()
    val newDayPages = mutableListOf<List<Recipe>>()
    val seenWrites = mutableListOf<Set<DesignId>>()

    fun setDesigns(designs: List<Design>) {
        storedDesigns.value = designs.map { StoredDesign(it) }
    }

    fun parentOf(id: DesignId): DesignId? = find(id)?.parent

    fun userPromptOf(id: DesignId): String? = find(id)?.userPrompt

    override fun feed(type: ComponentType?): Flow<PagingData<Design>> =
        designsOfFeed(type).map { PagingData.from(it, sourceLoadStates = everythingLoaded) }

    override fun observeFirstOfFeed(type: ComponentType?): Flow<DesignId?> =
        designsOfFeed(type).map { it.firstOrNull()?.id }

    override fun observeFeedIds(type: ComponentType?): Flow<List<DesignId>> =
        designsOfFeed(type).map { designs -> designs.map { it.id } }

    override fun observeFeedNumber(): Flow<Long?> = storedDesigns.map { feedNumberOf(it) }

    override suspend fun unseenInFeed(): Int? =
        if (failsReads) null else storedDesigns.value.count { it.isUnseenInFeed }

    override suspend fun unseenNightlyDesigns(): Int? =
        if (failsReads) null else storedDesigns.value.count { it.isUnseenInFeed && it.source == DesignSource.DAILY }

    override fun history(): Flow<PagingData<Design>> =
        designsOfHistory().map { PagingData.from(it, sourceLoadStates = everythingLoaded) }

    override fun observeHistoryIds(): Flow<List<DesignId>> =
        designsOfHistory().map { designs -> designs.map { it.id } }

    override suspend fun newestOfFeed(count: Int): List<Design> =
        newestFirst(storedDesigns.value.filter { it.isInFeed || it.isSeen }).take(count)

    override suspend fun newestNotHidden(count: Int): List<Design>? {
        if (failsReads) return null
        return newestFirst(storedDesigns.value.filter { (it.isInFeed || it.isSeen) && !it.isHidden }).take(count)
    }

    override suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult {
        delay(writeMillis)
        if (failsWrites) return FeedWriteResult.Failed
        addedPages += recipes
        addedSources += source
        addAtEndOfFeed(recipes, source, feedNumber = feedNumberOf(storedDesigns.value) ?: 1)
        return FeedWriteResult.Written
    }

    override suspend fun startFeedAgain(recipes: List<Recipe>): FeedWriteResult {
        delay(writeMillis)
        if (failsWrites) return FeedWriteResult.Failed
        freshPages += recipes
        val feedNumber = nextFeedNumber()
        storedDesigns.update { stored -> stored.map { it.copy(feedNumber = null) } }
        addAtEndOfFeed(recipes, DesignSource.SHUFFLE, feedNumber)
        return FeedWriteResult.Written
    }

    override suspend fun startNewDay(recipes: List<Recipe>): FeedWriteResult {
        delay(writeMillis)
        if (failsWrites) return FeedWriteResult.Failed
        newDayPages += recipes
        val feedNumber = nextFeedNumber()
        storedDesigns.update { stored ->
            stored.map { it.copy(feedNumber = if (it.isInFeed && !it.isSeen) feedNumber else null) }
                .sortedByDescending { it.source == DesignSource.DAILY }
        }
        addAtEndOfFeed(recipes, DesignSource.SHUFFLE, feedNumber)
        return FeedWriteResult.Written
    }

    override suspend fun markSeen(ids: Set<DesignId>) {
        delay(writeMillis)
        if (failsWrites) return
        seenWrites += ids
        val visitNumber = ++visitCount
        storedDesigns.update { stored ->
            stored.map { if (it.design.id in ids) it.copy(visitNumber = visitNumber) else it }
        }
    }

    override suspend fun design(id: DesignId): Design? = find(id)?.design

    override fun observeDesign(id: DesignId): Flow<Design?> =
        storedDesigns.map { stored -> stored.find { it.design.id == id }?.design }

    override fun observeVersions(id: DesignId): Flow<List<DesignVersion>> = storedDesigns.map { stored ->
        val first = stored.find { it.design.id == id }?.firstVersion
        stored.filter { it.firstVersion == first }.map { DesignVersion(it.design, it.versionKind) }
    }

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

    override suspend fun addRemix(
        of: DesignId,
        remix: Recipe,
        wish: String,
        changedByHand: Recipe?,
    ): DesignWriteResult {
        delay(writeMillis)
        val parent = find(of)
        if (failsWrites || parent == null) return DesignWriteResult.Failed
        changedByHand?.let { addVersion(parent, it, wish = null) }
        return DesignWriteResult.Written(addVersion(parent, remix, wish))
    }

    override suspend fun deleteOldDesigns() {
        deleteOldCount++
    }

    private fun newestFirst(stored: List<StoredDesign>): List<Design> =
        stored.map { it.design }.sortedByDescending { it.id.value }

    private fun addSaved(recipe: Recipe, complete: (StoredDesign) -> StoredDesign): DesignWriteResult {
        val design = Design(nextId(), recipe, isSaved = true)
        storedDesigns.update { it + complete(StoredDesign(design, saveNumber = ++saveCount, feedNumber = null)) }
        return DesignWriteResult.Written(design.id)
    }

    private fun addVersion(parent: StoredDesign, recipe: Recipe, wish: String?): DesignId {
        val version = StoredDesign(
            design = Design(nextId(), recipe.copy(title = parent.design.title)),
            parent = parent.firstVersion,
            userPrompt = wish,
            source = DesignSource.REMIX,
            feedNumber = null,
        )
        storedDesigns.update { it + version }
        return version.design.id
    }

    private fun feedNumberOf(stored: List<StoredDesign>): Long? = stored.mapNotNull { it.feedNumber }.maxOrNull()

    private fun nextFeedNumber(): Long = (feedNumberOf(storedDesigns.value) ?: 0) + 1

    private fun addAtEndOfFeed(recipes: List<Recipe>, source: DesignSource, feedNumber: Long) {
        val firstId = nextId().value
        storedDesigns.update { stored ->
            stored + recipes.mapIndexed { index, recipe ->
                StoredDesign(Design(DesignId(firstId + index), recipe), source = source, feedNumber = feedNumber)
            }
        }
    }

    private fun designsOfFeed(type: ComponentType?): Flow<List<Design>> = storedDesigns.map { stored ->
        stored.filter { it.isInFeed && !it.isHidden }
            .map { it.design }
            .filter { type == null || typeOf(it) == type }
    }

    private fun designsOfHistory(): Flow<List<Design>> = storedDesigns.map { stored ->
        stored.filter { it.isSeen && !it.isInFeed && !it.isHidden }
            .sortedWith(compareByDescending<StoredDesign> { it.visitNumber }.thenByDescending { it.design.id.value })
            .map { it.design }
    }

    private fun typeOf(design: Design): ComponentType? =
        design.recipe.blocks?.type ?: templates.find { it.id == design.recipe.template }?.type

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
        val source: DesignSource = DesignSource.SAMPLE,
        val feedNumber: Long? = 1,
        val visitNumber: Int? = null,
    ) {
        private val isRemix: Boolean get() = source == DesignSource.REMIX
        val firstVersion: DesignId? get() = if (isRemix) parent else design.id
        val versionKind: VersionKind
            get() = when {
                !isRemix -> VersionKind.First
                userPrompt == null -> VersionKind.ByHand
                else -> VersionKind.Remix(userPrompt)
            }
        val isInFeed: Boolean get() = feedNumber != null
        val isSeen: Boolean get() = visitNumber != null
        val isUnseenInFeed: Boolean get() = isInFeed && !isHidden && !isSeen

        fun withSaved(isSaved: Boolean, saveNumber: Int) =
            copy(design = design.copy(isSaved = isSaved), saveNumber = saveNumber)
    }
}
