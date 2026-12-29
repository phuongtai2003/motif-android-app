package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.taiphuong.motif.core.ui.DesignCell
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FeedScreenScreenshotTest {
    @Test
    fun feedLight() = capture("feedLight", cellsOfThreeTypes, darkTheme = false)

    @Test
    fun feedDark() = capture("feedDark", cellsOfThreeTypes, darkTheme = true)

    @Test
    fun emptyLight() = capture("emptyLight", emptyList(), darkTheme = false, MixState.FAILED)

    @Test
    fun emptyDark() = capture("emptyDark", emptyList(), darkTheme = true, MixState.FAILED)

    @Test
    fun scrolledLight() = capture("scrolledLight", cellsToScroll, darkTheme = false) { scrollUp() }

    @Test
    fun scrolledDark() = capture("scrolledDark", cellsToScroll, darkTheme = true) { scrollUp() }

    @Test
    fun mixReadyLight() = captureFooter("mixReadyLight", MixState.READY, darkTheme = false)

    @Test
    fun mixReadyDark() = captureFooter("mixReadyDark", MixState.READY, darkTheme = true)

    @Test
    fun mixFailedLight() = captureFooter("mixFailedLight", MixState.FAILED, darkTheme = false)

    @Test
    fun mixFailedDark() = captureFooter("mixFailedDark", MixState.FAILED, darkTheme = true)

    @Test
    fun hiddenLight() = capture("hiddenLight", cellsOfTenDesigns, darkTheme = false, offersUndo = true)

    @Test
    fun hiddenDark() = capture("hiddenDark", cellsOfTenDesigns, darkTheme = true, offersUndo = true)

    private fun captureFooter(name: String, mix: MixState, darkTheme: Boolean) =
        capture(name, cellsOfTenDesigns, darkTheme, mix) {
            onRoot().performTouchInput { repeat(3) { swipeUp() } }
        }

    private fun SkikoComposeUiTest.scrollUp() {
        onRoot().performTouchInput { swipeUp(startY = height * 0.8f, endY = height * 0.5f) }
    }

    private fun capture(
        name: String,
        cells: List<DesignCell>,
        darkTheme: Boolean,
        mix: MixState = MixState.READY,
        offersUndo: Boolean = false,
        beforePicture: SkikoComposeUiTest.() -> Unit = {},
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = 915,
        density = 3f,
        beforePicture = beforePicture,
    ) {
        FeedPicture(cells, darkTheme, mix = mix, offersUndo = offersUndo)
    }
}
