package dev.taiphuong.motif.feature.feed.impl

import app.cash.turbine.test
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.FakeDesignRepository
import dev.taiphuong.motif.core.testing.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.Design
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class FeedViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val buttonTemplate = musicCard03.copy(id = "button_01", type = ComponentType.BUTTON)
    private val templates = FakeTemplateRepository(listOf(musicCard03, buttonTemplate))

    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val lemonPress = sampleDesign(2, "Lemon Press").withTemplate(buttonTemplate.id)
    private val tidalGlassCard = FeedCard(DesignId(1), "Tidal Glass", ComponentType.CARD)
    private val lemonPressCard = FeedCard(DesignId(2), "Lemon Press", ComponentType.BUTTON)

    @Test
    fun `each design becomes a card with the type of its template`() = runTest {
        val viewModel = FeedViewModel(FakeDesignRepository(listOf(tidalGlass, lemonPress)), templates)

        val state = viewModel.state.value
        assertEquals(listOf(tidalGlassCard, lemonPressCard), state.cards)
        assertFalse(state.isLoading)
    }

    @Test
    fun `a design whose template does not exist has no card`() = runTest {
        val lostDesign = sampleDesign(3, "Lost Design").withTemplate("deleted_01")
        val viewModel = FeedViewModel(FakeDesignRepository(listOf(lostDesign, tidalGlass)), templates)

        assertEquals(listOf(tidalGlassCard), viewModel.state.value.cards)
    }

    @Test
    fun `the cards follow changes in the repository`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass))
        val viewModel = FeedViewModel(repository, templates)

        viewModel.state.test {
            assertEquals(listOf(tidalGlassCard), awaitItem().cards)
            repository.setDesigns(listOf(tidalGlass, lemonPress))
            assertEquals(listOf(tidalGlassCard, lemonPressCard), awaitItem().cards)
        }
    }

    private fun Design.withTemplate(id: String): Design = copy(recipe = recipe.copy(template = id))
}
