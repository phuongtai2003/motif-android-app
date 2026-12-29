package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class RenameCollectionTest {
    private val musicApp = CollectionId(1)
    private val repository = FakeCollectionRepository()
    private val renameCollection = RenameCollection(repository)

    @Test
    fun `a collection takes its own name in other letters`() = runTest {
        repository.create("music app")
        repository.create("Travel")

        val result = renameCollection(musicApp, " Music App ")

        assertEquals(CollectionWriteResult.Written(musicApp), result)
        assertEquals(listOf("Travel", "Music App"), storedNames())
    }

    @Test
    fun `the name of another collection is refused and nothing changes`() = runTest {
        repository.create("Music app")
        repository.create("Travel")

        val result = renameCollection(musicApp, "travel")

        assertEquals(CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN), result)
        assertEquals(listOf("Travel", "Music app"), storedNames())
    }

    @Test
    fun `a name with an invisible character is refused and nothing changes`() = runTest {
        repository.create("Music app")

        val result = renameCollection(musicApp, "Jazz\u200B")

        assertEquals(CollectionWriteResult.NameRefused(CollectionNameProblem.INVISIBLE_CHARACTER), result)
        assertEquals(listOf("Music app"), storedNames())
    }

    private suspend fun storedNames() = repository.observeCollections().first().map { it.name }
}
