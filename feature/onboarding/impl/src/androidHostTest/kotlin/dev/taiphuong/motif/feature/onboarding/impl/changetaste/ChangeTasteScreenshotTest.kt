package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.feature.onboarding.api.TastePart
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
internal class ChangeTasteScreenshotTest(private val part: TastePart, private val look: PictureLook) {
    init {
        look.applyToPhone()
    }

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun part() {
        composeRule.setContent { ChangeTastePicture(stateOf(part), look.isDark) }
        composeRule.onRoot().captureRoboImage(picturePath(look.pictureName(part)))
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun pictures(): List<Array<Any>> = TastePart.entries.flatMap { part ->
            PictureLook.entries.map { look -> arrayOf(part, look) }
        }
    }
}
