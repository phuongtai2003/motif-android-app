package dev.taiphuong.motif.data.design.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.testing.asPagingSourceFactory
import androidx.sqlite.throwSQLiteException
import dev.taiphuong.motif.core.database.dao.DesignDao
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.entity.FeedRow
import dev.taiphuong.motif.domain.design.model.DesignSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.yield

private const val SQLITE_IOERR = 10
private const val SQLITE_FULL = 13

internal class FakeDesignDao(rows: List<DesignEntity> = emptyList()) : DesignDao {
    private val table = MutableStateFlow(rows)
    val rows: List<DesignEntity> get() = table.value
    var failsReads = false
    var failsWrites = false
    var collectionCountOf: (designId: Long) -> Int = { 0 }
    val feedReads = mutableListOf<List<Long>>()
    private val feedSources = mutableListOf<PagingSource<Int, FeedRow>>()

    override fun feedPages(componentType: String?, oldestCreatedAt: Long): PagingSource<Int, FeedRow> {
        val pages = pagesOf(rowsOfFeed(rows, componentType, oldestCreatedAt))
        return RecordedPages(pages, feedReads).also { feedSources.add(it) }
    }

    override fun historyPages(oldestCreatedAt: Long): PagingSource<Int, FeedRow> =
        pagesOf(rowsOfHistory(rows, oldestCreatedAt))

    override fun observeHistoryIds(oldestCreatedAt: Long): Flow<List<Long>> =
        table.map { rows -> rowsOfHistory(rows, oldestCreatedAt).map { it.id } }

    override fun observeFeedNumber(): Flow<Long?> = table.map { rows -> rows.mapNotNull { it.feedId }.maxOrNull() }

    override suspend fun unseenInFeed(oldestCreatedAt: Long): Int {
        checkReadable()
        return rowsOfFeed(rows, componentType = null, oldestCreatedAt).count { it.seenAt == null }
    }

    override suspend fun unseenNightlyDesigns(oldestCreatedAt: Long): Int {
        checkReadable()
        return rowsOfFeed(rows, componentType = null, oldestCreatedAt)
            .count { it.seenAt == null && it.source == DesignSource.DAILY.name }
    }

    override fun observeFirstOfFeed(componentType: String?, oldestCreatedAt: Long): Flow<Long?> =
        table.map { rows -> rowsOfFeed(rows, componentType, oldestCreatedAt).firstOrNull()?.id }

    override fun observeFeedIds(componentType: String?, oldestCreatedAt: Long): Flow<List<Long>> =
        table.map { rows -> rowsOfFeed(rows, componentType, oldestCreatedAt).map { it.id } }

    override suspend fun newestOfFeed(count: Int): List<DesignEntity> {
        checkReadable()
        return rows.filter { it.feedId != null || it.seenAt != null }.sortedByDescending { it.id }.take(count)
    }

    override suspend fun newestNotHidden(count: Int): List<DesignEntity> =
        newestOfFeed(count = Int.MAX_VALUE).filter { it.hiddenAt == null }.take(count)

    override suspend fun emptyFeed() {
        checkWritable()
        write { rows -> rows.map { it.copy(feedId = null, position = null) } }
    }

    override suspend fun takeSeenOutOfFeed() {
        checkWritable()
        write { rows -> rows.map { if (it.seenAt == null) it else it.copy(feedId = null, position = null) } }
    }

    override suspend fun setFeedId(feedId: Long) {
        checkWritable()
        write { rows -> rows.map { if (it.feedId == null) it else it.copy(feedId = feedId) } }
    }

    override suspend fun moveDailyFirst(feedId: Long, places: Long) {
        checkWritable()
        write { rows ->
            rows.map { row ->
                val isMoved = row.feedId == feedId && row.source == DesignSource.DAILY.name
                if (isMoved) row.copy(position = row.position?.minus(places)) else row
            }
        }
    }

    override suspend fun highestFeedId(): Long? = rows.mapNotNull { it.feedId }.maxOrNull()

    override suspend fun highestPosition(feedId: Long): Long? =
        rows.filter { it.feedId == feedId }.mapNotNull { it.position }.maxOrNull()

    override fun observeDesign(id: Long): Flow<DesignEntity?> = table.map { rows -> rows.find { it.id == id } }

