package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.feature.library.impl.savedCells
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

    private val empty = CollectionUiState(name = "Music app", isLoading = false)
    private val threeDesigns = empty.copy(cells = savedCells("Tidal Glass", "Slow Harbor", "Rising Tide"))

    @Test
    fun designsLight() = capture(threeDesigns, darkTheme = false)

    @Test
    fun designsDark() = capture(threeDesigns, darkTheme = true)

    @Test
    fun emptyLight() = capture(empty, darkTheme = false)

    @Test
    fun emptyDark() = capture(empty, darkTheme = true)

    private fun capture(state: CollectionUiState, darkTheme: Boolean) {
        composeRule.showCollectionWithSecondFrame(state, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
