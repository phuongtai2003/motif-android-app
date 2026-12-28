package dev.taiphuong.motif.core.ui

import kotlin.test.Test

class DesignGridScreenshotTest {
    @Test
    fun gridLight() = capture("gridLight", darkTheme = false)

    @Test
    fun gridDark() = capture("gridDark", darkTheme = true)

    @Test
    fun selectedCellLight() = capture("selectedCellLight", darkTheme = false, isFirstSelected = true)

    @Test
    fun selectedCellDark() = capture("selectedCellDark", darkTheme = true, isFirstSelected = true)

    private fun capture(name: String, darkTheme: Boolean, isFirstSelected: Boolean = false) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 640, density = 3f) {
            DesignGridPicture(darkTheme, isFirstSelected)
        }
}
