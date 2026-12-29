package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.ui.semantics.SemanticsProperties.Text
import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.aimodels.MemoryQuestion
import dev.taiphuong.motif.feature.settings.impl.assertControlsHaveRoomForAFinger
import dev.taiphuong.motif.feature.settings.impl.isButton
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val deleteQuestion = deleteQuestion(ModelState.Ready)
private val memoryQuestion = AiModelsUiState(memoryQuestion = MemoryQuestion(largeModel, phoneMemoryGb = 8))

@RunWith(RobolectricTestRunner::class)
class ModelQuestionsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<AiModelsIntent>()

    @Test
    fun `the delete question names the model`() {
        show(deleteQuestion)

        composeRule.onNodeWithText("Delete Small model?").assertIsDisplayed()
    }

    @Test
    fun `the delete question of a ready model names its full size`() {
        show(deleteQuestion(ModelState.Ready))

        assertQuestionNames("2.5 GB")
    }

    @Test
    fun `the delete question of a paused download names its saved size`() {
        show(deleteQuestion(ModelState.NotInstalled(savedBytes = 1_322_887_336)))

        assertQuestionNames("1.3 GB")
    }

    @Test
    fun `the delete question of a failed download names its saved size`() {
        show(deleteQuestion(ModelState.Failed(DownloadFailure.NoAccess, savedBytes = 24_000_000)))

        assertQuestionNames("24 MB")
    }

    @Test
    fun `Delete confirms the delete question`() = assertTapSends(deleteQuestion, "Delete", AiModelsIntent.ConfirmDelete)

    @Test
    fun `Cancel dismisses the delete question`() = assertTapSends(
        deleteQuestion,
        "Cancel",
        AiModelsIntent.DismissDelete,
    )

    @Test
    fun `the memory question names the memory of the model and of the phone`() {
        show(memoryQuestion)

        composeRule.onNodeWithText("This phone has less memory").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Large model asks for 12 GB of memory. This phone has 8 GB. The model may be slow or stop.",
        ).assertIsDisplayed()
    }

    @Test
    fun `Download anyway confirms the memory question`() =
        assertTapSends(memoryQuestion, "Download anyway", AiModelsIntent.ConfirmMemoryWarning)

    @Test
    fun `Cancel dismisses the memory question`() =
        assertTapSends(memoryQuestion, "Cancel", AiModelsIntent.DismissMemoryWarning)

    @Test
    fun `the buttons of the delete question have room for a finger`() {
        show(deleteQuestion)

        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    fun `the buttons of the memory question have room for a finger`() {
        show(memoryQuestion)

        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    fun `the delete question is read with the buttons Cancel and Delete`() =
        assertButtonsAreRead(deleteQuestion, setOf("Cancel", "Delete"))

    @Test
    fun `the memory question is read with the buttons Cancel and Download anyway`() =
        assertButtonsAreRead(memoryQuestion, setOf("Cancel", "Download anyway"))

    private fun assertQuestionNames(size: String) {
        composeRule.onNodeWithText("This removes the $size file from this phone. You can download it again.")
            .assertIsDisplayed()
    }

    private fun assertTapSends(state: AiModelsUiState, button: String, intent: AiModelsIntent) {
        show(state)

        composeRule.onNodeWithText(button).performClick()

        assertEquals(listOf(intent), intents)
    }

    private fun assertButtonsAreRead(state: AiModelsUiState, names: Set<String>) {
        show(state)

        val controls = composeRule.onAllNodes(hasClickAction()).assertAll(isButton)

        assertEquals(names, controls.fetchSemanticsNodes().map { it.config[Text].single().text }.toSet())
    }

    private fun show(state: AiModelsUiState) = composeRule.setContent {
        MotifTheme(darkTheme = false) { ModelQuestions(state, onIntent = { intents += it }) }
    }
}

private fun deleteQuestion(state: ModelState) = AiModelsUiState(
    models = listOf(ModelItem(smallModel, state, isPicked = false)),
    deleteQuestion = smallModel.id,
)
