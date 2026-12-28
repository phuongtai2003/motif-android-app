package dev.taiphuong.motif.feature.library.impl.collection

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
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class CollectionScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun designsLight() = capture(collectionOfThreeDesigns, darkTheme = false)

    @Test
    fun designsDark() = capture(collectionOfThreeDesigns, darkTheme = true)

    @Test
    fun emptyLight() = capture(emptyCollection, darkTheme = false)

    @Test
    fun emptyDark() = capture(emptyCollection, darkTheme = true)

    private fun capture(state: CollectionUiState, darkTheme: Boolean) {
        composeRule.showCollectionWithSecondFrame(state, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
