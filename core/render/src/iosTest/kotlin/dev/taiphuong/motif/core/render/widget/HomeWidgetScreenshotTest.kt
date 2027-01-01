package dev.taiphuong.motif.core.render.widget

import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.render.iosPicture
import kotlin.test.Test

class HomeWidgetScreenshotTest {
    @Test
    fun wide() = capture("wide")

    @Test
    fun small() = capture("small")

    @Test
    fun large() = capture("large")

    private fun capture(sizeName: String) = homeWidgetPictures
        .filter { it.name.endsWith("_$sizeName") }
        .forEach { picture ->
            iosPicture(
                name = "home_widget.${picture.name}",
                widthDp = picture.widthDp,
                heightDp = picture.heightDp,
                density = picture.density,
                fontScale = 1f,
            ) { picture.content(Modifier) }
        }
}
