package dev.taiphuong.motif.core.database.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.entity.FeedRow
import kotlinx.coroutines.flow.Flow

private const val FIRST_FEED = 1L
private const val IS_KEPT = """
    (createdAt >= :oldestCreatedAt OR bookmarkedAt IS NOT NULL OR EXISTS (
        SELECT 1 FROM designs AS copies WHERE copies.parentId = designs.id AND copies.bookmarkedAt IS NOT NULL
    ))
"""
private const val FIRST_VERSION = """
    (SELECT CASE source WHEN 'REMIX' THEN parentId ELSE id END FROM designs WHERE id = :id)
"""

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface DesignDao {
    @Query(
        """
        SELECT designs.*,
            (SELECT COUNT(*) FROM collection_designs WHERE collection_designs.designId = designs.id) AS collectionCount
        FROM designs
        WHERE feedId IS NOT NULL AND hiddenAt IS NULL AND (:componentType IS NULL OR componentType = :componentType)
            AND $IS_KEPT
        ORDER BY feedId, position
        """,
    )
    fun feedPages(componentType: String?, oldestCreatedAt: Long): PagingSource<Int, FeedRow>

    @Query(
        """
        SELECT id FROM designs
        WHERE feedId IS NOT NULL AND hiddenAt IS NULL AND (:componentType IS NULL OR componentType = :componentType)
            AND $IS_KEPT
        ORDER BY feedId, position
        LIMIT 1
        """,
    )
    fun observeFirstOfFeed(componentType: String?, oldestCreatedAt: Long): Flow<Long?>

    @Query(
        """
        SELECT id FROM designs
        WHERE feedId IS NOT NULL AND hiddenAt IS NULL AND (:componentType IS NULL OR componentType = :componentType)
            AND $IS_KEPT
        ORDER BY feedId, position
        """,
    )
    fun observeFeedIds(componentType: String?, oldestCreatedAt: Long): Flow<List<Long>>

    @Query("SELECT MAX(feedId) FROM designs")
    fun observeFeedNumber(): Flow<Long?>

    @Query(
        """
        SELECT COUNT(*) FROM designs
        WHERE feedId IS NOT NULL AND hiddenAt IS NULL AND seenAt IS NULL AND $IS_KEPT
        """,
    )
    suspend fun unseenInFeed(oldestCreatedAt: Long): Int

    @Query(
        """
        SELECT COUNT(*) FROM designs
        WHERE feedId IS NOT NULL AND hiddenAt IS NULL AND seenAt IS NULL AND source = 'DAILY' AND $IS_KEPT
        """,
    )
    suspend fun unseenNightlyDesigns(oldestCreatedAt: Long): Int

    @Query(
        """
        SELECT designs.*,
            (SELECT COUNT(*) FROM collection_designs WHERE collection_designs.designId = designs.id) AS collectionCount
        FROM designs
        WHERE seenAt IS NOT NULL AND feedId IS NULL AND hiddenAt IS NULL AND createdAt >= :oldestCreatedAt
        ORDER BY seenAt DESC, id DESC
        """,
    )
    fun historyPages(oldestCreatedAt: Long): PagingSource<Int, FeedRow>

    @Query(
        """
        SELECT id FROM designs
        WHERE seenAt IS NOT NULL AND feedId IS NULL AND hiddenAt IS NULL AND createdAt >= :oldestCreatedAt
        ORDER BY seenAt DESC, id DESC
        """,
    )
    fun observeHistoryIds(oldestCreatedAt: Long): Flow<List<Long>>

    @Query("SELECT * FROM designs WHERE feedId IS NOT NULL OR seenAt IS NOT NULL ORDER BY id DESC LIMIT :count")
    suspend fun newestOfFeed(count: Int): List<DesignEntity>

    @Query(
        """
        SELECT * FROM designs
        WHERE (feedId IS NOT NULL OR seenAt IS NOT NULL) AND hiddenAt IS NULL
        ORDER BY id DESC
        LIMIT :count
        """,
    )
    suspend fun newestNotHidden(count: Int): List<DesignEntity>

    @Transaction
    suspend fun insertAtEndOfFeed(designs: List<DesignEntity>) =
        insertAtEndOfFeed(designs, feedId = highestFeedId() ?: FIRST_FEED)

    suspend fun insertAtEndOfFeed(designs: List<DesignEntity>, feedId: Long) {
        val firstPosition = highestPosition(feedId)?.plus(1) ?: 0
        insertAll(
            designs.mapIndexed { index, design ->
                design.copy(feedId = feedId, position = firstPosition + index)
            },
        )
    }

    @Transaction
    suspend fun startFeedAgain(designs: List<DesignEntity>) {
        val feedId = nextFeedId()
        emptyFeed()
        insertAtEndOfFeed(designs, feedId)
    }

    @Transaction
    suspend fun startNewDay(designs: List<DesignEntity>) {
        val feedId = nextFeedId()
        takeSeenOutOfFeed()
        setFeedId(feedId)
        moveDailyFirst(feedId, places = highestPosition(feedId)?.plus(1) ?: 0)
        insertAtEndOfFeed(designs, feedId)
    }

    suspend fun nextFeedId(): Long = highestFeedId()?.plus(1) ?: FIRST_FEED

    @Query("UPDATE designs SET feedId = NULL, position = NULL WHERE feedId IS NOT NULL")
    suspend fun emptyFeed()

    @Query("UPDATE designs SET feedId = NULL, position = NULL WHERE feedId IS NOT NULL AND seenAt IS NOT NULL")
    suspend fun takeSeenOutOfFeed()

    @Query("UPDATE designs SET feedId = :feedId WHERE feedId IS NOT NULL")
    suspend fun setFeedId(feedId: Long)

    @Query("UPDATE designs SET position = position - :places WHERE feedId = :feedId AND source = 'DAILY'")
    suspend fun moveDailyFirst(feedId: Long, places: Long)

    @Query("SELECT MAX(feedId) FROM designs")
    suspend fun highestFeedId(): Long?

    @Query("SELECT MAX(position) FROM designs WHERE feedId = :feedId")
    suspend fun highestPosition(feedId: Long): Long?

    @Query("SELECT * FROM designs WHERE id = :id")
    fun observeDesign(id: Long): Flow<DesignEntity?>

    @Insert
    suspend fun insertAll(designs: List<DesignEntity>): List<Long>

    @Query(
        """
        SELECT * FROM designs
        WHERE id = $FIRST_VERSION OR (parentId = $FIRST_VERSION AND source = 'REMIX')
        ORDER BY id
        """,
    )
    fun observeVersions(id: Long): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE bookmarkedAt IS NOT NULL ORDER BY bookmarkedAt DESC, id DESC")
    fun observeSaved(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id")
    suspend fun design(id: Long): DesignEntity?

    @Query("UPDATE designs SET bookmarkedAt = :bookmarkedAt WHERE id = :id")
    suspend fun setBookmarkedAt(id: Long, bookmarkedAt: Long?)

    @Query("UPDATE designs SET hiddenAt = :hiddenAt WHERE id = :id")
    suspend fun setHiddenAt(id: Long, hiddenAt: Long?)

    @Query("UPDATE designs SET seenAt = :seenAt WHERE id IN (:ids)")
    suspend fun setSeenAt(ids: Set<Long>, seenAt: Long)

    @Query("DELETE FROM designs WHERE NOT $IS_KEPT")
    suspend fun deleteOld(oldestCreatedAt: Long)

    @Insert
    suspend fun insert(design: DesignEntity): Long
}
