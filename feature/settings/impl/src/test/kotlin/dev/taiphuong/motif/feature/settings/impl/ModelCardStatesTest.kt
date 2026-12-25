package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val SAVED_BYTES = 1_900_000_000L

@RunWith(RobolectricTestRunner::class)
class ModelCardStatesTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<AiModelsAction>()
    private val savedPart = ProgressBarRangeInfo(SAVED_BYTES.toFloat() / largeModel.sizeBytes, 0f..1f)

    @Test
    fun `a download shows its saved part and can be stopped`() {
        showCard(ModelState.Downloading(SAVED_BYTES))
        composeRule.onNodeWithText("Downloading · 1.9 of 3.5 GB").assertIsDisplayed()
        assertBarShows(savedPart)
        composeRule.onNodeWithContentDescription("Download Large model").assertDoesNotExist()

        tap("Stop Large model")

        assertEquals(listOf<AiModelsAction>(AiModelsAction.Stop(largeModel.id)), actions)
    }

    @Test
    fun `a download that waits for Wi-Fi shows its saved part and Stop`() {
        showCard(ModelState.WaitingForWifi(SAVED_BYTES))

        composeRule.onNodeWithText("Waiting for Wi-Fi · 1.9 of 3.5 GB").assertIsDisplayed()
        assertBarShows(savedPart)
        composeRule.onNodeWithContentDescription("Stop Large model").assertIsDisplayed()
    }

    @Test
    fun `a paused download can be continued`() {
        showCard(ModelState.NotInstalled(SAVED_BYTES))
        composeRule.onNodeWithText("Paused · 1.9 of 3.5 GB").assertIsDisplayed()
        assertBarShows(savedPart)

        tap("Continue Large model")

        assertEquals(listOf<AiModelsAction>(AiModelsAction.Download(largeModel.id)), actions)
    }

    @Test
    fun `a file that is checked shows a bar with no fixed value and Stop`() {
        showCard(ModelState.Checking)

        composeRule.onNodeWithText("Checking the file").assertIsDisplayed()
        assertBarShows(ProgressBarRangeInfo.Indeterminate)
        composeRule.onNodeWithContentDescription("Stop Large model").assertIsDisplayed()
    }

    private fun assertBarShows(part: ProgressBarRangeInfo) {
        composeRule.onNode(hasProgressBarRangeInfo(part)).assertIsDisplayed()
    }

    private fun tap(button: String) {
        composeRule.onNodeWithContentDescription(button).performClick()
    }

    private fun showCard(state: ModelState) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            ModelCard(
                item = ModelItem(largeModel, state, isPicked = false),
                canStartDownload = true,
                onAction = { actions += it },
            )
        }
    }
}
