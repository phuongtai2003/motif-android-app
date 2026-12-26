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

    @Test
    fun `a row is saved from the time it gets until the time is taken away`() = runTest {
        dao.insertAll(listOf(designRow(title = "Saved"), designRow(title = "Not saved")))
        val id = dao.observeFeed().first().single { it.title == "Saved" }.id

        dao.observeSaved().test {
            assertEquals(emptyList(), awaitItem())

            dao.setBookmarkedAt(id, bookmarkedAt = 5)
            assertEquals(listOf("Saved" to 5L), awaitItem().map { it.title to it.bookmarkedAt })

            dao.setBookmarkedAt(id, bookmarkedAt = null)
            assertEquals(emptyList(), awaitItem())
        }
    }

    @Test
    fun `the last saved row comes first, and the newer row when two were saved at the same time`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Saved second", bookmarkedAt = 20),
                designRow(title = "Saved last", bookmarkedAt = 30),
                designRow(title = "Saved first", bookmarkedAt = 10),
                designRow(title = "Saved second, newer row", bookmarkedAt = 20),
            ),
        )

        val titles = dao.observeSaved().first().map { it.title }

        assertEquals(listOf("Saved last", "Saved second, newer row", "Saved second", "Saved first"), titles)
    }

    @Test
    fun `an insert answers the id of the new row`() = runTest {
        dao.insertAll(listOf(designRow(title = "First")))

        val id = dao.insert(designRow(title = "New"))

        assertEquals("New", dao.observeDesign(id).first()?.title)
    }

    @Test
    fun `a row is read once by its id, and an unknown id gives nothing`() = runTest {
        dao.insertAll(listOf(designRow(title = "First")))
        val first = dao.observeFeed().first().single()

        assertEquals(first, dao.design(first.id))
        assertNull(dao.design(id = 99))
    }

    private fun designRow(
        title: String,
        feedId: Long? = 1,
        position: Long? = 0,
        bookmarkedAt: Long? = null,
        hiddenAt: Long? = null,
    ) = DesignEntity(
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
        bookmarkedAt = bookmarkedAt,
        hiddenAt = hiddenAt,
        thumbnailPath = null,
    )
}
