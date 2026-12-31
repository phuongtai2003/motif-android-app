package dev.taiphuong.motif.feature.feed.impl.lastpage

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.feed.impl.MILLIS_UNTIL_BAR_MOVED
import dev.taiphuong.motif.feature.feed.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class LastPageScreenshotTest {
    @Test
    fun runningLight() = capture("runningLight", running, darkTheme = false)

    @Test
    fun runningDark() = capture("runningDark", running, darkTheme = true)

    @Test
    fun outOfMemory() = capture("outOfMemory", outOfMemory, darkTheme = false)

    @Test
    fun withoutModel() = capture("withoutModel", withoutModel, darkTheme = false)

    @Test
    fun turnedLargeFont() = capture(
        "turnedLargeFont",
        outOfMemory,
        darkTheme = false,
        widthDp = 915,
        heightDp = 412,
        density = 2f,
        fontScale = 2f,
    )

    private fun capture(
        name: String,
        state: LastPageUiState,
        darkTheme: Boolean,
        widthDp: Int = 412,
        heightDp: Int = 915,
        density: Float = 3f,
        fontScale: Float = 1f,
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = widthDp,
        heightDp = heightDp,
        density = density,
        fontScale = fontScale,
        stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED,
    ) {
        LastPagePicture(state, darkTheme)
    }
}
