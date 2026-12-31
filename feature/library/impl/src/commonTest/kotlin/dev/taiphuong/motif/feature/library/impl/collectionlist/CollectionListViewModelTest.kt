package dev.taiphuong.motif.feature.library.impl.collectionlist

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import dev.taiphuong.motif.domain.design.usecase.CreateCollection
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionListViewModelTest {
    private val repository = FakeCollectionRepository()

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `every collection is listed newest first with its number of designs`() = runTest {
        listOf("Music app", "Calm moods", "Travel").forEach { repository.create(it) }
        repository.addDesign(CollectionId(1), DesignId(7))
        repository.addDesign(CollectionId(1), DesignId(8))
        repository.addDesign(CollectionId(2), DesignId(7))

        val state = viewModel().state.value

        assertEquals(
            listOf("Travel" to 0, "Calm moods" to 1, "Music app" to 2),
            state.collections.map { it.name to it.designCount },
        )
        assertFalse(state.isLoading)
    }

    @Test
    fun `without a collection the list is empty and nothing loads`() = runTest {
        assertEquals(CollectionListUiState(isLoading = false), viewModel().state.value)
    }

    @Test
    fun `a good name makes a collection and closes the dialog`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(CollectionListIntent.StartNaming)
        assertTrue(viewModel.state.value.isNamingCollection)

        viewModel.onIntent(CollectionListIntent.Create(" Buttons "))

        assertFalse(viewModel.state.value.isNamingCollection)
        assertEquals(listOf("Buttons"), viewModel.state.value.collections.map { it.name })
    }

    @Test
    fun `a refused name keeps the dialog with the problem and the next time it opens without it`() = runTest {
        repository.create("Music app")
        val viewModel = viewModel()
        viewModel.onIntent(CollectionListIntent.StartNaming)

        viewModel.onIntent(CollectionListIntent.Create("music APP"))

        assertTrue(viewModel.state.value.isNamingCollection)
        assertEquals(
            CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN),
            viewModel.state.value.lastCreateResult,
        )

        viewModel.onIntent(CollectionListIntent.DismissNaming)
        assertFalse(viewModel.state.value.isNamingCollection)

        viewModel.onIntent(CollectionListIntent.StartNaming)
        assertEquals(null, viewModel.state.value.lastCreateResult)
    }

    @Test
    fun `a tap on a collection asks to open it`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(CollectionListIntent.OpenCollection(CollectionId(1)))

        assertEquals(CollectionListEffect.Navigate(CollectionNavKey(CollectionId(1))), viewModel.effects.first())
    }

    @Test
    fun `another view is asked for by its key`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(CollectionListIntent.ShowView(LibraryNavKey))

        assertEquals(CollectionListEffect.ShowView(LibraryNavKey), viewModel.effects.first())
    }

    private fun viewModel() = CollectionListViewModel(repository, CreateCollection(repository))
}
