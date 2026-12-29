package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.data.design.mapper.toRow
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private const val NOW = 1_800_000_000_000

class RoomCollectionRepositoryTest {
    private val music = CollectionId(1)
    private val travel = CollectionId(2)
    private val tidalGlass = DesignId(4)
    private val lemonPress = DesignId(5)
    private val designDao = FakeDesignDao(listOf(row(tidalGlass, "Tidal Glass"), row(lemonPress, "Lemon Press")))
    private val collectionDao = FakeCollectionDao(designDao)
    private var now = NOW
    private val repository = RoomCollectionRepository(collectionDao, currentTimeMillis = { now })

    @Test
    fun `a new collection has the time of now and answers its id`() = runTest {
        val result = repository.create("Music app")

        assertEquals(CollectionWriteResult.Written(music), result)
        assertEquals(listOf(CollectionEntity(id = 1, name = "Music app", createdAt = NOW)), collectionDao.collections)
    }

    @Test
    fun `the collections come back in the order of the table with their numbers of designs`() = runTest {
        createMusicAndTravel()
        repository.addDesign(music, tidalGlass)

        assertEquals(
            listOf(DesignCollection(travel, "Travel", 0), DesignCollection(music, "Music app", 1)),
            repository.observeCollections().first(),
        )
        assertEquals(DesignCollection(music, "Music app", 1), repository.observeCollection(music).first())
        assertNull(repository.observeCollection(CollectionId(99)).first())
    }

    @Test
    fun `the designs of a collection come back in the order of the table and are saved and with their collections`() =
        runTest {
            createMusicAndTravel()
            repository.addDesign(travel, tidalGlass)
            repository.addDesign(music, tidalGlass)
            now++
            repository.addDesign(music, lemonPress)

            val designs = repository.observeDesigns(music).first()

            assertEquals(listOf(lemonPress, tidalGlass), designs.map { it.id })
            assertEquals(listOf(true, true), designs.map { it.isSaved })
            assertEquals(listOf(1, 2), designs.map { it.collectionCount })
        }

    @Test
    fun `a design answers its collections`() = runTest {
        createMusicAndTravel()
        repository.addDesign(music, tidalGlass)
        repository.addDesign(travel, tidalGlass)

        assertEquals(setOf(music, travel), repository.observeCollectionsOf(tidalGlass).first())
        assertEquals(emptySet(), repository.observeCollectionsOf(lemonPress).first())
    }

    @Test
    fun `an added design gets one time for its collection and its save mark`() = runTest {
        repository.create("Music app")
        now++

        val result = repository.addDesign(music, tidalGlass)

        assertEquals(CollectionWriteResult.Written(music), result)
        assertEquals(listOf(CollectionDesignEntity(collectionId = 1, designId = 4, addedAt = now)), collectionDao.pairs)
        assertEquals(now, designDao.design(4)?.bookmarkedAt)
    }

    @Test
    fun `a rename and a removed design and a delete answer the id of the collection`() = runTest {
        createMusicAndTravel()
        repository.addDesign(music, tidalGlass)

        val results = listOf(
            repository.rename(music, "Songs"),
            repository.removeDesign(music, tidalGlass),
            repository.delete(travel),
        )

        assertEquals(listOf(music, music, travel).map { CollectionWriteResult.Written(it) }, results)
        assertEquals(listOf(DesignCollection(music, "Songs", 0)), repository.observeCollections().first())
    }

    @Test
    fun `a write that the database refuses fails and changes nothing`() = runTest {
        repository.create("Music app")
        repository.addDesign(music, tidalGlass)
        val collectionsBefore = collectionDao.collections
        val pairsBefore = collectionDao.pairs
        val designsBefore = designDao.rows
        designDao.failsWrites = true

        val results = listOf(
            repository.create("Travel"),
            repository.rename(music, "Songs"),
            repository.delete(music),
            repository.addDesign(music, lemonPress),
            repository.removeDesign(music, tidalGlass),
        )

        assertEquals(List(5) { CollectionWriteResult.Failed }, results)
        assertEquals(collectionsBefore, collectionDao.collections)
        assertEquals(pairsBefore, collectionDao.pairs)
        assertEquals(designsBefore, designDao.rows)
    }

    private suspend fun createMusicAndTravel() {
        repository.create("Music app")
        repository.create("Travel")
    }

    private fun row(id: DesignId, title: String) = sampleRecipes.first().copy(title = title)
        .toRow(ComponentType.LIST, DesignSource.SAMPLE, createdAt = 0)
        .copy(id = id.value)
}
