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
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.tinyModel
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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
        val actions = mutableListOf<AiModelsAction>()
        val models = listOf(
            ModelItem(smallModel, ModelState.Downloading(savedBytes = 0), isPicked = false),
            ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
        )
        composeRule.showAiModels(AiModelsUiState(isLoading = false, models = models), onAction = { actions += it })

        composeRule.onNodeWithContentDescription("Download Large model").assertIsNotEnabled().performClick()

        assertEquals(emptyList(), actions)
    }

    @Test
    fun `the last of five cards is reached by scrolling and its button can be tapped`() {
        val actions = mutableListOf<AiModelsAction>()
        composeRule.showAiModels(fiveModels, onAction = { actions += it })
        val lastButton = composeRule.onNodeWithContentDescription("Download Tiny model").assertIsNotDisplayed()

        lastButton.performScrollTo().assertIsDisplayed().performClick()

        assertEquals(listOf<AiModelsAction>(AiModelsAction.Download(tinyModel.id)), actions)
    }

    @Test
    fun `a tap on Back leaves the screen`() {
        var backTaps = 0
        composeRule.showAiModels(oneInUseAndOneDownloading, onBack = { backTaps++ })

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backTaps)
    }

    @Test
    fun `a pick that was not saved shows the message once`() {
        val actions = mutableListOf<AiModelsAction>()

        composeRule.showAiModels(oneInUseAndOneDownloading.copy(showsPickFailure = true), onAction = { actions += it })

        composeRule.onNodeWithText("Couldn't save your choice. Try again.").assertIsDisplayed()
        assertEquals(listOf<AiModelsAction>(AiModelsAction.DismissPickFailure), actions)
    }
}
