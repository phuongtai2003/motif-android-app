package dev.taiphuong.motif.core.designsystem.theme

import dev.taiphuong.motif.core.designsystem.iosPicture
import dev.taiphuong.motif.core.model.ColorTheme
import kotlin.test.Test

class ColorThemeScreenshotTest {
    @Test
    fun limeSodaLight() = capture("limeSodaLight", ColorTheme.LIME_SODA, darkTheme = false)

    @Test
    fun limeSodaDark() = capture("limeSodaDark", ColorTheme.LIME_SODA, darkTheme = true)

    @Test
    fun bubblegumLight() = capture("bubblegumLight", ColorTheme.BUBBLEGUM, darkTheme = false)

    @Test
    fun bubblegumDark() = capture("bubblegumDark", ColorTheme.BUBBLEGUM, darkTheme = true)

    @Test
    fun tangerineLight() = capture("tangerineLight", ColorTheme.TANGERINE, darkTheme = false)

    @Test
    fun tangerineDark() = capture("tangerineDark", ColorTheme.TANGERINE, darkTheme = true)

    @Test
    fun blueberryLight() = capture("blueberryLight", ColorTheme.BLUEBERRY, darkTheme = false)

    @Test
    fun blueberryDark() = capture("blueberryDark", ColorTheme.BLUEBERRY, darkTheme = true)

    private fun capture(name: String, colorTheme: ColorTheme, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 360, heightDp = 500, density = 2f) {
            MotifTheme(darkTheme = darkTheme, colorTheme = colorTheme) { ThemeSheet(title = colorTheme.name) }
        }
}
