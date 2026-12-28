package dev.taiphuong.motif.feature.library.impl.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CollectionNameDialogScreenshotTest {
    @Test
    fun takenNameLight() = capture("takenNameLight", darkTheme = false)

    @Test
    fun takenNameDark() = capture("takenNameDark", darkTheme = true)

    private fun capture(name: String, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f) {
            Box(Modifier.fillMaxSize())
            TakenNamePicture(darkTheme)
        }
}
