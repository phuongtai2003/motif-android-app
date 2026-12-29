package dev.taiphuong.motif.core.designsystem.component

import dev.taiphuong.motif.core.designsystem.iosPicture
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.Test

class StickerSheetScreenshotTest {
    @Test
    fun stickerSheetLight() = capture("stickerSheetLight", darkTheme = false)

    @Test
    fun stickerSheetDark() = capture("stickerSheetDark", darkTheme = true)

    private fun capture(name: String, darkTheme: Boolean) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 360,
        heightDp = 500,
        density = 2f,
        stoppedAtMillis = MILLIS_UNTIL_BARS_MOVED,
    ) {
        MotifTheme(darkTheme = darkTheme) { StickerSheet() }
    }
}
