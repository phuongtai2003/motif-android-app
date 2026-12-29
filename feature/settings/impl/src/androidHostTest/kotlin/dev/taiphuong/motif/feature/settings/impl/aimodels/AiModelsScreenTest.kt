package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.tinyModel
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.MainScope
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val LONGER_THAN_A_MESSAGE_SHOWS = 20_000L

@RunWith(RobolectricTestRunner::class)
class AiModelsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `while the list loads the indicator shows and no card`() {
        composeRule.showAiModels(oneInUseAndOneDownloading.copy(isLoading = true))

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        composeRule.onNodeWithText("Small model").assertDoesNotExist()
    }

    @Test
    fun `each model has a card, in the order of the list`() {
        composeRule.showAiModels(oneInUseAndOneDownloading)

        val firstCard = composeRule.onNodeWithText("Small model").getUnclippedBoundsInRoot()
        val secondCard = composeRule.onNodeWithText("Large model").getUnclippedBoundsInRoot()
        assertTrue(firstCard.bottom < secondCard.top)
    }

    @Test
    fun `while one model downloads, a tap on Download of the other sends nothing`() {
        val intents = mutableListOf<AiModelsIntent>()
        val models = listOf(
            ModelItem(smallModel, ModelState.Downloading(savedBytes = 0), isPicked = false),
            ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
        )
        composeRule.showAiModels(AiModelsUiState(isLoading = false, models = models), onIntent = { intents += it })

        composeRule.onNodeWithContentDescription("Download Large model").assertIsNotEnabled().performClick()

        assertEquals(emptyList(), intents)
    }

    @Test
    fun `the last of five cards is reached by scrolling and its button can be tapped`() {
        val intents = mutableListOf<AiModelsIntent>()
        composeRule.showAiModels(fiveModels, onIntent = { intents += it })
        val lastButton = composeRule.onNodeWithContentDescription("Download Tiny model").assertIsNotDisplayed()

        lastButton.performScrollTo().assertIsDisplayed().performClick()

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.Download(tinyModel.id)), intents)
    }

    @Test
    fun `a tap on Back leaves the screen`() {
        val intents = mutableListOf<AiModelsIntent>()
        composeRule.showAiModels(oneInUseAndOneDownloading, onIntent = { intents += it })

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.GoBack), intents)
    }

    @Test
    fun `a pick that was not saved shows the message once`() {
        val repository = FakeModelRepository(readyModels = listOf(smallModel, largeModel))
        repository.pickResult = ModelPickResult.NotSaved
        val session = ModelSession(FakeModelEngine(), repository, MainScope())
        val viewModel = AiModelsViewModel(
            modelRepository = repository,
            downloadModel = DownloadModel(repository),
            pickModel = PickModel(repository, session),
            deleteModel = DeleteModel(repository, session),
        )
        composeRule.setContent {
            MotifTheme(darkTheme = false) { AiModelsScreen(viewModel = viewModel, onGoBack = {}) }
        }

        composeRule.onNodeWithContentDescription("Use Large model").performScrollTo().performClick()

        composeRule.onNodeWithText("Couldn't save your choice. Try again.").assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(LONGER_THAN_A_MESSAGE_SHOWS)
        composeRule.onNodeWithText("Couldn't save your choice. Try again.").assertDoesNotExist()
    }
}
