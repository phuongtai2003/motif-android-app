package dev.taiphuong.motif.data.design.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.flatMap
import androidx.sqlite.SQLiteException
import dev.taiphuong.motif.core.database.dao.CollectionDao
import dev.taiphuong.motif.core.database.dao.DesignDao
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.entity.FeedRow
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.data.design.mapper.toDesign
import dev.taiphuong.motif.data.design.mapper.toDesigns
import dev.taiphuong.motif.data.design.mapper.toRow
import dev.taiphuong.motif.data.design.mapper.toVersions
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.blocks.readableTokens
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val keptWithoutSave = 30.days
private const val EVERY_AGE = Long.MIN_VALUE

private val feedPaging = PagingConfig(
    pageSize = 20,
    prefetchDistance = 10,
    enablePlaceholders = true,
    initialLoadSize = 40,
    maxSize = 120,
    jumpThreshold = 60,
)

internal class RoomDesignRepository(
    private val designDao: DesignDao,
    private val collectionDao: CollectionDao,
    private val templateRepository: TemplateRepository,
    private val currentTimeMillis: () -> Long,
) : DesignRepository {
    constructor(designDao: DesignDao, collectionDao: CollectionDao, templateRepository: TemplateRepository) :
        this(designDao, collectionDao, templateRepository, { Clock.System.now().toEpochMilliseconds() })

    private val oldestCreatedAt = MutableStateFlow(thirtyDaysAgo())

    override fun feed(type: ComponentType?): Flow<PagingData<Design>> =
        Pager(feedPaging) { designDao.feedPages(type?.name, oldestCreatedAt.value) }.flow
            .map { rows -> rows.flatMap { listOfNotNull(it.toDesign()) } }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeFirstOfFeed(type: ComponentType?): Flow<DesignId?> =
        oldestCreatedAt.flatMapLatest { designDao.observeFirstOfFeed(type?.name, it) }
            .map { id -> id?.let(::DesignId) }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeFeedIds(type: ComponentType?): Flow<List<DesignId>> =
        oldestCreatedAt.flatMapLatest { designDao.observeFeedIds(type?.name, it) }
            .distinctUntilChanged()
            .map { ids -> ids.map(::DesignId) }

    override fun observeFeedNumber(): Flow<Long?> = designDao.observeFeedNumber()

    override suspend fun unseenInFeed(): Int? = try {
        designDao.unseenInFeed(oldestCreatedAt.value)
    } catch (_: SQLiteException) {
        null
    }

    override suspend fun unseenNightlyDesigns(): Int? = try {
        designDao.unseenNightlyDesigns(oldestCreatedAt.value)
    } catch (_: SQLiteException) {
        null
    }

    override fun history(): Flow<PagingData<Design>> =
        Pager(feedPaging) { designDao.historyPages(thirtyDaysAgo()) }.flow
            .map { rows -> rows.flatMap { listOfNotNull(it.toDesign()) } }

    override fun observeHistoryIds(): Flow<List<DesignId>> = designDao.observeHistoryIds(thirtyDaysAgo())
        .distinctUntilChanged()
        .map { ids -> ids.map(::DesignId) }

    override suspend fun newestOfFeed(count: Int): List<Design>? = try {
        designDao.newestOfFeed(count).mapNotNull { it.toDesign() }
    } catch (_: SQLiteException) {
        null
    }

    override suspend fun newestNotHidden(count: Int): List<Design>? = try {
        designDao.newestNotHidden(count).mapNotNull { it.toDesign() }
    } catch (_: SQLiteException) {
        null
    }

    override suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult =
        writeOr(FeedWriteResult.Failed) {
            designDao.insertAtEndOfFeed(newRows(recipes, source))
            FeedWriteResult.Written
        }

    override suspend fun startFeedAgain(recipes: List<Recipe>): FeedWriteResult = writeOr(FeedWriteResult.Failed) {
        designDao.startFeedAgain(newRows(recipes, DesignSource.SHUFFLE))
        FeedWriteResult.Written
    }

    override suspend fun startNewDay(recipes: List<Recipe>): FeedWriteResult = writeOr(FeedWriteResult.Failed) {
        designDao.startNewDay(newRows(recipes, DesignSource.SHUFFLE))
        FeedWriteResult.Written
    }

    override suspend fun markSeen(ids: Set<DesignId>) = writeOr(Unit) {
        designDao.setSeenAt(ids.map { it.value }.toSet(), currentTimeMillis())
    }

    override suspend fun design(id: DesignId): Design? = withContext(Dispatchers.Default) {
        try {
            designDao.design(id.value)?.toDesign()
        } catch (_: SQLiteException) {
            null
        }
    }

    override fun observeDesign(id: DesignId): Flow<Design?> =
        designDao.observeDesign(id.value).map { listOfNotNull(it) }
            .toDesigns(collectionDao.observeCollectionCounts())
            .map { it.firstOrNull() }

    override fun observeVersions(id: DesignId): Flow<List<DesignVersion>> =
        designDao.observeVersions(id.value).toVersions(collectionDao.observeCollectionCounts())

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

    override suspend fun hide(id: DesignId): DesignWriteResult = setHiddenAt(id, currentTimeMillis())

    override suspend fun show(id: DesignId): DesignWriteResult = setHiddenAt(id, hiddenAt = null)

    override suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult =
        writeOr(DesignWriteResult.Failed) {
            val parentRow = designDao.design(parent.value) ?: return DesignWriteResult.Failed
            val type = componentTypeOf(parentRow) ?: return DesignWriteResult.Failed
            val copyId = designDao.insert(copyRow(parentRow, type, recipe))
            DesignWriteResult.Written(DesignId(copyId))
        }

    override suspend fun saveCreated(recipe: Recipe, userPrompt: String): DesignWriteResult =
        writeOr(DesignWriteResult.Failed) {
            val manifest = templateRepository.manifestOf(recipe) ?: return DesignWriteResult.Failed
            val createdId = designDao.insert(createdRow(manifest, recipe, userPrompt))
            DesignWriteResult.Written(DesignId(createdId))
        }

    override suspend fun addRemix(
        of: DesignId,
        remix: Recipe,
        wish: String,
        changedByHand: Recipe?,
    ): DesignWriteResult = writeOr(DesignWriteResult.Failed) {
        val parentRow = designDao.design(of.value) ?: return DesignWriteResult.Failed
        val type = componentTypeOf(parentRow) ?: return DesignWriteResult.Failed
        val newRows = listOfNotNull(
            changedByHand?.let { versionRow(parentRow, type, it, wish = null) },
            versionRow(parentRow, type, remix, wish),
        )
        DesignWriteResult.Written(DesignId(designDao.insertAll(newRows).last()))
    }

    override suspend fun deleteOldDesigns() = writeOr(Unit) {
        designDao.deleteOld(oldestCreatedAt.value)
        oldestCreatedAt.value = EVERY_AGE
    }

    private fun thirtyDaysAgo(): Long = currentTimeMillis() - keptWithoutSave.inWholeMilliseconds

    private suspend fun setHiddenAt(id: DesignId, hiddenAt: Long?): DesignWriteResult =
        writeOr(DesignWriteResult.Failed) {
            designDao.setHiddenAt(id.value, hiddenAt)
            DesignWriteResult.Written(id)
        }

    private fun FeedRow.toDesign(): Design? = design.toDesign()?.copy(collectionCount = collectionCount)

    private suspend fun newRows(recipes: List<Recipe>, source: DesignSource): List<DesignEntity> {
        val now = currentTimeMillis()
        return recipes.map { recipe ->
            val manifest = checkNotNull(templateRepository.manifestOf(recipe)) { "Unknown template ${recipe.template}" }
            recipe.withReadableText(manifest).toRow(manifest.type, source, createdAt = now)
        }
    }

    private fun Recipe.withReadableText(manifest: TemplateManifest): Recipe =
        if (blocks == null) this else copy(tokens = readableTokens(manifest.tokens + tokens))

    private fun componentTypeOf(row: DesignEntity): ComponentType? =
        ComponentType.entries.find { it.name == row.componentType }

    private fun copyRow(parentRow: DesignEntity, type: ComponentType, recipe: Recipe): DesignEntity {
        val now = currentTimeMillis()
        return recipe.toRow(type, DesignSource.EDIT, createdAt = now)
            .copy(title = parentRow.title, parentId = parentRow.id, bookmarkedAt = now)
    }

    private fun versionRow(parentRow: DesignEntity, type: ComponentType, recipe: Recipe, wish: String?): DesignEntity {
        val isRemix = parentRow.source == DesignSource.REMIX.name
        return recipe.toRow(type, DesignSource.REMIX, createdAt = currentTimeMillis()).copy(
            title = parentRow.title,
            parentId = if (isRemix) parentRow.parentId else parentRow.id,
            userPrompt = wish,
        )
    }

    private fun createdRow(manifest: TemplateManifest, recipe: Recipe, userPrompt: String): DesignEntity {
        val now = currentTimeMillis()
        return recipe.withReadableText(manifest).toRow(manifest.type, DesignSource.PROMPT, createdAt = now)
            .copy(userPrompt = userPrompt, bookmarkedAt = now)
    }
}
