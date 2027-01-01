package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WidgetSize

private const val SMALLEST_SIZE = 10
private const val LINE_HEIGHT = 1.24f
private val word = Regex("\\S+")

@Composable
internal fun QuoteWidget(design: WidgetDesign, size: WidgetSize) {
    when (size) {
        WidgetSize.SMALL -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Picture(design, 40.dp)
            Box(Modifier.weight(1f), contentAlignment = Alignment.BottomStart) {
                Quote(design, largestSize = 18, mostLines = 4, fitsHeight = true)
            }
        }

        WidgetSize.WIDE -> Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Caption(design)
                Quote(design, largestSize = 23, mostLines = 3)
            }
            Picture(design, 92.dp)
        }

        WidgetSize.LARGE -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            WidePicture(design, 130.dp)
            Caption(design)
            Quote(design, largestSize = 34, mostLines = 3)
        }
    }
}

@Composable
private fun Quote(design: WidgetDesign, largestSize: Int, mostLines: Int, fitsHeight: Boolean = false) {
    val quote = design.block(BlockKind.HEADING).value(0)
    val colors = design.colors
    when (design.lookOf(BlockKind.HEADING)) {
        BlockLook.HEADING_MARKER -> Box(
            Modifier
                .part("primary", "radius")
                .background(colors.primary, design.tokens.shape())
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            FittingLines(quote, largestSize, mostLines, fitsHeight, colors.onPrimary, "primary")
        }

        BlockLook.HEADING_COLORED -> FittingLines(quote, largestSize, mostLines, fitsHeight, colors.strong, "primary")

        else -> FittingLines(quote, largestSize, mostLines, fitsHeight, colors.text, "text")
    }
}

@Composable
private fun FittingLines(
    text: String,
    largestSize: Int,
    mostLines: Int,
    fitsHeight: Boolean,
    color: Color,
    colorToken: String,
) {
    val style = TextStyle(fontSize = largestSize.sp, lineHeight = LINE_HEIGHT.em, fontWeight = FontWeight.Bold)
    val oneLine = rememberOneLine(text, style)
    val words = remember(oneLine) { oneLine.placesOfWords() }
    BoxWithConstraints {
        val room = constraints.maxWidth * ROOM_FOR_ROUNDING
        val height = if (fitsHeight) maxHeight.value else Float.POSITIVE_INFINITY
        val size = (largestSize downTo SMALLEST_SIZE).firstOrNull {
            val lines = words.linesIn(room * largestSize / it)
            lines <= mostLines && lines * it * LINE_HEIGHT <= height
        } ?: SMALLEST_SIZE
        BlockText(text, style.copy(fontSize = size.sp), color, mostLines = mostLines, colorToken = colorToken)
    }
}

private class WordPlace(val start: Float, val end: Float)

private fun TextLayoutResult.placesOfWords(): List<WordPlace> =
    word.findAll(layoutInput.text).map { match ->
        WordPlace(
            start = getHorizontalPosition(match.range.first, usePrimaryDirection = true),
            end = getHorizontalPosition(match.range.last + 1, usePrimaryDirection = true),
        )
    }.toList()

private fun List<WordPlace>.linesIn(room: Float): Int {
    val startsOfLines = mutableListOf(0f)
    forEach { word ->
        if (word.end - word.start > room) return Int.MAX_VALUE
        if (word.end - startsOfLines.last() > room) startsOfLines += word.start
    }
    return startsOfLines.size
}
