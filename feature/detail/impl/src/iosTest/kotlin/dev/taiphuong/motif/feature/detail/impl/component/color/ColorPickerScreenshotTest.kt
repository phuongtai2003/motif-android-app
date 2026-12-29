package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import dev.taiphuong.motif.feature.detail.impl.DetailPicture
import dev.taiphuong.motif.feature.detail.impl.iosPicture
import dev.taiphuong.motif.feature.detail.impl.musicCardState
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ColorPickerScreenshotTest {
    @Test
    fun width412Light() = capture("width412Light", 412, 915, darkTheme = false)

    @Test
    fun width412Dark() = capture("width412Dark", 412, 915, darkTheme = true)

    @Test
    fun landscapeLight() = capture("landscapeLight", 915, 412, darkTheme = false)

    @Test
    fun landscapeDark() = capture("landscapeDark", 915, 412, darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", 412, 915, darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", 412, 915, darkTheme = true, fontScale = 2f)

    private fun capture(
        name: String,
        widthDp: Int,
        heightDp: Int,
        darkTheme: Boolean,
        fontScale: Float = 1f,
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = widthDp,
        heightDp = heightDp,
        density = 2f,
        fontScale = fontScale,
        beforePicture = {
            onNodeWithText("Primary").performScrollTo().performSemanticsAction(SemanticsActions.Expand)
            onNodeWithText("Accent").performScrollTo()
            onNodeWithText("Hex").performScrollTo()
        },
    ) {
        DetailPicture(musicCardState, darkTheme)
    }
}
