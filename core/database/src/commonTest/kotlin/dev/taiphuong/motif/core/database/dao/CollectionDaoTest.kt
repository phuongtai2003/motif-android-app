package dev.taiphuong.motif.core.database.dao

import androidx.room3.Room
import androidx.sqlite.SQLiteException
import app.cash.turbine.test
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.CollectionRow
import dev.taiphuong.motif.core.database.entity.DesignCollectionCount
import dev.taiphuong.motif.core.database.testDriver
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private const val UNKNOWN_ID = 99L

class CollectionDaoTest {
    private val database = Room.inMemoryDatabaseBuilder<MotifDatabase>()
        .setDriver(testDriver())
        .build()
    private val dao = database.collectionDao()
    private val designDao = database.designDao()

    @AfterTest
    fun closeDatabase() = database.close()

    @Test
    fun `the newest collection comes first each with its number of designs`() = runTest {
        val designs = List(3) { insertDesign("Design $it") }
        val old = insertCollection("Old", createdAt = 10)
        insertCollection("Empty", createdAt = 20)
        val new = insertCollection("New", createdAt = 20)
        designs.forEach { add(it, to = old) }
        add(designs.first(), to = new)

        val collections = dao.observeCollections().first().map { it.name to it.designCount }

        assertEquals(listOf("New" to 1, "Empty" to 0, "Old" to 3), collections)
    }

    @Test
    fun `one collection is found by its id and an unknown id gives none`() = runTest {
        val id = insertCollection("Music app")
        add(insertDesign("Design"), to = id)

        assertEquals(CollectionRow(id, "Music app", designCount = 1), dao.observeCollection(id).first())
        assertNull(dao.observeCollection(UNKNOWN_ID).first())
    }

    @Test
    fun `the last added design comes first and the newer row when two were added at the same time`() = runTest {
        val collection = insertCollection("Music app")
        val other = insertCollection("Other")
        add(insertDesign("Added last"), to = collection, addedAt = 30)
        add(insertDesign("Added first"), to = collection, addedAt = 10)
        add(insertDesign("Added first, newer row"), to = collection, addedAt = 10)
        add(insertDesign("In the other collection"), to = other, addedAt = 40)

        val titles = dao.observeDesigns(collection).first().map { it.title }

        assertEquals(listOf("Added last", "Added first, newer row", "Added first"), titles)
    }

    @Test
    fun `a design answers its collections and each design in a collection how many it has`() = runTest {
        val inTwo = insertDesign("In two")
        val inOne = insertDesign("In one")
        val inNone = insertDesign("In none")
        val first = insertCollection("First")
        val second = insertCollection("Second")
        add(inTwo, to = first)
        add(inTwo, to = second)
        add(inOne, to = second)

        assertEquals(setOf(first, second), dao.observeCollectionIds(inTwo).first().toSet())
        assertEquals(emptyList(), dao.observeCollectionIds(inNone).first())
        assertEquals(
            setOf(DesignCollectionCount(inTwo, 2), DesignCollectionCount(inOne, 1)),
            dao.observeCollectionCounts().first().toSet(),
        )
    }

    @Test
    fun `an added and a removed design reach the observer of the collections`() = runTest {
        val collection = insertCollection("Music app")
        val design = insertDesign("Design")

        dao.observeCollections().test {
            assertEquals(listOf(0), awaitItem().map { it.designCount })

            add(design, to = collection)
            assertEquals(listOf(1), awaitItem().map { it.designCount })

            dao.removeDesign(collection, design)
            assertEquals(listOf(0), awaitItem().map { it.designCount })
        }
    }

    @Test
    fun `the table refuses a name that differs only in upper and lower case`() = runTest {
        insertCollection("Music app")

        assertFailsWith<SQLiteException> { insertCollection("music APP") }
        assertEquals(listOf("Music app"), dao.observeCollections().first().map { it.name })
    }

    @Test
    fun `a rename changes the name only`() = runTest {
        val renamed = insertCollection("Music app", createdAt = 10)
        val other = insertCollection("Other", createdAt = 20)
        add(insertDesign("Design"), to = renamed)

        dao.rename(renamed, "music APP")

        assertEquals(
            listOf(
                CollectionRow(other, "Other", designCount = 0),
                CollectionRow(renamed, "music APP", designCount = 1),
            ),
            dao.observeCollections().first(),
        )
    }

    @Test
    fun `a deleted collection leaves its designs saved`() = runTest {
        val design = insertDesign("Design")
        val deleted = insertCollection("Deleted")
        val kept = insertCollection("Kept")
        add(design, to = deleted, addedAt = 5)
        add(design, to = kept)

        dao.delete(deleted)

        assertEquals(listOf(kept), dao.observeCollectionIds(design).first())
        assertEquals(5, bookmarkedAt(design))
    }

    @Test
    fun `a design that is not saved gets a save mark with the time it was added`() = runTest {
        val design = insertDesign("Design")
        val collection = insertCollection("Music app")

        add(design, to = collection, addedAt = 5)

        assertEquals(listOf(collection), dao.observeCollectionIds(design).first())
        assertEquals(5, bookmarkedAt(design))
    }

    @Test
    fun `a saved design keeps the time of its save mark`() = runTest {
        val design = insertDesign("Design", bookmarkedAt = 1)

        add(design, to = insertCollection("Music app"), addedAt = 5)

        assertEquals(1, bookmarkedAt(design))
    }

    @Test
    fun `a second add of the same design changes nothing`() = runTest {
        val collection = insertCollection("Music app")
        val addedTwice = insertDesign("Added twice")
        add(addedTwice, to = collection, addedAt = 5)
        add(insertDesign("Added once"), to = collection, addedAt = 6)

        add(addedTwice, to = collection, addedAt = 7)

        assertEquals(listOf("Added once", "Added twice"), dao.observeDesigns(collection).first().map { it.title })
        assertEquals(5, bookmarkedAt(addedTwice))
    }

    @Test
    fun `a design that can't be added gets no save mark`() = runTest {
        val design = insertDesign("Design")

        assertFailsWith<SQLiteException> { add(design, to = UNKNOWN_ID) }
        assertNull(bookmarkedAt(design))
    }

    @Test
    fun `a design that loses its save mark leaves every collection`() = runTest {
        val design = insertDesign("Design")
        val other = insertDesign("Other")
        val collection = insertCollection("Music app")
        add(design, to = collection)
        add(design, to = insertCollection("Second"))
        add(other, to = collection, addedAt = 5)

        dao.unsaveAndLeaveCollections(design)

        assertEquals(emptyList(), dao.observeCollectionIds(design).first())
        assertNull(bookmarkedAt(design))
        assertEquals(listOf(collection), dao.observeCollectionIds(other).first())
        assertEquals(5, bookmarkedAt(other))
    }

    private suspend fun insertDesign(title: String, bookmarkedAt: Long? = null): Long =
        designDao.insert(designRow(title = title, bookmarkedAt = bookmarkedAt))

    private suspend fun insertCollection(name: String, createdAt: Long = 0): Long =
        dao.insert(CollectionEntity(name = name, createdAt = createdAt))

    private suspend fun add(design: Long, to: Long, addedAt: Long = 0) =
        dao.addAndSaveDesign(CollectionDesignEntity(collectionId = to, designId = design, addedAt = addedAt))

    private suspend fun bookmarkedAt(design: Long): Long? = designDao.design(design)?.bookmarkedAt
}
