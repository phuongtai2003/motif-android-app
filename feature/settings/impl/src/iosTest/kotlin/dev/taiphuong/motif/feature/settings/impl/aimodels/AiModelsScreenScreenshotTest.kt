package dev.taiphuong.motif.feature.settings.impl.aimodels

import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class AiModelsScreenScreenshotTest {
    @Test
    fun aiModelsLight() = capture("aiModelsLight", oneInUseAndOneDownloading, heightDp = 915, darkTheme = false)

    @Test
    fun aiModelsDark() = capture("aiModelsDark", oneInUseAndOneDownloading, heightDp = 915, darkTheme = true)

    @Test
    fun fiveModelsLight() = capture("fiveModelsLight", fiveModels, heightDp = 1400, darkTheme = false)

    @Test
    fun fiveModelsDark() = capture("fiveModelsDark", fiveModels, heightDp = 1400, darkTheme = true)

    private fun capture(name: String, state: AiModelsUiState, heightDp: Int, darkTheme: Boolean) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = heightDp,
        density = 2f,
        stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED,
    ) {
        AiModelsPicture(state, darkTheme)
    }
}
