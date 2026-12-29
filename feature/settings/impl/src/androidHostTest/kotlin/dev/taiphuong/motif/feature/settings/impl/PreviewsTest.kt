package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsPreview
import dev.taiphuong.motif.feature.settings.impl.appearance.AppearancePreview
import dev.taiphuong.motif.feature.settings.impl.choosemodel.ChooseModelPreview
import dev.taiphuong.motif.feature.settings.impl.home.SettingsPreview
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
    fun `the preview of Settings shows its rows without Koin`() {
        composeRule.setContent { SettingsPreview() }

        composeRule.onNodeWithText("AI models").assertIsDisplayed()
    }

    @Test
    fun `the preview of Appearance shows its themes without Koin`() {
        composeRule.setContent { AppearancePreview() }

        composeRule.onNodeWithText("Mode").assertIsDisplayed()
    }

    @Test
    fun `the preview of AI models shows its models without Koin`() {
        composeRule.setContent { AiModelsPreview() }

        composeRule.onNodeWithText("Larger preview model").assertIsDisplayed()
    }

    @Test
    fun `the preview of Choose a model shows its title without Koin`() {
        composeRule.setContent { ChooseModelPreview() }

        composeRule.onNodeWithText("Choose your AI model").assertIsDisplayed()
    }
}
