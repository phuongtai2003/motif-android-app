package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.aimodels.FIVE_CARDS_IN_VIEW
import dev.taiphuong.motif.feature.settings.impl.aimodels.fiveModels
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ChooseModelScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun chooseModelLight() = capture(darkTheme = false)

    @Test
    fun chooseModelDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = FIVE_CARDS_IN_VIEW)
    fun fiveModelsLight() = capture(darkTheme = false, fiveModels)

    @Test
    @Config(qualifiers = FIVE_CARDS_IN_VIEW)
    fun fiveModelsDark() = capture(darkTheme = true, fiveModels)

    private fun capture(darkTheme: Boolean, models: AiModelsUiState = noModelInstalled) {
        composeRule.showChooseModel(models, darkTheme = darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
