package dev.taiphuong.motif.feature.settings.impl.choosemodel

import dev.taiphuong.motif.feature.settings.impl.aimodels.MILLIS_UNTIL_BAR_MOVED
import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class ChooseModelSizesScreenshotTest {
    @Test
    fun width360() = capture("width360", 360, 800)

    @Test
    fun landscape() = capture("landscape", 915, 412)

    @Test
    fun largeFont() = capture("largeFont", 412, 915, fontScale = 2f)

    @Test
    fun downloading() = iosPicture(
        name = "${this::class.qualifiedName}.downloading",
        widthDp = 412,
        heightDp = 915,
        density = 2f,
        stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED,
    ) {
        ChooseModelPicture(smallModelDownloading, isAnswered = true, darkTheme = false)
    }

    private fun capture(name: String, widthDp: Int, heightDp: Int, fontScale: Float = 1f) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp, heightDp, density = 2f, fontScale) {
            ChooseModelPicture(noModelInstalled, isAnswered = false, darkTheme = false)
        }
}
