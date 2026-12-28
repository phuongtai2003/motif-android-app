package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.DesignCollection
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

    private val empty = CollectionListUiState(isLoading = false)
    private val threeCollections = empty.copy(
        collections = listOf(
            DesignCollection(CollectionId(3), "Travel", designCount = 0),
            DesignCollection(CollectionId(2), "Calm moods", designCount = 1),
            DesignCollection(CollectionId(1), "Music app", designCount = 12),
        ),
    )

    @Test
    fun collectionsLight() = capture(threeCollections, darkTheme = false)

    @Test
    fun collectionsDark() = capture(threeCollections, darkTheme = true)

    @Test
    fun emptyLight() = capture(empty, darkTheme = false)

    @Test
    fun emptyDark() = capture(empty, darkTheme = true)

    private fun capture(state: CollectionListUiState, darkTheme: Boolean) {
        composeRule.showCollectionListWithSecondFrame(state, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
