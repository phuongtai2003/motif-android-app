package dev.taiphuong.motif.feature.library.impl.collectionlist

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
class CollectionListScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun collectionsLight() = capture(threeCollections, darkTheme = false)

    @Test
    fun collectionsDark() = capture(threeCollections, darkTheme = true)

    @Test
    fun emptyLight() = capture(noCollections, darkTheme = false)

    @Test
    fun emptyDark() = capture(noCollections, darkTheme = true)

    private fun capture(state: CollectionListUiState, darkTheme: Boolean) {
        composeRule.showCollectionListWithSecondFrame(state, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
