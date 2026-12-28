package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.ui.graphics.Color
import kotlin.test.assertEquals
import org.junit.Test

class ColorTracksTest {
    private val darkOrange = Hsv(hue = 30f, saturation = 0.5f, brightness = 0.4f)

    @Test
    fun `the hue track runs through every hue and ends in the red it starts with`() {
        val hues = listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)

        assertEquals(hues, hueTrack())
    }

    @Test
    fun `the saturation track runs from gray to the full color at the same hue and brightness`() {
        assertEquals(listOf(Color(0xFF666666), Color(0xFF663300)), saturationTrack(darkOrange))
    }

    @Test
    fun `the brightness track runs from black to the full color at the same hue and saturation`() {
        assertEquals(listOf(Color.Black, Color.hsv(30f, 0.5f, 1f)), brightnessTrack(darkOrange))
    }
}
