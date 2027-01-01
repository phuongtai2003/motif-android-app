package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import kotlin.test.Test

private const val MILLIS_UNTIL_BAR_MOVED = 1_000L

@OptIn(ExperimentalTestApi::class)
class DetailScreenScreenshotTest {
    @Test
    fun detailLight() = capture("detailLight", savedState, darkTheme = false)

    @Test
    fun detailDark() = capture("detailDark", savedState, darkTheme = true)

    @Test
    fun notFoundLight() = capture("notFoundLight", notFoundState, darkTheme = false)

    @Test
    fun notFoundDark() = capture("notFoundDark", notFoundState, darkTheme = true)

    @Test
    fun sideBySide() = capture(
        name = "sideBySide",
        state = musicCardState,
        darkTheme = false,
        widthDp = 840,
        heightDp = 600,
        density = 2f,
    )

    @Test
    fun expanded() = capture("expanded", musicCardState.copy(isExpanded = true), darkTheme = false)

    @Test
    fun selectedPhrase() = capture(
        "selectedPhrase",
        musicCardState.copy(highlightedToken = "radius"),
        darkTheme = false,
    ) { scrollToPrompt() }

    @Test
    fun tabletSize() = capture("tabletSize", musicCardState.copy(size = DesignSize.TABLET), darkTheme = false)

    @Test
    fun controlsLight() = captureAllPanels("controlsLight", smoothPressState, darkTheme = false)

    @Test
    fun controlsDark() = captureAllPanels("controlsDark", smoothPressState, darkTheme = true)

    @Test
    fun locksLight() = captureAllPanels("locksLight", stateWithLocks, darkTheme = false)

    @Test
    fun locksDark() = captureAllPanels("locksDark", stateWithLocks, darkTheme = true)

    @Test
    fun colorEditorLight() = capture("colorEditorLight", musicCardState, darkTheme = false) { openPrimaryColor() }

    @Test
    fun colorEditorDark() = capture("colorEditorDark", musicCardState, darkTheme = true) { openPrimaryColor() }

    @Test
    fun copyMenuLight() = captureCopyMenu("copyMenuLight", includeScreenSizes = false, darkTheme = false)

    @Test
    fun copyMenuDark() = captureCopyMenu("copyMenuDark", includeScreenSizes = false, darkTheme = true)

    @Test
    fun copyMenuCheckedLight() = captureCopyMenu("copyMenuCheckedLight", includeScreenSizes = true, darkTheme = false)

    @Test
    fun copyMenuCheckedDark() = captureCopyMenu("copyMenuCheckedDark", includeScreenSizes = true, darkTheme = true)

    @Test
    fun invalidHex() = capture("invalidHex", musicCardState, darkTheme = false) {
        openPrimaryColor()
        onNodeWithText("Hex").performTextReplacement("#12")
    }

    @Test
    fun stageTemplatesLight() = captureStages("stageTemplatesLight", 412, 684) {
        StageTemplatesPicture(darkTheme = false)
    }

    @Test
    fun stageTemplatesDark() = captureStages("stageTemplatesDark", 412, 684) { StageTemplatesPicture(darkTheme = true) }

    @Test
    fun stageSizesLight() = captureStages("stageSizesLight", 380, 1029) { StageSizesPicture(darkTheme = false) }

    @Test
    fun stageSizesDark() = captureStages("stageSizesDark", 380, 1029) { StageSizesPicture(darkTheme = true) }

    @Test
    fun questionLight() = capture(
        "questionLight",
        musicCardState.copy(asksBefore = AfterChanges.GoBack),
        darkTheme = false,
    )

    @Test
    fun questionDark() = capture(
        "questionDark",
        musicCardState.copy(asksBefore = AfterChanges.GoBack),
        darkTheme = true,
    )

    @Test
    fun blocksScreen() = capture("blocksScreen", brothBuddyState, darkTheme = false)

    @Test
    fun blocksLocked() = capture("blocksLocked", brothBuddyWithLockedLooks, darkTheme = false)

    @Test
    fun blocksDark() = capture("blocksDark", brothBuddyAtMidnight, darkTheme = true)

    @Test
    fun blocksButton() = capture("blocksButton", ringRingState, darkTheme = false)

    @Test
    fun blocksTablet() = capture("blocksTablet", brothBuddyState.copy(size = DesignSize.TABLET), darkTheme = false)

    @Test
    fun blocksLargeFont() =
        capture("blocksLargeFont", brothBuddyState, darkTheme = false, heightDp = 1500, density = 2f, fontScale = 2f)

    @Test
    fun blocksWide() =
        capture("blocksWide", brothBuddyState, darkTheme = false, widthDp = 1280, heightDp = 800, density = 2f)

