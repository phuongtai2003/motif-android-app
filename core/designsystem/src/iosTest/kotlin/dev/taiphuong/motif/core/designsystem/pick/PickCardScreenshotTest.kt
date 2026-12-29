package dev.taiphuong.motif.core.designsystem.pick

import dev.taiphuong.motif.core.designsystem.iosPicture
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.Test

class PickCardScreenshotTest {
    @Test
    fun pickCardsLight() = capture("pickCardsLight", darkTheme = false)

    @Test
    fun pickCardsDark() = capture("pickCardsDark", darkTheme = true)

    private fun capture(name: String, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 360, heightDp = 580, density = 2f) {
            MotifTheme(darkTheme = darkTheme) { PickCardSheet() }
        }
}
