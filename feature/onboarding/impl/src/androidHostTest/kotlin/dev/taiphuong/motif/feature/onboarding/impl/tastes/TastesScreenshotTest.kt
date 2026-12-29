package dev.taiphuong.motif.feature.onboarding.impl.tastes

import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.feature.onboarding.impl.PictureLook
import dev.taiphuong.motif.feature.onboarding.impl.applyToPhone
import dev.taiphuong.motif.feature.onboarding.impl.picturePath
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class TastesScreenshotTest(
    private val name: String,
    private val state: TastesUiState,
    private val look: PictureLook,
) {
    init {
        look.applyToPhone()
    }

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tastes() {
        composeRule.setContent { TastesPicture(state, look.isDark) }
        val picture = if (state.question == null) composeRule.onRoot() else composeRule.onNode(isDialog())
        picture.captureRoboImage(picturePath(look.pictureName(name)))
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {2}")
        fun pictures(): List<Array<Any>> =
            PictureLook.entries.map { look -> arrayOf(TASTES_PICTURE, filledTastes, look) } +
                phoneLooks.map { look -> arrayOf(EMPTY_TASTES_PICTURE, emptyTastes, look) } +
                TasteQuestion.entries.flatMap { question ->
                    phoneLooks.map { look ->
                        arrayOf(question.pictureName, filledTastes.copy(question = question), look)
                    }
                }
    }
}
