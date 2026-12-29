package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MIX_TIMEOUT_MILLIS = 10_000L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class FeedWithoutCellsTest {
    @get:Rule(order = AROUND_COMPOSE_RULE)
    val emptyMainThread = EmptyMainThread()

    @get:Rule
    val composeRule = createComposeRule()

    private val templates = listOf(musicCard03, ctaButton01)
    private val deletedTemplate = ctaButton01.copy(id = "deleted_01")
    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val lostButton = sampleDesign(2, "Lost Button").let { design ->
        design.copy(recipe = design.recipe.copy(template = deletedTemplate.id))
    }

    @Test
    fun `a type whose only design has no template shows the footer, and Quick mix and Retry work there`() {
        val repository = FakeDesignRepository(listOf(tidalGlass, lostButton), templates + deletedTemplate)
        val viewModel = show(repository)
        composeRule.onNodeWithText("Buttons").performClick()
        composeRule.onNodeWithText("Quick mix").assertIsDisplayed()

        repository.failsWrites = true
        composeRule.onNodeWithText("Quick mix").performClick()
        waitForText("Retry")
        repository.failsWrites = false
        composeRule.onNodeWithText("Retry").performClick()
        waitUntil { viewModel.state.value.mix == MixState.ADDED }

        val firstNewButton = repository.addedPages.single().first().title
        composeRule.onNodeWithContentDescription("$firstNewButton, button").assertIsDisplayed()
    }

    @Test
    fun `an empty feed that fills itself shows no footer until its cells are there`() {
        val repository = FakeDesignRepository(templates = templates)
        val steps = HeldSteps(repository)
        val viewModel = show(steps)
        composeRule.waitForIdle()
        assertEquals(1, steps.pagesRead)
        assertNoFooter()

        steps.write.complete(Unit)
        waitUntil { viewModel.state.value.mix == MixState.ADDED }
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(1, steps.pagesRead)
        assertNoFooter()

        steps.newPages.complete(Unit)
        val firstDesign = repository.addedPages.single().first().title
        waitForText(firstDesign)
        composeRule.onNodeWithText(firstDesign).assertIsDisplayed()
    }

    private fun show(repository: DesignRepository): FeedViewModel {
        val templateRepository = FakeTemplateRepository(templates)
        val viewModel = FeedViewModel(repository, templateRepository, AddQuickMix(repository, templateRepository))
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            MotifTheme {
                FeedScreen(
                    state = state,
                    cells = viewModel.cellsOf(state.selectedType).collectAsLazyPagingItems(),
                    selectedDesign = null,
                    onDesignClick = {},
                    onSavedChange = viewModel::onSavedChange,
                    onAddToCollection = {},
                    onTypeSelect = viewModel::onTypeSelect,
                    onQuickMix = viewModel::onQuickMix,
                    onSettingsClick = {},
                    onModelBenchmarkClick = null,
                )
            }
        }
        return viewModel
    }

    private fun assertNoFooter() = assertEquals(emptyList(), listOf("Quick mix", "Retry").filter(::isShown))

    private fun waitForText(text: String) = waitUntil { isShown(text) }

    private fun waitUntil(condition: () -> Boolean) = composeRule.waitUntil(MIX_TIMEOUT_MILLIS) {
        composeRule.waitForIdle()
        condition()
    }

    private fun isShown(text: String): Boolean =
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
}

private class HeldSteps(private val repository: DesignRepository) : DesignRepository by repository {
    val write = CompletableDeferred<Unit>()
    val newPages = CompletableDeferred<Unit>()
    var pagesRead = 0
        private set

    override suspend fun addToFeed(recipes: List<Recipe>): FeedWriteResult {
        write.await()
        return repository.addToFeed(recipes)
    }

    override fun feed(type: ComponentType?): Flow<PagingData<Design>> = repository.feed(type).onEach {
        if (pagesRead > 0) newPages.await()
        pagesRead++
    }
}
