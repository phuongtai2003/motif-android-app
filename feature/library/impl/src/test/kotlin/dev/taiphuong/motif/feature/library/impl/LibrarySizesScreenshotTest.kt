package dev.taiphuong.motif.feature.library.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.DesignId
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LibrarySizesScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val savedDesigns = LibraryUiState(
        cells = savedCells(
            "Tidal Glass",
            "Slow Harbor",
            "Midnight Aquarium Lounge Sessions",
            "Velvet Signal",
            "Quiet Orchard",
            "Concrete Hour",
            "Amber Static",
            "Rising Tide",
            "Paper Lantern",
            "Night Shift",
        ),
        tags = listOf("calm", "glassmorphism", "warm", "futuristic", "ocean", "playful"),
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
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w400dp-h900dp-xhdpi")
    fun pane400Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = "w400dp-h900dp-xhdpi")
    fun pane400Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = "w600dp-h800dp-hdpi")
    fun pane600Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = "w600dp-h800dp-hdpi")
    fun pane600Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = "w800dp-h1000dp-hdpi")
    fun pane800Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = "w800dp-h1000dp-hdpi")
    fun pane800Dark() = capturePane(darkTheme = true)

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

    private fun capturePane(darkTheme: Boolean) =
        capture(darkTheme, selectedDesign = savedDesigns.cells.first().id)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f, selectedDesign: DesignId? = null) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.showLibraryWithSecondFrame(savedDesigns, darkTheme, selectedDesign)
        composeRule.onRoot().captureRoboImage()
    }
}
