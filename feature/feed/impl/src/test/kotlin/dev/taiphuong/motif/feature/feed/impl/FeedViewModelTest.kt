package dev.taiphuong.motif.feature.feed.impl

import app.cash.turbine.test
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.FakeDesignRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.domain.design.Design
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.test.runTest
import org.junit.Rule

class FeedViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tidalGlass = Design(DesignId(1), "Tidal Glass")
    private val slowHarbor = Design(DesignId(2), "Slow Harbor")

    @Test
    fun `the state shows the designs from the repository`() = runTest {
        val viewModel = FeedViewModel(FakeDesignRepository(listOf(tidalGlass, slowHarbor)))

        val state = viewModel.state.value
        assertEquals(listOf(tidalGlass, slowHarbor), state.designs)
        assertFalse(state.isLoading)
    }

    @Test
    fun `the state follows changes in the repository`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass))
        val viewModel = FeedViewModel(repository)

        viewModel.state.test {
            assertEquals(listOf(tidalGlass), awaitItem().designs)
            repository.setDesigns(listOf(tidalGlass, slowHarbor))
            assertEquals(listOf(tidalGlass, slowHarbor), awaitItem().designs)
        }
    }
}
