package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class FeedScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val state = FeedUiState(designs = emptyList(), isLoading = false)

    @Test
    fun `without a click handler the model benchmark entry is hidden`() {
        composeRule.setContent {
            MotifTheme { FeedScreen(state = state, onDesignClick = {}, onModelBenchmarkClick = null) }
        }

        composeRule.onNodeWithText("Model benchmark").assertDoesNotExist()
    }

    @Test
    fun `with a click handler the model benchmark entry is shown and a tap calls it`() {
        var clicks = 0
        composeRule.setContent {
            MotifTheme { FeedScreen(state = state, onDesignClick = {}, onModelBenchmarkClick = { clicks++ }) }
        }

        composeRule.onNodeWithText("Model benchmark").performClick()

        assertEquals(1, clicks)
    }
}
