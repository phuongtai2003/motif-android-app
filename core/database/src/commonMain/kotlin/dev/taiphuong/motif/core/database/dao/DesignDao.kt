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

    @Query("SELECT * FROM designs WHERE feedId IS NOT NULL ORDER BY feedId DESC, position DESC LIMIT :count")
    suspend fun newestOfFeed(count: Int): List<DesignEntity>

    @Transaction
    suspend fun insertAtEndOfFeed(designs: List<DesignEntity>) {
        val feedId = highestFeedId() ?: FIRST_FEED
        val firstPosition = highestPosition(feedId)?.plus(1) ?: 0
        insertAll(
            designs.mapIndexed { index, design ->
                design.copy(feedId = feedId, position = firstPosition + index)
            },
        )
    }

    @Transaction
    suspend fun startFeedAgain(designs: List<DesignEntity>) {
        emptyFeed()
        insertAtEndOfFeed(designs)
    }

    @Query("UPDATE designs SET feedId = NULL, position = NULL WHERE feedId IS NOT NULL")
    suspend fun emptyFeed()

    @Query("SELECT MAX(feedId) FROM designs")
    suspend fun highestFeedId(): Long?

    @Query("SELECT MAX(position) FROM designs WHERE feedId = :feedId")
    suspend fun highestPosition(feedId: Long): Long?

    @Query("SELECT * FROM designs WHERE id = :id")
    fun observeDesign(id: Long): Flow<DesignEntity?>

    @Insert
    suspend fun insertAll(designs: List<DesignEntity>)

    @Query("SELECT * FROM designs WHERE bookmarkedAt IS NOT NULL ORDER BY bookmarkedAt DESC, id DESC")
    fun observeSaved(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id")
    suspend fun design(id: Long): DesignEntity?

    @Query("UPDATE designs SET bookmarkedAt = :bookmarkedAt WHERE id = :id")
    suspend fun setBookmarkedAt(id: Long, bookmarkedAt: Long?)

    @Query("UPDATE designs SET hiddenAt = :hiddenAt WHERE id = :id")
    suspend fun setHiddenAt(id: Long, hiddenAt: Long?)

    @Query("DELETE FROM designs WHERE NOT $IS_KEPT")
    suspend fun deleteOld(oldestCreatedAt: Long)

    @Insert
    suspend fun insert(design: DesignEntity): Long
}
