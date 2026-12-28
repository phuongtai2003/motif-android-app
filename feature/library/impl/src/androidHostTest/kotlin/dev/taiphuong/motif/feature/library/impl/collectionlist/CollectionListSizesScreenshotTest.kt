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
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CollectionListSizesScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val eightCollections = CollectionListUiState(
        collections = listOf(
            "Midnight Aquarium Lounge Night" to 128,
            "Travel" to 0,
            "Calm moods" to 1,
            "Music app" to 12,
            "Buttons" to 7,
            "Landing pages" to 24,
            "Weather" to 3,
            "Dark dashboards" to 9,
        ).mapIndexed { index, (name, designCount) ->
            DesignCollection(CollectionId(8L - index), name, designCount)
        },
        isLoading = false,
    )

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun width360Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun width360Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun width600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun width600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w840dp-h1000dp-hdpi")
    fun width840Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w840dp-h1000dp-hdpi")
    fun width840Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-hdpi")
    fun width1280Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-hdpi")
    fun width1280Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeLight() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun largeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun largeFontDark() = capture(darkTheme = true, fontScale = 2f)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.showCollectionListWithSecondFrame(eightCollections, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
