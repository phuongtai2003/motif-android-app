package dev.taiphuong.motif.core.render.widget

import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.render.iosPicture
import kotlin.test.Test

class WidgetScreenshotTest {
    @Test
    fun kinds() = capture { it.startsWith("kind") }

    @Test
    fun styles() = capture { it.startsWith("style") }

    @Test
    fun dayAndPlaces() = capture { !it.startsWith("kind") && !it.startsWith("style") }

    private fun capture(isWanted: (String) -> Boolean) = widgetPictures.filter {
        isWanted(it.name)
    }.forEach { picture ->
        iosPicture(
            name = "widgets.${picture.name}",
            widthDp = picture.widthDp,
            heightDp = picture.heightDp,
            density = picture.density,
            fontScale = 1f,
        ) { picture.content(Modifier) }
    }
}
