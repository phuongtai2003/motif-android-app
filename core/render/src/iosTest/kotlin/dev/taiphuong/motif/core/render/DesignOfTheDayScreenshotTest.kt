package dev.taiphuong.motif.core.render

import androidx.compose.ui.Modifier
import kotlin.test.Test

class DesignOfTheDayScreenshotTest {
    @Test
    fun screen() = capture("screen")

    @Test
    fun component() = capture("component")

    private fun capture(sampleName: String) = designOfTheDayPictures
        .filter { it.name.startsWith("${sampleName}_") }
        .forEach { picture ->
            iosPicture(
                name = "design_of_the_day.${picture.name}",
                widthDp = picture.widthDp,
                heightDp = picture.heightDp,
                density = picture.density,
                fontScale = 1f,
            ) { picture.content(Modifier) }
        }
}
