package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.detail.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ReelScreenshotTest {
    @Test
    fun card() = capture("card", reelOf(cardPage), darkTheme = false)

    @Test
    fun button() = capture("button", reelOf(buttonPage), darkTheme = false)

    @Test
    fun savedLight() = capture("savedLight", reelOf(cardPage.saved()), darkTheme = false)

    @Test
    fun savedDark() = capture("savedDark", reelOf(buttonPage.saved()), darkTheme = true)

    @Test
    fun largeFont() = capture("largeFont", reelOf(cardPage), darkTheme = false, density = 2f, fontScale = 2f)

    @Test
    fun turned() = capture("turned", reelOf(cardPage), darkTheme = false, widthDp = 915, heightDp = 412, density = 2f)

    @Test
    fun twoPanes() = capture(
        "twoPanes",
        reelOf(cardPage.saved()),
        darkTheme = false,
        widthDp = 680,
        heightDp = 800,
        density = 2f,
        showsBack = false,
    )

    @Test
    fun blocks() = capture("blocks", reelOf(blocksPage), darkTheme = false)

    @Test
    fun blocksWide() =
        capture("blocksWide", reelOf(blocksPage), darkTheme = false, widthDp = 1280, heightDp = 800, density = 2f)

    @Test
    fun widget() = capture("widget", reelOf(widgetPage), darkTheme = false)

    @Test
    fun widgetTurned() =
        capture("widgetTurned", reelOf(widgetPage), darkTheme = false, widthDp = 915, heightDp = 412, density = 2f)

    @Test
    fun widgetTurnedNarrow() = capture(
        "widgetTurnedNarrow",
        reelOf(widgetPage),
        darkTheme = false,
        widthDp = 568,
        heightDp = 320,
        density = 2f,
    )

    @Test
    fun widgetLargeFont() =
        capture("widgetLargeFont", reelOf(widgetPage), darkTheme = false, density = 2f, fontScale = 2f)

    @Test
    fun notFoundLight() = capture("notFoundLight", pageWithoutDesign, darkTheme = false)

    @Test
    fun notFoundDark() = capture("notFoundDark", pageWithoutDesign, darkTheme = true)

    private fun capture(
        name: String,
        state: ReelUiState,
        darkTheme: Boolean,
        widthDp: Int = 412,
        heightDp: Int = 915,
        density: Float = 3f,
        fontScale: Float = 1f,
        showsBack: Boolean = true,
    ) = iosPicture("${this::class.qualifiedName}.$name", widthDp, heightDp, density, fontScale) {
        ReelPicture(state, darkTheme, showsBack)
    }
}
