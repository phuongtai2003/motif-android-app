package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class AddToCollectionSheetScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun collectionsLight() = capture(darkTheme = false)

    @Test
    fun collectionsDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent { TwoCollectionsPicture(darkTheme) }
        composeRule.onRoot().captureRoboImage()
    }
}
