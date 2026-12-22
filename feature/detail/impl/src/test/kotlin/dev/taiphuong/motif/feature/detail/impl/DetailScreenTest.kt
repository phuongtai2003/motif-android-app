package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.domain.design.musicCard03
import dev.taiphuong.motif.domain.design.resolved
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the design is drawn with its texts and its play button toggles`() {
        val design = sampleDesign(1, "Tidal Glass")
        show(DetailUiState(design = design, recipe = design.recipe.resolved(musicCard03), isLoading = false))

        composeRule.onNodeWithText("Tidal Glass").assertIsDisplayed()
        composeRule.onNodeWithText("Slow Harbor").assertIsDisplayed()
        composeRule.onNodeWithText("Evening Mix").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Play").performClick()

        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    @Test
    fun `without a design the not found text is shown and no design`() {
        show(DetailUiState(isLoading = false))

        composeRule.onNodeWithText("This design no longer exists").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    private fun show(state: DetailUiState) {
        composeRule.setContent {
            MotifTheme { DetailScreen(state = state, onBack = {}) }
        }
    }
}
