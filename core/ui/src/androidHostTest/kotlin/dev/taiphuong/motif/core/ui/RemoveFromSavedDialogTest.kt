package dev.taiphuong.motif.core.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class RemoveFromSavedDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val answers = mutableListOf<String>()

    @Test
    fun `it names the number of collections that the design leaves`() {
        show(collectionCount = 2)

        composeRule.onNodeWithText("Remove from saved?").assertIsDisplayed()
        composeRule.onNodeWithText("It also leaves its 2 collections.").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "ar-rEG")
    fun `the number has the digits of the phone`() {
        show(collectionCount = 2)

        composeRule.onNodeWithText("It also leaves its ٢ collections.").assertIsDisplayed()
    }

    @Test
    fun `with one collection it names no number`() {
        show(collectionCount = 1)

        composeRule.onNodeWithText("It also leaves its collection.").assertIsDisplayed()
    }

    @Test
    fun `each button gives its answer`() {
        show(collectionCount = 1)

        composeRule.onNodeWithText("Remove").performClick()
        composeRule.onNodeWithText("Cancel").performClick()

        assertEquals(listOf("remove", "cancel"), answers)
    }

    private fun show(collectionCount: Int) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            RemoveFromSavedDialog(
                collectionCount = collectionCount,
                onConfirm = { answers += "remove" },
                onDismiss = { answers += "cancel" },
            )
        }
    }
}
