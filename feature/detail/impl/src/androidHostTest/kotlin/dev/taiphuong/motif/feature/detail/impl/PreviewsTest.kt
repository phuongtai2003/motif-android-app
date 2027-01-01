package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.detail.impl.prompt.ComposeCodePreview
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptPreview
import dev.taiphuong.motif.feature.detail.impl.prompt.VaguePromptPreview
import dev.taiphuong.motif.feature.detail.impl.reel.ReelPreview
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class PreviewsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the preview of Detail shows its design without Koin`() {
        composeRule.setContent { DetailPreview() }

        composeRule.onNodeWithText("Tidal Glass").assertIsDisplayed()
    }

    @Test
    fun `the preview of a design made of blocks shows it without Koin`() {
        composeRule.setContent { DetailWithBlocksPreview() }

        composeRule.onNodeWithText("Rest the eggs in ice water").assertIsDisplayed()
    }

    @Test
    fun `the preview of a widget shows it without Koin`() {
        composeRule.setContent { DetailWithWidgetPreview() }

        composeRule.onNodeWithText("Strawberry O'Clock").assertIsDisplayed()
    }

    @Test
    fun `the preview of the reel shows its design without Koin`() {
        composeRule.setContent { ReelPreview() }

        composeRule.onNodeWithContentDescription("Tidal Glass, Card, glassmorphism, cool").assertIsDisplayed()
    }

    @Test
    fun `the preview of the prompt shows its text without Koin`() {
        composeRule.setContent { PromptPreview() }

        composeRule.onNodeWithText("Design a music player card", substring = true).assertIsDisplayed()
    }

    @Test
    fun `the preview of the vague prompt shows what it leaves open without Koin`() {
        composeRule.setContent { VaguePromptPreview() }

        composeRule.onNodeWithText("What it leaves open").assertIsDisplayed()
    }

    @Test
    fun `the preview of the Compose code shows its first lines without Koin`() {
        composeRule.setContent { ComposeCodePreview() }

        composeRule.onNodeWithText("private val Background", substring = true).assertIsDisplayed()
    }
}
