package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.MotifTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val APPEARANCE_OPENED = "appearance opened"
private const val AI_MODELS_OPENED = "AI models opened"
private const val WENT_BACK = "went back"

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<String>()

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

    private fun showSettings() = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            SettingsScreen(
                onAppearanceClick = { events += APPEARANCE_OPENED },
                onAiModelsClick = { events += AI_MODELS_OPENED },
                onBack = { events += WENT_BACK },
            )
        }
    }
}
