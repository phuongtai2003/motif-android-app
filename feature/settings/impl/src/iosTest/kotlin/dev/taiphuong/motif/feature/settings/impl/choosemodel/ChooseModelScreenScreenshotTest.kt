package dev.taiphuong.motif.feature.settings.impl.choosemodel

import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.aimodels.fiveModels
import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class ChooseModelScreenScreenshotTest {
    @Test
    fun chooseModelLight() = capture("chooseModelLight", noModelInstalled, heightDp = 915, darkTheme = false)

    @Test
    fun chooseModelDark() = capture("chooseModelDark", noModelInstalled, heightDp = 915, darkTheme = true)

    @Test
    fun fiveModelsLight() = capture("fiveModelsLight", fiveModels, heightDp = 1400, darkTheme = false)

    @Test
    fun fiveModelsDark() = capture("fiveModelsDark", fiveModels, heightDp = 1400, darkTheme = true)

    private fun capture(name: String, models: AiModelsUiState, heightDp: Int, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp, density = 2f) {
            ChooseModelPicture(models, isAnswered = false, darkTheme)
        }
}
