package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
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
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class AddToCollectionSheetScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val twoCollections = AddToCollectionUiState(
        collections = listOf(
            DesignCollection(CollectionId(2), "Music app", designCount = 4),
            DesignCollection(CollectionId(1), "Calm moods", designCount = 12),
        ),
        collectionsOfDesign = setOf(CollectionId(2)),
        isLoading = false,
    )

    @Test
    fun collectionsLight() = capture(darkTheme = false)

    @Test
    fun collectionsDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    AddToCollectionSheet(
                        state = twoCollections,
                        onCollectionChange = { _, _ -> },
                        onNewCollection = {},
                        onCreate = {},
                        onNamingDismiss = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
