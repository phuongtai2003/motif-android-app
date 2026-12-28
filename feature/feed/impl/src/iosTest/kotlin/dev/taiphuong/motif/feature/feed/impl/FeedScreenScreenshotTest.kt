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
    fun emptyLight() = capture("emptyLight", emptyList(), darkTheme = false)

    @Test
    fun emptyDark() = capture("emptyDark", emptyList(), darkTheme = true)

    @Test
    fun scrolledLight() = capture("scrolledLight", cellsToScroll, darkTheme = false) { scrollUp() }

    @Test
    fun scrolledDark() = capture("scrolledDark", cellsToScroll, darkTheme = true) { scrollUp() }

    private fun SkikoComposeUiTest.scrollUp() {
        onRoot().performTouchInput { swipeUp(startY = height * 0.8f, endY = height * 0.5f) }
    }

    private fun capture(
        name: String,
        cells: List<DesignCell>,
        darkTheme: Boolean,
        beforePicture: SkikoComposeUiTest.() -> Unit = {},
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = 915,
        density = 3f,
        beforePicture = beforePicture,
    ) {
        FeedPicture(cells, darkTheme)
    }
}
