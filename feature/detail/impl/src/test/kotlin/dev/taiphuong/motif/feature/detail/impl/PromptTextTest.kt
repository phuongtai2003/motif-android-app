package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.taiphuong.motif.core.designsystem.StickerShape
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

private const val PROMPT = "Use very rounded corners here"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PromptTextTest {
    private val measurer = TextMeasurer(
        defaultFontFamilyResolver = createFontFamilyResolver(RuntimeEnvironment.getApplication()),
        defaultDensity = Density(1f),
        defaultLayoutDirection = LayoutDirection.Ltr,
        defaultLocaleList = LocaleList("en"),
    )
    private val twoLines = measurer.measure(
        text = PROMPT,
        constraints = Constraints(maxWidth = measurer.measure("Use very rounded cor").size.width),
    )

    @Test
    fun `a phrase over two lines has a box on each line, and neither reaches past its words`() {
        val boxes = twoLines.phraseBoxes(rangeOf("very rounded corners"))

        assertEquals(2, twoLines.lineCount)
        assertEquals(listOf(twoLines.boxAround("very rounded"), twoLines.boxAround("corners")), boxes)
    }

    @Test
    fun `a phrase that ends or starts at the end of a line has one box`() {
        assertEquals(listOf(twoLines.boxAround("very rounded")), twoLines.phraseBoxes(rangeOf("very rounded")))
        assertEquals(listOf(twoLines.boxAround("corners")), twoLines.phraseBoxes(rangeOf("corners")))
    }

    @Test
    fun `the colors of the groups are primary, secondary and tertiary`() {
        val colors = lightColorScheme()
        val primary = colors.primaryContainer to colors.onPrimaryContainer
        val secondary = colors.secondaryContainer to colors.onSecondaryContainer
        val tertiary = colors.tertiaryContainer to colors.onTertiaryContainer

        assertEquals(
            mapOf(
                TokenPanel.COLORS to primary,
                TokenPanel.SHAPE to secondary,
                TokenPanel.TYPE to tertiary,
                TokenPanel.MOTION to tertiary,
            ),
            TokenPanel.entries.associateWith { it.containerColor(colors) to it.contentColor(colors) },
        )
    }

    @Test
    fun `a color always comes with the same sticker, the cookie, the clover or the burst`() {
        val colors = lightColorScheme()

        assertEquals(
            setOf(
                colors.primaryContainer to StickerShape.COOKIE,
                colors.secondaryContainer to StickerShape.CLOVER,
                colors.tertiaryContainer to StickerShape.BURST,
            ),
            TokenPanel.entries.map { it.containerColor(colors) to it.sticker }.toSet(),
        )
    }

    private fun rangeOf(words: String): TextRange {
        val start = PROMPT.indexOf(words)
        return TextRange(start, start + words.length)
    }

    private fun TextLayoutResult.boxAround(words: String): Rect {
        val range = rangeOf(words)
        val first = getBoundingBox(range.start)
        val last = getBoundingBox(range.end - 1)
        return Rect(first.topLeft, last.bottomRight)
    }
}
