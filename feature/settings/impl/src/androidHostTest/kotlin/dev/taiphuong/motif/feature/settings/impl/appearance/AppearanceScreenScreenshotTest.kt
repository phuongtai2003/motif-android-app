package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.domain.settings.Appearance
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val NavigationBarHeight = 48.dp

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class AppearanceScreenScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val appearance = Appearance(darkTheme = ColorTheme.BLUEBERRY)

    @Test
    fun appearanceLight() = capture(darkTheme = false)

    @Test
    fun appearanceDark() = capture(darkTheme = true)

    @Test
    fun saveFailureLight() = captureSaveFailure(darkTheme = false)

    @Test
    fun saveFailureDark() = captureSaveFailure(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.showAppearance(appearance, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureSaveFailure(darkTheme: Boolean) {
        composeRule.showAppearance(appearance, darkTheme, showsSaveFailure = true)
        showNavigationBar()
        composeRule.onRoot().captureRoboImage()
    }

    private fun showNavigationBar() = composeRule.runOnUiThread {
        val size = Insets.of(0, 0, 0, with(composeRule.density) { NavigationBarHeight.roundToPx() })
        val insets = WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.navigationBars(), size).build()
        ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
    }
}
