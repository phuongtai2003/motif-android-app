package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class CreateCollectionTest {
    private val repository = FakeCollectionRepository()
    private val createCollection = CreateCollection(repository)

    @Test
    fun `a good name is stored without the spaces around it`() = runTest {
        val result = createCollection(" Music app ")

        assertEquals(CollectionWriteResult.Written(CollectionId(1)), result)
        assertEquals(listOf("Music app"), storedNames())
    }

    @Test
    fun `a refused name is not stored`() = runTest {
        repository.create("Music app")

        val result = createCollection("music APP")

        assertEquals(CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN), result)
        assertEquals(listOf("Music app"), storedNames())
    }

    @Test
    fun `a name with an invisible character is not stored`() = runTest {
        val result = createCollection("Jazz\u200B")

        assertEquals(CollectionWriteResult.NameRefused(CollectionNameProblem.INVISIBLE_CHARACTER), result)
        assertEquals(emptyList(), storedNames())
    }

    private suspend fun storedNames() = repository.observeCollections().first().map { it.name }
}
