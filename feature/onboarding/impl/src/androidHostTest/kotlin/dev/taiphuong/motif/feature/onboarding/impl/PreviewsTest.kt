package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.onboarding.impl.changetaste.ChangeTastePreview
import dev.taiphuong.motif.feature.onboarding.impl.startover.StartOverPreview
import dev.taiphuong.motif.feature.onboarding.impl.tastes.TastesPreview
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
    fun `the preview of onboarding shows the themes without Koin`() {
        composeRule.setContent { OnboardingPreview() }

        composeRule.onNodeWithText("Planning").assertIsDisplayed()
    }

    @Test
    fun `the preview of a change of taste shows the themes without Koin`() {
        composeRule.setContent { ChangeTastePreview() }

        composeRule.onNodeWithText("Planning").assertIsDisplayed()
    }

    @Test
    fun `the preview of Start over shows the themes without Koin`() {
        composeRule.setContent { StartOverPreview() }

        composeRule.onNodeWithText("Planning").assertIsDisplayed()
    }

    @Test
    fun `the preview of Tastes shows its rows without Koin`() {
        composeRule.setContent { TastesPreview() }

        composeRule.onNodeWithText("Music, Travel").assertIsDisplayed()
    }
}
