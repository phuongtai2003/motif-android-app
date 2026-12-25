package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val ROOM_FOR_EVERY_CARD = "w412dp-h3000dp-xhdpi"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROOM_FOR_EVERY_CARD)
class AiModelsAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `every control of the screen has a touch target of at least 48 dp that it shares with no other control`() {
        composeRule.showAiModels(oneInUseAndOneDownloading)

        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    fun `every button of a card in every state has a touch target of at least 48 dp`() {
        composeRule.showModelCards(downloadCards + fileCards + errorCards, darkTheme = false)

        composeRule.assertControlsHaveRoomForAFinger()
    }
}
