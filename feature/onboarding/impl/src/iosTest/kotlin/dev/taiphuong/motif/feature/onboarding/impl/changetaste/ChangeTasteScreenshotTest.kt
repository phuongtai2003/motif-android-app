package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.PictureLook
import dev.taiphuong.motif.feature.onboarding.impl.iosPicture
import kotlin.test.Test

class ChangeTasteScreenshotTest {
    @Test
    fun themes() = capture(TastePart.THEMES)

    @Test
    fun styles() = capture(TastePart.STYLES)

    @Test
    fun tones() = capture(TastePart.TONES)

    @Test
    fun feel() = capture(TastePart.FEEL)

    private fun capture(part: TastePart) = PictureLook.entries.forEach { look ->
        iosPicture(look.pictureName(part), look) { ChangeTastePicture(stateOf(part), look.isDark) }
    }
}
