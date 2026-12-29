package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShowMessageTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val snackbarHostState = SnackbarHostState()
    private val pickedActions = mutableListOf<String>()
    private lateinit var scope: CoroutineScope

    @Before
    fun showHost() = composeRule.setContent {
        scope = rememberCoroutineScope()
        SnackbarHost(snackbarHostState)
    }

    @Test
    fun `a tap on the action runs it once and the message goes`() {
        showWithUndo("First")

        composeRule.onNodeWithText("Undo").performClick()

        assertEquals(listOf("First"), pickedActions)
        composeRule.onNodeWithText("First").assertDoesNotExist()
    }

    @Test
    fun `a second message replaces the first without its action, and the action is the one of the second`() {
        showWithUndo("First")

        showWithUndo("Second")
        composeRule.onNodeWithText("First").assertDoesNotExist()
        composeRule.onNodeWithText("Second").assertIsDisplayed()
        assertEquals(emptyList(), pickedActions)

        composeRule.onNodeWithText("Undo").performClick()
        assertEquals(listOf("Second"), pickedActions)
    }

    private fun showWithUndo(text: String) {
        composeRule.runOnIdle { scope.showMessage(snackbarHostState, text, "Undo") { pickedActions += text } }
        composeRule.waitForIdle()
    }
}
