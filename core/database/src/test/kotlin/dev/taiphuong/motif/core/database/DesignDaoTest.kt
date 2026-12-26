package dev.taiphuong.motif.core.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.cash.turbine.test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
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
    fun `the feed holds the rows of a feed that are not hidden, by feed and position`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Feed 2, position 0", feedId = 2, position = 0),
                designRow(title = "Feed 1, position 1", feedId = 1, position = 1),
                designRow(title = "Hidden", feedId = 1, position = 2, hiddenAt = 5),
                designRow(title = "Not in a feed", feedId = null, position = null),
                designRow(title = "Feed 1, position 0", feedId = 1, position = 0),
            ),
        )

        val titles = dao.observeFeed().first().map { it.title }

        assertEquals(listOf("Feed 1, position 0", "Feed 1, position 1", "Feed 2, position 0"), titles)
    }

    @Test
    fun `a new row reaches the observer of the feed`() = runTest {
        dao.observeFeed().test {
            assertEquals(emptyList(), awaitItem())

            dao.insertAll(listOf(designRow(title = "New")))

            assertEquals(listOf("New"), awaitItem().map { it.title })
        }
    }

    @Test
    fun `a design is found by its id`() = runTest {
        dao.insertAll(listOf(designRow(title = "First"), designRow(title = "Second")))
        val second = dao.observeFeed().first().single { it.title == "Second" }

        assertEquals(second, dao.observeDesign(second.id).first())
    }

    @Test
    fun `an unknown id gives no design`() = runTest {
        dao.insertAll(listOf(designRow(title = "First")))

        assertNull(dao.observeDesign(id = 99).first())
    }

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
