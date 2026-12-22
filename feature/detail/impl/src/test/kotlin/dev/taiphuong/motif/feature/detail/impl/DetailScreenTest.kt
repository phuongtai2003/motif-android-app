package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe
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
    fun `a sampler_01 design shows its texts and its button can be checked`() {
        showRecipe("sampler_01", mapOf("title" to "Weekend Plans", "body" to "Two bikes and a ferry.", "action" to "Count me in"))

        composeRule.onNodeWithText("Weekend Plans").assertIsDisplayed()
        composeRule.onNodeWithText("Two bikes and a ferry.").assertIsDisplayed()

        composeRule.onNodeWithText("Count me in").assertIsOff().performClick().assertIsOn()
    }

    @Test
    fun `a cta_button_01 design shows both labels as buttons`() {
        showRecipe("cta_button_01", mapOf("label" to "Get started", "secondary" to "Maybe later"))

        composeRule.onNodeWithText("Get started").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithText("Maybe later").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    fun `without a design the not found text is shown and no design`() {
        show(DetailUiState(isLoading = false))

        composeRule.onNodeWithText("This design no longer exists").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    private fun showRecipe(template: String, slots: Map<String, String>) {
        val recipe = Recipe(template, title = "Quiet Orchard", slots = slots, tokens = emptyMap(), tags = emptyList())
        show(DetailUiState(design = Design(DesignId(1), recipe), recipe = recipe, isLoading = false))
    }

    private fun show(state: DetailUiState) {
        composeRule.setContent {
            MotifTheme { DetailScreen(state = state, onBack = {}) }
        }
    }
}
