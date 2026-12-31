package dev.taiphuong.motif.core.render.blocks

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.toDesignTokens
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

class BlockColorsTest {
    @Test
    fun `each text of a block is readable on what is behind it and also on circles behind a see-through panel`() {
        val random = Random(12)
        repeat(100) {
            val tokens = random.nextTokens()
            val colors = tokens.pageColors()
            val panel = tokens.surface.copy(alpha = tokens.surfaceAlpha)
            val circles = listOf(colors.accentCircle, colors.primaryCircle)

            assertReadable(colors.onPage, listOf(tokens.bg))
            assertReadable(colors.onPanel, (circles + tokens.bg).map { panel.compositeOver(it) })
            circles.forEach { circle -> assertReadable(colors.onPage.text, circle) }
        }
    }

    private fun assertReadable(colors: BlockColors, backgrounds: List<Color>) {
        backgrounds.forEach { background ->
            listOf(colors.text, colors.quiet, colors.strong).forEach { assertReadable(it, background) }
            val behindFill = colors.fill.compositeOver(background)
            listOf(colors.textOnFill, colors.quietOnFill).forEach { assertReadable(it, behindFill) }
        }
        assertReadable(colors.onPrimary, colors.primary)
        assertReadable(colors.onAccent, colors.accent)
    }

    private fun assertReadable(text: Color, background: Color) =
        assertTrue(isReadable(text, background), "$text on $background")

    private fun Random.nextTokens(): DesignTokens = sampleRecipes.first().toDesignTokens().copy(
        bg = nextColor(),
        surface = nextColor(),
        surfaceAlpha = nextInt(5, 101) / 100f,
        accent = nextColor(),
        text = nextColor(),
    ).let { tokens ->
        val primary = nextColor()
        tokens.copy(primary = primary, onPrimary = if (isReadable(Color.Black, primary)) Color.Black else Color.White)
    }

    private fun Random.nextColor(): Color = Color(red = nextInt(256), green = nextInt(256), blue = nextInt(256))
}
