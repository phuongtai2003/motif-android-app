package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher.Companion.expectValue
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyIsDefined
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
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

    private val intents = mutableListOf<AiModelsIntent>()
    private val savedPart = ProgressBarRangeInfo(SAVED_BYTES.toFloat() / largeModel.sizeBytes, 0f..1f)

    @Test
    fun `a download shows its saved part and can be stopped`() {
        showCard(ModelState.Downloading(SAVED_BYTES))
        composeRule.onNodeWithText("Downloading · 1.9 of 3.5 GB").assertIsDisplayed()
        assertBarShows(savedPart)
        composeRule.onNodeWithContentDescription("Download Large model").assertDoesNotExist()

        tap("Stop Large model")

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.Stop(largeModel.id)), intents)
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

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.Download(largeModel.id)), intents)
    }

    @Test
    fun `a file that is checked shows a bar with no fixed value and Stop`() {
        showCard(ModelState.Checking)

        composeRule.onNodeWithText("Checking the file").assertIsDisplayed()
        assertBarShows(ProgressBarRangeInfo.Indeterminate)
        composeRule.onNodeWithContentDescription("Stop Large model").assertIsDisplayed()
    }

    @Test
    fun `a download without enough space says how much to free and can be tried again`() {
        showCard(ModelState.Failed(DownloadFailure.NoSpace(missingBytes = 1_300_000_000), savedBytes = 0))
        composeRule.onNodeWithText("Not enough space. Free up 1.3 GB.").assertIsDisplayed()

        tap("Retry Large model")

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.Download(largeModel.id)), intents)
    }

    @Test
    fun `a refused download keeps the bar of its saved part and has Retry`() {
        showCard(ModelState.Failed(DownloadFailure.NoAccess, SAVED_BYTES))

        composeRule.onNodeWithText("The server refused the download.").assertIsDisplayed()
        assertBarShows(savedPart)
        composeRule.onNodeWithContentDescription("Retry Large model").assertIsDisplayed()
    }

    @Test
    fun `a damaged file shows Retry and no bar`() {
        showCard(ModelState.Failed(DownloadFailure.CheckFailed, savedBytes = 0))

        composeRule.onNodeWithText("The file was damaged and was removed.").assertIsDisplayed()
        composeRule.onNode(keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Retry Large model").assertIsDisplayed()
    }

    @Test
    fun `a server error is read politely by a screen reader and has Retry`() {
        showCard(ModelState.Failed(DownloadFailure.ServerError, savedBytes = 0))

        composeRule.onNodeWithText("The download failed. Try again.")
            .assertIsDisplayed()
            .assert(expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        composeRule.onNodeWithContentDescription("Retry Large model").assertIsDisplayed()
    }

    @Test
    fun `Delete asks for this model`() {
        showCard(ModelState.Ready)

        tap("Delete Large model")

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.AskToDelete(largeModel.id)), intents)
    }

    @Test
    fun `Delete shows on a paused, a ready and a picked card and on an error with saved bytes`() {
        showCards(
            cardItem(ModelState.NotInstalled(SAVED_BYTES)),
            cardItem(ModelState.Ready),
            cardItem(ModelState.Ready, isPicked = true),
            cardItem(ModelState.Failed(DownloadFailure.NoAccess, SAVED_BYTES)),
        )

        composeRule.onAllNodesWithContentDescription("Delete Large model").assertCountEquals(4)
    }

    @Test
    fun `Delete does not show without a file or while a download runs`() {
        showCards(
            cardItem(ModelState.NotInstalled()),
            cardItem(ModelState.WaitingForWifi(SAVED_BYTES)),
            cardItem(ModelState.Downloading(SAVED_BYTES)),
            cardItem(ModelState.Checking),
            cardItem(ModelState.Failed(DownloadFailure.CheckFailed, savedBytes = 0)),
        )

        composeRule.onAllNodesWithContentDescription("Delete Large model").assertCountEquals(0)
    }

    @Test
    fun `Download is off while another model is busy`() =
        assertOffWhileOtherIsBusy(ModelState.NotInstalled(), "Download")

    @Test
    fun `Continue is off while another model is busy`() =
        assertOffWhileOtherIsBusy(ModelState.NotInstalled(SAVED_BYTES), "Continue")

    @Test
    fun `Retry is off while another model is busy`() =
        assertOffWhileOtherIsBusy(ModelState.Failed(DownloadFailure.NoAccess, SAVED_BYTES), "Retry")

    @Test
    fun `Use and Delete stay on while another model is busy`() {
        showCards(cardItem(ModelState.Ready), canStartDownload = false)

        composeRule.onNodeWithContentDescription("Use Large model").assertIsEnabled()
        composeRule.onNodeWithContentDescription("Delete Large model").assertIsEnabled()
    }

    private fun assertOffWhileOtherIsBusy(state: ModelState, button: String) {
        showCards(cardItem(state), canStartDownload = false)

        composeRule.onNodeWithContentDescription("$button Large model").assertIsNotEnabled()
    }

    private fun assertBarShows(part: ProgressBarRangeInfo) {
        composeRule.onNode(hasProgressBarRangeInfo(part)).assertIsDisplayed()
    }

    private fun tap(button: String) {
        composeRule.onNodeWithContentDescription(button).performClick()
    }

    private fun cardItem(state: ModelState, isPicked: Boolean = false) = ModelItem(largeModel, state, isPicked)

    private fun showCard(state: ModelState) = showCards(cardItem(state))

    private fun showCards(vararg items: ModelItem, canStartDownload: Boolean = true) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            Column {
                items.forEach { item ->
                    ModelCard(item = item, canStartDownload = canStartDownload, onIntent = { intents += it })
                }
            }
        }
    }
}
