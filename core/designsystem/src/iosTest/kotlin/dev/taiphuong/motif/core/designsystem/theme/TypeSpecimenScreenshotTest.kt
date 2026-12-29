package dev.taiphuong.motif.core.designsystem.theme

import dev.taiphuong.motif.core.designsystem.iosPicture
import kotlin.test.Test

class TypeSpecimenScreenshotTest {
    @Test
    fun typeSpecimenLight() = capture("typeSpecimenLight", darkTheme = false)

    @Test
    fun typeSpecimenDark() = capture("typeSpecimenDark", darkTheme = true)

    private fun capture(name: String, darkTheme: Boolean) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = 500,
        density = 2f,
    ) {
        MotifTheme(darkTheme = darkTheme) { TypeSpecimen() }
    }
}
