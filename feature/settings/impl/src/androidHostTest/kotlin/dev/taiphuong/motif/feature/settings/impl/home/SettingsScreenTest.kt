package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.settings.impl.assertControlsHaveRoomForAFinger
import dev.taiphuong.motif.feature.settings.impl.isButton
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val TASTES_OPENED = "tastes opened"
private const val APPEARANCE_OPENED = "appearance opened"
private const val AI_MODELS_OPENED = "AI models opened"
private const val WENT_BACK = "went back"

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<String>()

    @Test
    fun `the first row is Tastes and a tap opens it once`() {
        showSettings()

        composeRule.onAllNodes(isButton and !hasContentDescription("Back")).onFirst()
            .assertTextEquals("Tastes", "Themes, styles, colors and feel")
            .performClick()

        assertEquals(listOf(TASTES_OPENED), events)
    }

    @Test
    fun `a tap on Appearance opens it once`() {
        showSettings()

        composeRule.onNodeWithText("Appearance").performClick()

        assertEquals(listOf(APPEARANCE_OPENED), events)
    }

    @Test
    fun `a tap on AI models opens it once`() {
        showSettings()

        composeRule.onNodeWithText("AI models").performClick()

        assertEquals(listOf(AI_MODELS_OPENED), events)
    }

    @Test
    fun `a tap on Back leaves Settings`() {
        showSettings()

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf(WENT_BACK), events)
    }

    @Test
    fun `every control has a touch target of at least 48 dp that it shares with no other control`() {
        showSettings()

        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    fun `each row is one button with its title and its line as the name`() {
        showSettings()

        composeRule.onNodeWithText("Appearance").assertTextEquals("Appearance", "Mode and color themes")
            .assert(isButton)
        composeRule.onNodeWithText("AI models").assertTextEquals("AI models", "Download and pick a model")
            .assert(isButton)
    }

    @Test
    fun `Back is a button with a name`() {
        showSettings()

        composeRule.onNodeWithContentDescription("Back").assert(isButton)
    }

    @Test
    fun `the title is a heading`() {
        showSettings()

        composeRule.onNodeWithText("Settings").assert(isHeading())
    }

    private fun showSettings() = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            SettingsContent(
                onTastesClick = { events += TASTES_OPENED },
                onAppearanceClick = { events += APPEARANCE_OPENED },
                onAiModelsClick = { events += AI_MODELS_OPENED },
                onBack = { events += WENT_BACK },
            )
        }
    }
}
