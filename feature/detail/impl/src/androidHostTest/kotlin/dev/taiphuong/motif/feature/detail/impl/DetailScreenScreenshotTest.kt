package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val MILLIS_INTO_PROGRESS = 900L

private val askingState = musicCardState.copy(asksBefore = AfterChanges.GoBack)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DetailScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun detailLight() = capture(savedState, darkTheme = false)

    @Test
    fun detailDark() = capture(savedState, darkTheme = true)

    @Test
    fun notFoundLight() = capture(notFoundState, darkTheme = false)

    @Test
    fun notFoundDark() = capture(notFoundState, darkTheme = true)

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun sideBySide() = capture(musicCardState, darkTheme = false)

    @Test
    fun expanded() = capture(musicCardState.copy(isExpanded = true), darkTheme = false)

    @Test
    fun selectedPhrase() = capture(musicCardState.copy(highlightedToken = "radius"), darkTheme = false) {
        scrollToPrompt()
    }

    @Test
    fun tabletSize() = capture(musicCardState.copy(size = DesignSize.TABLET), darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h4450dp-xhdpi")
    fun controlsLight() = capture(smoothPressState, darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h4450dp-xhdpi")
    fun controlsDark() = capture(smoothPressState, darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h4450dp-xhdpi")
    fun locksLight() = capture(stateWithLocks, darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h4450dp-xhdpi")
    fun locksDark() = capture(stateWithLocks, darkTheme = true)

    @Test
    fun colorEditorLight() = capture(musicCardState, darkTheme = false) { openPrimaryColor() }

    @Test
    fun colorEditorDark() = capture(musicCardState, darkTheme = true) { openPrimaryColor() }

    @Test
    fun copyMenuLight() = captureCopyMenu(includeScreenSizes = false, darkTheme = false)

    @Test
    fun copyMenuDark() = captureCopyMenu(includeScreenSizes = false, darkTheme = true)

    @Test
    fun copyMenuCheckedLight() = captureCopyMenu(includeScreenSizes = true, darkTheme = false)

    @Test
    fun copyMenuCheckedDark() = captureCopyMenu(includeScreenSizes = true, darkTheme = true)

    @Test
    fun invalidHex() = capture(musicCardState, darkTheme = false) {
        openPrimaryColor()
        composeRule.onNodeWithText("Hex").performTextReplacement("#12")
    }

    @Test
    @Config(qualifiers = "w412dp-h684dp-xhdpi")
    fun stageTemplatesLight() = captureStages { StageTemplatesPicture(darkTheme = false) }

    @Test
    @Config(qualifiers = "w380dp-h1029dp-xhdpi")
    fun stageSizesLight() = captureStages { StageSizesPicture(darkTheme = false) }

    @Test
    @Config(qualifiers = "w412dp-h684dp-xhdpi")
    fun stageTemplatesDark() = captureStages { StageTemplatesPicture(darkTheme = true) }

    @Test
    @Config(qualifiers = "w380dp-h1029dp-xhdpi")
    fun stageSizesDark() = captureStages { StageSizesPicture(darkTheme = true) }

    @Test
    fun questionLight() = captureQuestion(askingState, darkTheme = false)

    @Test
    fun questionDark() = captureQuestion(askingState, darkTheme = true)

    @Test
    fun blocksScreen() = capture(brothBuddyState, darkTheme = false)

    @Test
    fun blocksLocked() = capture(brothBuddyWithLockedLooks, darkTheme = false)

    @Test
    fun blocksDark() = capture(brothBuddyAtMidnight, darkTheme = true)

    @Test
    fun blocksButton() = capture(ringRingState, darkTheme = false)

    @Test
    fun blocksTablet() = capture(brothBuddyState.copy(size = DesignSize.TABLET), darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h1500dp-xhdpi", fontScale = 2f)
    fun blocksLargeFont() = capture(brothBuddyState, darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-xhdpi")
    fun blocksWide() = capture(brothBuddyState, darkTheme = false)

    @Test
    fun widgetLight() = capture(widgetState, darkTheme = false)

    @Test
    fun widgetDark() = capture(widgetState, darkTheme = true)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun widgetLandscape() = capture(widgetState, darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-xhdpi")
    fun widgetTablet() = capture(widgetState, darkTheme = false)

    @Test
    fun remixWorkingLight() = captureWorking(remixWorking, darkTheme = false)

    @Test
    fun remixVersions() = capture(twoVersions, darkTheme = false)

    @Test
    fun remixWorkingVersions() = captureWorking(twoVersionsWorking, darkTheme = false)

    @Test
    fun remixFourVersionsLight() = capture(fourVersions, darkTheme = false)

    @Test
    fun remixNoModel() = capture(remixWithoutModel, darkTheme = false)

    @Test
    fun remixNothingChanged() = capture(remixWithoutChange, darkTheme = false)

    @Test
    fun remixFailed() = capture(remixTooSlow, darkTheme = false)

    @Test
    fun remixWorkingDark() = captureWorking(remixWorking, darkTheme = true)

    @Test
    fun remixFourVersionsDark() = capture(fourVersions, darkTheme = true)

    @Test
    fun remixQuestion() = captureQuestion(questionBeforeVersion, darkTheme = false)

    @Test
    fun vaguePrompt() = capture(brothBuddyVagueState, darkTheme = false) { scrollToPrompt() }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun vaguePromptWide() = capture(brothBuddyVagueState, darkTheme = false) { scrollToPrompt() }

    @Test
    fun composePrompt() = capture(brothBuddyComposeState, darkTheme = false) { scrollToPrompt("Compose code") }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun composePromptWide() = capture(brothBuddyComposeState, darkTheme = false) { scrollToPrompt("Compose code") }

    @Test
    fun swiftUiPrompt() = capture(brothBuddySwiftUiState, darkTheme = false) { scrollToPrompt("SwiftUI code") }

    private fun scrollToPrompt(heading: String = "Prompt") {
        composeRule.onNodeWithText("Font").performScrollTo()
        composeRule.onNodeWithText(heading).performScrollTo()
    }

    private fun openPrimaryColor() {
        composeRule.onNodeWithText("Primary").performScrollTo().performSemanticsAction(SemanticsActions.Expand)
        composeRule.onNodeWithText("Accent").performScrollTo()
    }

    private fun capture(state: DetailUiState, darkTheme: Boolean, prepare: () -> Unit = {}) {
        show(state, darkTheme)
        prepare()
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureWorking(state: DetailUiState, darkTheme: Boolean) {
        composeRule.mainClock.autoAdvance = false
        show(state, darkTheme)
        composeRule.mainClock.advanceTimeBy(MILLIS_INTO_PROGRESS)
        composeRule.onRoot().captureRoboImage()
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun captureCopyMenu(includeScreenSizes: Boolean, darkTheme: Boolean) {
        show(musicCardState.copy(includeScreenSizes = includeScreenSizes), darkTheme)
        scrollToPrompt()
        composeRule.onNodeWithContentDescription("More copy options").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        captureScreenRoboImage()
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun captureQuestion(state: DetailUiState, darkTheme: Boolean) {
        show(state, darkTheme)
        composeRule.waitForIdle()
        captureScreenRoboImage()
    }

    private fun show(state: DetailUiState, darkTheme: Boolean) {
        composeRule.setContent { DetailPicture(state, darkTheme) }
    }

    private fun captureStages(stages: @Composable () -> Unit) {
        composeRule.setContent(stages)
        composeRule.onRoot().captureRoboImage()
    }
}
