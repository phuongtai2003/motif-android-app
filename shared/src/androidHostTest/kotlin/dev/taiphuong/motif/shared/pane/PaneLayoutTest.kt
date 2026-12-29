package dev.taiphuong.motif.shared.pane

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.shared.pane.PaneLayout.OnePane
import dev.taiphuong.motif.shared.pane.PaneLayout.TwoPanes
import kotlin.test.assertEquals
import org.junit.Test

class PaneLayoutTest {
    @Test
    fun `a narrow or a low window has one pane`() {
        val windows = listOf(DpSize(839.dp, 900.dp), DpSize(840.dp, 479.dp), DpSize(915.dp, 412.dp))

        assertEquals(List(windows.size) { OnePane }, windows.map(::paneLayout))
    }

    @Test
    fun `a wide window that is not low has two panes with a list of 400 dp`() {
        val windows = listOf(DpSize(840.dp, 480.dp), DpSize(1199.dp, 900.dp))

        assertEquals(List(windows.size) { TwoPanes(400.dp) }, windows.map(::paneLayout))
    }

    @Test
    fun `a window from 1200 dp has a list of 600 dp`() {
        val windows = listOf(DpSize(1200.dp, 800.dp), DpSize(1599.dp, 900.dp))

        assertEquals(List(windows.size) { TwoPanes(600.dp) }, windows.map(::paneLayout))
    }

    @Test
    fun `a window from 1600 dp has a list of 800 dp`() {
        assertEquals(TwoPanes(800.dp), paneLayout(DpSize(1600.dp, 1000.dp)))
    }
}
