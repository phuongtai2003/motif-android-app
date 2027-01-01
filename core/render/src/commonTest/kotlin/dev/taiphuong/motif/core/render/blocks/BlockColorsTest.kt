package dev.taiphuong.motif.core.render.blocks

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.CLEAR_TEXT_CONTRAST
import dev.taiphuong.motif.domain.design.blocks.readableTokens
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.contrastRatio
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

    @Test
    fun `each text of a widget is readable on the widget and on the circles that shine through`() {
        val random = Random(12)
        repeat(100) {
            val tokens = random.nextTokens()
            val colors = tokens.widgetColors()
            val widget = tokens.bg.copy(alpha = tokens.surfaceAlpha)

            val backgrounds = listOf(tokens.bg, colors.accentCircle, colors.primaryCircle)
            assertReadable(colors.blocks, backgrounds.map { widget.compositeOver(it) })
        }
    }

    @Test
    fun `the soft text on a filled field is clear in repaired medium colors`() {
        val sample = sampleRecipes.first()
        val mediumColors = mapOf(
            "bg" to TokenValue.Color("#E0F7FA"),
            "surface" to TokenValue.Color("#2D9288"),
            "surfaceAlpha" to TokenValue.Number(100),
            "text" to TokenValue.Color("#111111"),
        )
        val repaired = sample.copy(tokens = readableTokens(sample.tokens + mediumColors, CLEAR_TEXT_CONTRAST))
        val colors = repaired.toDesignTokens().pageColors().onPage

        val contrast = contrastRatio(hexOf(colors.quietOnFill), hexOf(colors.fill.compositeOver(colors.behind)))

        assertTrue(contrast >= 5.0, "$contrast")
    }

    private fun hexOf(color: Color): String =
        "#" + (color.toArgb() and 0xFFFFFF).toString(16).padStart(6, '0')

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
