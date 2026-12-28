package dev.taiphuong.motif.shared

import kotlin.test.Test

class DatabaseErrorScreenScreenshotTest {
    @Test
    fun databaseErrorLight() = capture("databaseErrorLight", darkTheme = false)

    @Test
    fun databaseErrorDark() = capture("databaseErrorDark", darkTheme = true)

    @Test
    fun databaseErrorAfterFailedTryLight() =
        capture("databaseErrorAfterFailedTryLight", darkTheme = false, hasTryAgainFailed = true)

    @Test
    fun databaseErrorAfterFailedTryDark() =
        capture("databaseErrorAfterFailedTryDark", darkTheme = true, hasTryAgainFailed = true)

    private fun capture(name: String, darkTheme: Boolean, hasTryAgainFailed: Boolean = false) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 3f) {
            DatabaseErrorPicture(darkTheme, hasTryAgainFailed)
        }
}