    override suspend fun insertAll(designs: List<DesignEntity>): List<Long> {
        checkWritable()
        val firstId = nextId(rows)
        val newRows = designs.mapIndexed { index, design -> design.copy(id = firstId + index) }
        write { it + newRows }
        return newRows.map { it.id }
    }

    override fun observeVersions(id: Long): Flow<List<DesignEntity>> = table.map { rows ->
        val first = rows.find { it.id == id }?.let { if (it.isRemix) it.parentId else it.id }
        rows.filter { it.id == first || (it.isRemix && it.parentId == first) }.sortedBy { it.id }
    }

    override fun observeSaved(): Flow<List<DesignEntity>> = table.map { rows ->
        rows.filter { it.bookmarkedAt != null }.sortedByDescending { it.bookmarkedAt }
    }

    override suspend fun design(id: Long): DesignEntity? {
        checkReadable()
        return rows.find { it.id == id }
    }

    override suspend fun setBookmarkedAt(id: Long, bookmarkedAt: Long?) {
        checkWritable()
        write { rows -> rows.map { if (it.id == id) it.copy(bookmarkedAt = bookmarkedAt) else it } }
    }

    override suspend fun setHiddenAt(id: Long, hiddenAt: Long?) {
        checkWritable()
        write { rows -> rows.map { if (it.id == id) it.copy(hiddenAt = hiddenAt) else it } }
    }

    override suspend fun setSeenAt(ids: Set<Long>, seenAt: Long) {
        checkWritable()
        write { rows -> rows.map { if (it.id in ids) it.copy(seenAt = seenAt) else it } }
    }

    override suspend fun deleteOld(oldestCreatedAt: Long) {
        checkWritable()
        write { rows -> rows.filter { it.isKept(rows, oldestCreatedAt) } }
    }

    override suspend fun insert(design: DesignEntity): Long {
        checkWritable()
        val id = nextId(rows)
        write { it + design.copy(id = id) }
        return id
    }

    fun checkWritable() {
        if (failsWrites) throwSQLiteException(SQLITE_FULL, "the disk is full")
    }

    private fun checkReadable() {
        if (failsReads) throwSQLiteException(SQLITE_IOERR, "disk I/O error")
    }

    private fun write(change: (List<DesignEntity>) -> List<DesignEntity>) {
        table.update(change)
        feedSources.forEach { it.invalidate() }
    }

    private fun pagesOf(rows: List<DesignEntity>): PagingSource<Int, FeedRow> =
        rows.map { FeedRow(it, collectionCountOf(it.id)) }.asPagingSourceFactory().invoke()

    private fun rowsOfFeed(rows: List<DesignEntity>, componentType: String?, oldestCreatedAt: Long) =
        rows.filter { it.feedId != null && it.hiddenAt == null }
            .filter { componentType == null || it.componentType == componentType }
            .filter { it.isKept(rows, oldestCreatedAt) }

    private fun rowsOfHistory(rows: List<DesignEntity>, oldestCreatedAt: Long) =
        rows.filter { it.seenAt != null && it.feedId == null && it.hiddenAt == null }
            .filter { it.createdAt >= oldestCreatedAt }
            .sortedWith(compareByDescending(DesignEntity::seenAt).thenByDescending { it.id })

    private fun DesignEntity.isKept(rows: List<DesignEntity>, oldestCreatedAt: Long): Boolean =
        createdAt >= oldestCreatedAt || bookmarkedAt != null ||
            rows.any { it.bookmarkedAt != null && it.parentId == id }

    private val DesignEntity.isRemix: Boolean get() = source == DesignSource.REMIX.name

    private fun nextId(rows: List<DesignEntity>): Long = (rows.maxOfOrNull { it.id } ?: 0) + 1
}

private class RecordedPages(
    private val pages: PagingSource<Int, FeedRow>,
    private val reads: MutableList<List<Long>>,
) : PagingSource<Int, FeedRow>() {
    override val jumpingSupported: Boolean get() = pages.jumpingSupported

    override fun getRefreshKey(state: PagingState<Int, FeedRow>): Int? = pages.getRefreshKey(state)

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, FeedRow> {
        yield()
        val result = pages.load(params)
        if (result is LoadResult.Page) reads.add(result.data.map { it.design.id })
        return result
    }
}
