package dev.taiphuong.motif

import android.app.UiModeManager
import dev.taiphuong.motif.core.model.ThemeMode
import kotlin.test.assertEquals
import org.junit.Test

class ApplicationNightModeTest {
    @Test
    fun `Light and Dark set their own night mode`() {
        assertEquals(UiModeManager.MODE_NIGHT_NO, ThemeMode.LIGHT.applicationNightMode)
        assertEquals(UiModeManager.MODE_NIGHT_YES, ThemeMode.DARK.applicationNightMode)
    }

    @Test
    fun `System leaves the night mode to the phone`() {
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ThemeMode.SYSTEM.applicationNightMode)
    }
}
