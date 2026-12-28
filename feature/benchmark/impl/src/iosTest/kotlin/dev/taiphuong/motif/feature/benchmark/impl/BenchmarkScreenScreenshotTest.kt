package dev.taiphuong.motif.feature.benchmark.impl

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class BenchmarkScreenScreenshotTest {
    @Test
    fun benchmarkFinishedLight() = capture("benchmarkFinishedLight", scrollableState, darkTheme = false)

    @Test
    fun benchmarkFinishedDark() = capture("benchmarkFinishedDark", scrollableState, darkTheme = true)

    @Test
    fun benchmarkScrolledLight() = captureScrolled("benchmarkScrolledLight", darkTheme = false)

    @Test
    fun benchmarkScrolledDark() = captureScrolled("benchmarkScrolledDark", darkTheme = true)

    @Test
    fun benchmarkPickerLight() = capture("benchmarkPickerLight", pickerState, darkTheme = false)

    @Test
    fun benchmarkPickerDark() = capture("benchmarkPickerDark", pickerState, darkTheme = true)

    private fun captureScrolled(name: String, darkTheme: Boolean) =
        capture(name, scrollableState, darkTheme) { onRoot().performTouchInput { swipeUp() } }

    private fun capture(
        name: String,
        state: BenchmarkUiState,
        darkTheme: Boolean,
        beforePicture: SkikoComposeUiTest.() -> Unit = {},
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = 915,
        density = 3f,
        beforePicture = beforePicture,
    ) {
        BenchmarkPicture(state, darkTheme)
    }
}
