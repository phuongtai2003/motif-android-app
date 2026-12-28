package dev.taiphuong.motif.feature.settings.impl.appearance

import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class AppearanceScreenScreenshotTest {
    @Test
    fun appearanceLight() = capture("appearanceLight", darkTheme = false)

    @Test
    fun appearanceDark() = capture("appearanceDark", darkTheme = true)

    @Test
    fun saveFailureLight() = capture("saveFailureLight", darkTheme = false, showsSaveFailure = true)

    @Test
    fun saveFailureDark() = capture("saveFailureDark", darkTheme = true, showsSaveFailure = true)

    private fun capture(name: String, darkTheme: Boolean, showsSaveFailure: Boolean = false) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 3f) {
            AppearancePicture(blueberryInDarkMode, darkTheme, showsSaveFailure)
        }
}
