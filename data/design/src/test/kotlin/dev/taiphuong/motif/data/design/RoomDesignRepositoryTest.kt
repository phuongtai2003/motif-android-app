package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.database.DesignEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.DesignSource
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class RoomDesignRepositoryTest {
    private val firstRow = row(id = 4, title = "Tidal Glass")
    private val secondRow = row(id = 2, title = "Lemon Press")
    private val unreadableRow = row(id = 3, title = "Broken").copy(tokensJson = "{")
    private val repository = RoomDesignRepository(FakeDesignDao(listOf(firstRow, unreadableRow, secondRow)))

    @Test
    fun `the readable rows come back as designs in the order of the feed`() = runTest {
        val titles = repository.observeDesigns().first().map { it.title }

        assertEquals(listOf("Tidal Glass", "Lemon Press"), titles)
    }

    @Test
    fun `a design is found by its id`() = runTest {
        assertEquals("Lemon Press", repository.observeDesign(DesignId(2)).first()?.title)
    }

    @Test
    fun `an unknown id gives no design`() = runTest {
        assertNull(repository.observeDesign(DesignId(99)).first())
    }

    @Test
    fun `a row that can't be read gives no design`() = runTest {
        assertNull(repository.observeDesign(DesignId(3)).first())
    }

    private fun row(id: Long, title: String): DesignEntity = sampleRecipes.first().copy(title = title)
        .toRow(ComponentType.CARD, DesignSource.SAMPLE, createdAt = 0)
        .copy(id = id)
}
