package dev.taiphuong.motif.core.render.blocks

import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.render.iosPicture
import kotlin.test.Test

class BlocksScreenshotTest {
    @Test
    fun sheetsOfLooks() = capture { it.startsWith("looks") }

    @Test
    fun samples() = capture { it.startsWith("sample") }

    @Test
    fun sizes() = capture { it.startsWith("size") }

    @Test
    fun gridCells() = capture { it.startsWith("grid") }

    @Test
    fun longTexts() = capture { it.startsWith("long") }

    private fun capture(isWanted: (String) -> Boolean) = blocksPictures.filter {
        isWanted(it.name)
    }.forEach { picture ->
        iosPicture(
            name = "blocks.${picture.name}",
            widthDp = picture.widthDp,
            heightDp = picture.heightDp,
            density = picture.density,
            fontScale = 1f,
        ) { picture.content(Modifier) }
    }
}
