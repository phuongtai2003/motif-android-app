package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsProperties.ContentDescription
import androidx.compose.ui.test.SemanticsMatcher.Companion.expectValue
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyIsDefined
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.settings.impl.assertControlsHaveRoomForAFinger
import dev.taiphuong.motif.feature.settings.impl.isButton
import kotlin.test.assertEquals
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

    @Test
    fun `the title is a heading`() {
        composeRule.showAiModels(oneInUseAndOneDownloading)

        composeRule.onNodeWithText("AI models").assert(isHeading())
    }

    @Test
    fun `the name of a model is a heading`() {
        composeRule.showAiModels(oneInUseAndOneDownloading)

        composeRule.onNodeWithText("Small model").assert(isHeading())
        composeRule.onNodeWithText("Large model").assert(isHeading())
    }

    @Test
    fun `only the picked model has a state, and it is read with its name`() {
        composeRule.showAiModels(oneInUseAndOneDownloading)

        composeRule.onNode(keyIsDefined(SemanticsProperties.StateDescription))
            .assert(hasStateDescription("In use"))
            .assert(hasText("Small model"))
    }

    @Test
    fun `the spoken name of a button replaces its label, so the label is not read twice`() {
        composeRule.showAiModels(oneInUseAndOneDownloading)

        composeRule.onNode(hasContentDescription("Delete Small model") and hasText("Delete"), useUnmergedTree = true)
            .assertExists()
        composeRule.onNode(hasContentDescription("Stop Large model") and hasText("Stop"), useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `every control is a button`() {
        composeRule.showAiModels(oneInUseAndOneDownloading)

        composeRule.onAllNodes(hasClickAction()).assertAll(isButton)
    }

    @Test
    fun `every button of a card in every state is named after its action and its model`() {
        composeRule.showModelCards(downloadCards + fileCards + errorCards, darkTheme = false)

        assertEquals(
            listOf("Download Large model") +
                listOf("Delete Large model", "Continue Large model") +
                listOf("Stop Large model") +
                listOf("Stop Large model") +
                listOf("Stop Large model") +
                listOf("Delete Large model", "Use Large model") +
                listOf("Delete Small model") +
                listOf("Download Large model") +
                listOf("Delete Large model", "Retry Large model") +
                listOf("Delete Large model", "Retry Large model") +
                listOf("Retry Large model") +
                listOf("Retry Large model"),
            composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes().map {
                it.config[ContentDescription].single()
            },
        )
    }

    @Test
    fun `every error sentence is read politely when it appears`() {
        composeRule.showModelCards(errorCards, darkTheme = false)

        composeRule.onAllNodes(expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
            .assertCountEquals(errorCards.size)
    }

    @Test
    fun `the text of a download is not read at each change`() {
        composeRule.showModelCards(downloadCards, darkTheme = false)

        composeRule.onAllNodes(keyIsDefined(SemanticsProperties.LiveRegion)).assertCountEquals(0)
    }
}
