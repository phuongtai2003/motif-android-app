package dev.taiphuong.motif.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Test
import kotlin.test.assertTrue

class MotifColorThemesTest {
    private val allThemes = MotifColorThemes.light + MotifColorThemes.dark

    @Test
    fun `body text has at least 4_5 to 1 contrast on the background and the surface`() {
        allThemes.forEach { theme ->
            listOf(theme.background, theme.surface).forEach { behind ->
                assertReadable(theme.name, theme.text, behind)
                assertReadable(theme.name, theme.mutedText, behind)
            }
            assertReadable(theme.name, theme.onPrimary, theme.primary)
        }
    }

    private fun assertReadable(name: String, text: Color, behind: Color) {
        val lighter = maxOf(text.luminance(), behind.luminance())
        val darker = minOf(text.luminance(), behind.luminance())
        val ratio = (lighter + 0.05f) / (darker + 0.05f)
        assertTrue(ratio >= 4.5f, "$name: contrast $ratio is below 4.5")
    }
}
