package dev.taiphuong.motif.core.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test

class DesignDaoTest {
    private val database = Room.inMemoryDatabaseBuilder<MotifDatabase>()
        .setDriver(BundledSQLiteDriver())
        .build()
    private val dao = database.designDao()

    @After
    fun closeDatabase() = database.close()

    @Test
    fun `inserted rows are counted`() = runTest {
        dao.insertAll(listOf(designRow(title = "First"), designRow(title = "Second")))

        assertEquals(2, dao.count())
    }

    private fun designRow(title: String, feedId: Long? = 1, position: Long? = 0, hiddenAt: Long? = null) = DesignEntity(
        templateId = "sampler_01",
        componentType = "SAMPLER",
        title = title,
        tokensJson = "{}",
        slotsJson = "{}",
        tagsJson = "[]",
        source = "SAMPLE",
        parentId = null,
        userPrompt = null,
        feedId = feedId,
        position = position,
        createdAt = 0,
        seenAt = null,
        bookmarkedAt = null,
        hiddenAt = hiddenAt,
        thumbnailPath = null,
    )
}
