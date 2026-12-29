package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties.ContentDescription
import androidx.compose.ui.semantics.SemanticsProperties.Text
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyIsDefined
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.aimodels.fiveModels
import dev.taiphuong.motif.feature.settings.impl.assertControlsHaveRoomForAFinger
import dev.taiphuong.motif.feature.settings.impl.isButton
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ChooseModelScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `every model has a card`() {
        composeRule.showChooseModel()

        composeRule.onNodeWithText("Small model").assertExists()
        composeRule.onNodeWithText("Large model").assertExists()
    }

    @Test
    fun `the button at the bottom shows while the user scrolls through five cards`() {
        composeRule.showChooseModel(fiveModels)
        composeRule.onNodeWithText("Tiny model").assertIsNotDisplayed()

        fiveModels.models.forEach { item ->
            composeRule.onNodeWithText(item.info.name).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Not now").assertIsDisplayed()
        }
    }

    @Test
    fun `without a pick no card is in use`() {
        composeRule.showChooseModel()

        composeRule.onNode(hasStateDescription("In use")).assertDoesNotExist()
    }

    @Test
    fun `a delete question shows its dialog`() {
        composeRule.showChooseModel(noModelInstalled.copy(deleteQuestion = smallModel.id))

        composeRule.onNodeWithText("Delete Small model?").assertIsDisplayed()
    }

    @Test
    fun `without an answer the button reads Not now and the hint names Settings`() {
        composeRule.showChooseModel(isAnswered = false)

        composeRule.onNodeWithText("Not now").assertIsDisplayed()
        composeRule.onNodeWithText("You can do this later in Settings.").assertExists()
    }

    @Test
    fun `with an answer the button reads Open Motif and the hint names the download`() {
        composeRule.showChooseModel(isAnswered = true)

        composeRule.onNodeWithText("Open Motif").assertIsDisplayed()
        composeRule.onNodeWithText("The download goes on while you use Motif.").assertExists()
    }

    @Test
    fun `a tap on the button leaves the screen`() {
        var leaveTaps = 0
        composeRule.showChooseModel(onLeave = { leaveTaps++ })

        composeRule.onNodeWithText("Not now").performClick()

        assertEquals(1, leaveTaps)
    }

    @Test
    fun `while the list loads the indicator and the button show`() {
        composeRule.showChooseModel(AiModelsUiState(isLoading = true))

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        composeRule.onNodeWithText("Not now").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun `every control has a touch target of at least 48 dp that it shares with no other control`() {
        composeRule.showChooseModel()

        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    fun `the title is a heading`() {
        composeRule.showChooseModel()

        composeRule.onNodeWithText("Choose your AI model").assert(isHeading())
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun `the title is the first thing that a screen reader reads`() {
        composeRule.showChooseModel()

        val spokenNodes = composeRule.onAllNodes(keyIsDefined(Text) or keyIsDefined(ContentDescription))
        val firstNode = spokenNodes.fetchSemanticsNodes().minBy { it.boundsInRoot.top }
        assertEquals("Choose your AI model", firstNode.config[Text].single().text)
    }

    @Test
    fun `Not now is a button`() {
        composeRule.showChooseModel(isAnswered = false)

        composeRule.onNodeWithText("Not now").assert(isButton)
    }

    @Test
    fun `Open Motif is a button`() {
        composeRule.showChooseModel(isAnswered = true)

        composeRule.onNodeWithText("Open Motif").assert(isButton)
    }
}
