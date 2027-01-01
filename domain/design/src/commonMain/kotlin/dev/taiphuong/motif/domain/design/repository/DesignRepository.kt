package dev.taiphuong.motif.domain.design.repository

import androidx.paging.PagingData
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlinx.coroutines.flow.Flow

interface DesignRepository {
    fun feed(type: ComponentType?): Flow<PagingData<Design>>

    fun observeFirstOfFeed(type: ComponentType?): Flow<DesignId?>

    fun observeFeedIds(type: ComponentType?): Flow<List<DesignId>>

    fun observeFeedNumber(): Flow<Long?>

    suspend fun unseenInFeed(): Int?

    suspend fun unseenNightlyDesigns(): Int?

    fun history(): Flow<PagingData<Design>>

    fun observeHistoryIds(): Flow<List<DesignId>>

    suspend fun newestOfFeed(count: Int): List<Design>?

    suspend fun newestNotHidden(count: Int): List<Design>?

    suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult

    suspend fun startFeedAgain(recipes: List<Recipe>): FeedWriteResult

    suspend fun startNewDay(recipes: List<Recipe>): FeedWriteResult

    suspend fun markSeen(ids: Set<DesignId>)

    suspend fun design(id: DesignId): Design?

    fun observeDesign(id: DesignId): Flow<Design?>

    fun observeVersions(id: DesignId): Flow<List<DesignVersion>>

    fun observeSavedDesigns(): Flow<List<Design>>

    suspend fun save(id: DesignId): DesignWriteResult

    suspend fun unsave(id: DesignId): DesignWriteResult

    suspend fun hide(id: DesignId): DesignWriteResult

    suspend fun show(id: DesignId): DesignWriteResult

    suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult

    suspend fun saveCreated(recipe: Recipe, userPrompt: String): DesignWriteResult

    suspend fun addRemix(of: DesignId, remix: Recipe, wish: String, changedByHand: Recipe?): DesignWriteResult

    suspend fun deleteOldDesigns()
}
