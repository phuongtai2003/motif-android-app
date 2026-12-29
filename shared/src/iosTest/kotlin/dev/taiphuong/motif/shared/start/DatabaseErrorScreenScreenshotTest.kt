package dev.taiphuong.motif.shared.start

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.shared.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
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
