package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.detail.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PromptScreenshotTest {
    @Test
    fun promptLight() = capture("promptLight", darkTheme = false)

    @Test
    fun promptDark() = capture("promptDark", darkTheme = true)

    private fun capture(name: String, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f) {
            PromptPicture(darkTheme)
        }
}
