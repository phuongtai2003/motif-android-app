package dev.taiphuong.motif.feature.widget.impl.homescreen

import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.feature.widget.impl.iosPicture
import kotlin.test.Test

class DesignOfTheDayScreenshotTest {
    @Test
    fun noDesignSmall() = capture("noDesignSmall", smallArea)

    @Test
    fun noDesignWide() = capture("noDesignWide", wideArea)

    @Test
    fun noDesignLarge() = capture("noDesignLarge", largeArea)

    private fun capture(name: String, area: WidgetArea) =
        iosPicture("${this::class.qualifiedName}.$name", area.width, area.height, density = 2f, fontScale = 2f) {
            NoDesignPicture(area)
        }
}