    @Test
    fun widgetLight() = capture("widgetLight", widgetState, darkTheme = false)

    @Test
    fun widgetDark() = capture("widgetDark", widgetState, darkTheme = true)

    @Test
    fun widgetLandscape() =
        capture("widgetLandscape", widgetState, darkTheme = false, widthDp = 915, heightDp = 412, density = 2f)

    @Test
    fun widgetTablet() =
        capture("widgetTablet", widgetState, darkTheme = false, widthDp = 1280, heightDp = 800, density = 2f)

    @Test
    fun remixWorkingLight() = captureWorking("remixWorkingLight", remixWorking, darkTheme = false)

    @Test
    fun remixVersions() = capture("remixVersions", twoVersions, darkTheme = false)

    @Test
    fun remixWorkingVersions() = captureWorking("remixWorkingVersions", twoVersionsWorking, darkTheme = false)

    @Test
    fun remixFourVersionsLight() = capture("remixFourVersionsLight", fourVersions, darkTheme = false)

    @Test
    fun remixNoModel() = capture("remixNoModel", remixWithoutModel, darkTheme = false)

    @Test
    fun remixNothingChanged() = capture("remixNothingChanged", remixWithoutChange, darkTheme = false)

    @Test
    fun remixFailed() = capture("remixFailed", remixTooSlow, darkTheme = false)

    @Test
    fun remixWorkingDark() = captureWorking("remixWorkingDark", remixWorking, darkTheme = true)

    @Test
    fun remixFourVersionsDark() = capture("remixFourVersionsDark", fourVersions, darkTheme = true)

    @Test
    fun remixQuestion() = capture("remixQuestion", questionBeforeVersion, darkTheme = false)

    @Test
    fun vaguePrompt() = capture("vaguePrompt", brothBuddyVagueState, darkTheme = false) { scrollToPrompt() }

    @Test
    fun vaguePromptWide() = capture(
        name = "vaguePromptWide",
        state = brothBuddyVagueState,
        darkTheme = false,
        widthDp = 840,
        heightDp = 600,
        density = 2f,
    ) { scrollToPrompt() }

    @Test
    fun composePrompt() = capture("composePrompt", brothBuddyComposeState, darkTheme = false) {
        scrollToPrompt("Compose code")
    }

    @Test
    fun composePromptWide() = capture(
        name = "composePromptWide",
        state = brothBuddyComposeState,
        darkTheme = false,
        widthDp = 840,
        heightDp = 600,
        density = 2f,
    ) { scrollToPrompt("Compose code") }

    @Test
    fun swiftUiPrompt() = capture("swiftUiPrompt", brothBuddySwiftUiState, darkTheme = false) {
        scrollToPrompt("SwiftUI code")
    }

    private fun SkikoComposeUiTest.scrollToPrompt(heading: String = "Prompt") {
        onNodeWithText("Font").performScrollTo()
        onNodeWithText(heading).performScrollTo()
    }

    private fun SkikoComposeUiTest.openPrimaryColor() {
        onNodeWithText("Primary").performScrollTo().performSemanticsAction(SemanticsActions.Expand)
        onNodeWithText("Accent").performScrollTo()
    }

    private fun captureAllPanels(name: String, state: DetailUiState, darkTheme: Boolean) =
        capture(name, state, darkTheme, heightDp = 4450, density = 2f)

    private fun captureWorking(name: String, state: DetailUiState, darkTheme: Boolean) =
        capture(name, state, darkTheme, stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED)

    private fun captureCopyMenu(name: String, includeScreenSizes: Boolean, darkTheme: Boolean) =
        capture(name, musicCardState.copy(includeScreenSizes = includeScreenSizes), darkTheme) {
            scrollToPrompt()
            onNodeWithContentDescription("More copy options").performSemanticsAction(SemanticsActions.OnClick)
        }

    private fun captureStages(name: String, widthDp: Int, heightDp: Int, stages: @Composable () -> Unit) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp, heightDp, density = 2f, content = stages)

    private fun capture(
        name: String,
        state: DetailUiState,
        darkTheme: Boolean,
        widthDp: Int = 412,
        heightDp: Int = 915,
        density: Float = 3f,
        fontScale: Float = 1f,
        stoppedAtMillis: Long? = null,
        beforePicture: SkikoComposeUiTest.() -> Unit = {},
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = widthDp,
        heightDp = heightDp,
        density = density,
        fontScale = fontScale,
        stoppedAtMillis = stoppedAtMillis,
        beforePicture = beforePicture,
    ) {
        DetailPicture(state, darkTheme)
    }
}
