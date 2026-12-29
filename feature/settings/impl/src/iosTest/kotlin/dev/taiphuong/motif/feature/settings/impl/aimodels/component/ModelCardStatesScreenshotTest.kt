package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.feature.settings.impl.aimodels.MILLIS_UNTIL_BAR_MOVED
import dev.taiphuong.motif.feature.settings.impl.aimodels.ModelCardsPicture
import dev.taiphuong.motif.feature.settings.impl.aimodels.downloadCards
import dev.taiphuong.motif.feature.settings.impl.aimodels.errorCards
import dev.taiphuong.motif.feature.settings.impl.aimodels.fileCards
import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class ModelCardStatesScreenshotTest {
    @Test
    fun downloadLight() = capture("downloadLight", downloadCards, darkTheme = false)

    @Test
    fun downloadDark() = capture("downloadDark", downloadCards, darkTheme = true)

    @Test
    fun fileLight() = capture("fileLight", fileCards, darkTheme = false)

    @Test
    fun fileDark() = capture("fileDark", fileCards, darkTheme = true)

    @Test
    fun errorLight() = capture("errorLight", errorCards, darkTheme = false)

    @Test
    fun errorDark() = capture("errorDark", errorCards, darkTheme = true)

    private fun capture(name: String, cards: List<ModelItem>, darkTheme: Boolean) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = 915,
        density = 2f,
        stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED,
    ) {
        ModelCardsPicture(cards, darkTheme)
    }
}
