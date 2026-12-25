package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val deleteQuestion = AiModelsUiState(deleteQuestion = smallModel)
private val memoryQuestion = AiModelsUiState(memoryQuestion = MemoryQuestion(largeModel, phoneMemoryGb = 8))

@RunWith(RobolectricTestRunner::class)
class ModelQuestionsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<AiModelsAction>()

    @Test
    fun `the delete question names the model and its size`() {
        show(deleteQuestion)

        composeRule.onNodeWithText("Delete Small model?").assertIsDisplayed()
        composeRule.onNodeWithText("This removes the 2.5 GB file from this phone. You can download it again.")
            .assertIsDisplayed()
    }

    @Test
    fun `Delete confirms the delete question`() = assertTapSends(deleteQuestion, "Delete", AiModelsAction.ConfirmDelete)

    @Test
    fun `Cancel dismisses the delete question`() = assertTapSends(
        deleteQuestion,
        "Cancel",
        AiModelsAction.DismissDelete,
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
        assertTapSends(memoryQuestion, "Download anyway", AiModelsAction.ConfirmMemoryWarning)

    @Test
    fun `Cancel dismisses the memory question`() =
        assertTapSends(memoryQuestion, "Cancel", AiModelsAction.DismissMemoryWarning)

    private fun assertTapSends(state: AiModelsUiState, button: String, action: AiModelsAction) {
        show(state)

        composeRule.onNodeWithText(button).performClick()

        assertEquals(listOf(action), actions)
    }

    private fun show(state: AiModelsUiState) = composeRule.setContent {
        MotifTheme(darkTheme = false) { ModelQuestions(state, onAction = { actions += it }) }
    }
}
