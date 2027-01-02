package dev.taiphuong.motif.feature.widget.impl.designoftheday

import dev.taiphuong.motif.feature.widget.impl.iosPicture
import kotlin.test.Test

class DesignOfTheDaySheetScreenshotTest {
    @Test
    fun sevenDesignsLight() = capture("sevenDesignsLight", sevenDesigns)

    @Test
    fun sevenDesignsDark() = capture("sevenDesignsDark", sevenDesigns, darkTheme = true)

    @Test
    fun sevenDesignsLargeFont() = capture("sevenDesignsLargeFont", sevenDesigns, fontScale = 2f)

    @Test
    fun noDesignLight() = capture("noDesignLight", noDesign)

    @Test
    fun byHandLight() = capture("byHandLight", stepsByHand)

    private fun capture(
        name: String,
        state: DesignOfTheDayUiState,
        darkTheme: Boolean = false,
        fontScale: Float = 1f,
    ) = iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f, fontScale) {
        DesignOfTheDaySheetPicture(state, darkTheme)
    }
}
