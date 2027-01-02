package dev.taiphuong.motif.core.render.widget.pieces

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.EmojiFont
import dev.taiphuong.motif.core.render.blocks.withFontOf
import dev.taiphuong.motif.core.render.designTextStyle
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.TextPlate
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val GLYPH_PADDING_PX = 12
private const val LINE_HEIGHT_MULTIPLIER = 1.5f
private const val SURROUNDING_DIGIT = "0"

class TextPiece(
    val live: LiveText,
    val text: String,
    val isBetweenDigits: Boolean = false,
)

class PiecePlace(
    val y: Int,
    val width: Int,
    val height: Int,
    val left: Float,
    val top: Float,
    val advance: Float,
    val advances: Map<String, Float>,
)

@Composable
fun TextPieces(recipe: Recipe, pieces: List<TextPiece>, onPlaced: (Int, PiecePlace) -> Unit) {
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    val baseStyle = designTextStyle.withFontOf(tokens)
    val measurer = rememberTextMeasurer(cacheSize = 0)
    Layout(
        content = {
            pieces.forEachIndexed { index, piece ->
                val siblings = siblingsOf(piece, pieces)
                SinglePiece(
                    piece = piece,
                    baseStyle = baseStyle,
                    advancesFor = { style ->
                        siblings.associate { it.text to measurer.advanceBetween(piece, it, style) }
                    },
                    onPlaced = { onPlaced(index, it) },
                )
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            var y = 0
            placeables.forEach { placeable ->
                placeable.place(0, y)
                y += placeable.height
            }
        }
    }
}

private fun siblingsOf(piece: TextPiece, all: List<TextPiece>): List<TextPiece> =
    if (piece.live.plate == null && piece.text.length == 1) {
        all.filter { it.live.name == piece.live.name }
    } else {
        emptyList()
    }

@Composable
private fun SinglePiece(
    piece: TextPiece,
    baseStyle: TextStyle,
    advancesFor: (TextStyle) -> Map<String, Float>,
    onPlaced: (PiecePlace) -> Unit,
) {
    val live = piece.live
    val style = baseStyle.merge(live.textStyle())
    val advances = remember(style) { advancesFor(style) }
    val text = piece.styledText()
    var layoutResult: TextLayoutResult? = null
    val plate = live.plate
    Layout(
        content = {
            if (plate != null) {
                Box(
                    Modifier.background(
                        Color(plate.color),
                        RoundedCornerShape(minOf(plate.radius, plate.height / 2).dp),
                    ),
                )
            }
            BasicText(text, style = style, softWrap = false, onTextLayout = { layoutResult = it })
        },
    ) { measurables, _ ->
        val textPlaceable = measurables.last().measure(Constraints())
        val result = checkNotNull(layoutResult)
        val start = if (piece.isBetweenDigits) result.getHorizontalPosition(1, true) else 0f
        val end = if (piece.isBetweenDigits) result.getHorizontalPosition(2, true) else result.getLineRight(0)
        val advance = end - start
        if (plate == null) {
            placePlainPiece(textPlaceable, start, advance, advances, onPlaced)
        } else {
            val platePlaceable = measurables.first().measure(
                Constraints.fixed(
                    width = (advance + 2 * (live.left - plate.left) * density).roundToInt(),
                    height = (plate.height * density).roundToInt(),
                ),
            )
            placePlatePiece(live, plate, platePlaceable, textPlaceable, advance, onPlaced)
        }
    }
}

private fun MeasureScope.placePlainPiece(
    textPlaceable: Placeable,
    start: Float,
    advance: Float,
    advances: Map<String, Float>,
    onPlaced: (PiecePlace) -> Unit,
): MeasureResult {
    val baseline = textPlaceable[FirstBaseline]
    val width = ceil(advance).toInt() + 2 * GLYPH_PADDING_PX
    val height = textPlaceable.height + 2 * GLYPH_PADDING_PX
    val roundedX = (GLYPH_PADDING_PX - start).roundToInt()
    val fractionalX = GLYPH_PADDING_PX - start - roundedX
    return layout(width, height) {
        textPlaceable.placeWithLayer(roundedX, GLYPH_PADDING_PX) { translationX = fractionalX }
        val y = coordinates?.let { it.parentLayoutCoordinates?.localPositionOf(it)?.y?.roundToInt() } ?: 0
        onPlaced(
            PiecePlace(
                y = y,
                width = width,
                height = height,
                left = -GLYPH_PADDING_PX.toFloat(),
                top = -(GLYPH_PADDING_PX + baseline).toFloat(),
                advance = advance,
                advances = advances,
            ),
        )
    }
}

private fun MeasureScope.placePlatePiece(
    live: LiveText,
    plate: TextPlate,
    platePlaceable: Placeable,
    textPlaceable: Placeable,
    advance: Float,
    onPlaced: (PiecePlace) -> Unit,
): MeasureResult {
    val baseline = textPlaceable[FirstBaseline]
    val horizontalInset = (live.left - plate.left) * density
    val textTop = (live.baseline - plate.top) * density - baseline
    return layout(platePlaceable.width, platePlaceable.height) {
        platePlaceable.place(0, 0)
        textPlaceable.place(horizontalInset.roundToInt(), textTop.roundToInt())
        val y = coordinates?.let { it.parentLayoutCoordinates?.localPositionOf(it)?.y?.roundToInt() } ?: 0
        onPlaced(
            PiecePlace(
                y = y,
                width = platePlaceable.width,
                height = platePlaceable.height,
                left = -horizontalInset,
                top = (plate.top - live.baseline) * density,
                advance = advance,
                advances = emptyMap(),
            ),
        )
    }
}

private fun LiveText.textStyle(): TextStyle = TextStyle(
    color = Color(color),
    fontSize = size.sp,
    fontFamily = if (name == LiveTextName.SKY || name == LiveTextName.HOUR_SKY) EmojiFont else null,
    fontWeight = if (isBold || isCapitals) FontWeight.Bold else FontWeight.Normal,
    letterSpacing = letterSpacing.sp,
    lineHeight = (size * LINE_HEIGHT_MULTIPLIER).sp,
)

private fun TextPiece.styledText(): AnnotatedString = buildAnnotatedString {
    val hidden = SpanStyle(color = Color.Transparent)
    if (isBetweenDigits) withStyle(hidden) { append(SURROUNDING_DIGIT) }
    append(text)
    if (isBetweenDigits) withStyle(hidden) { append(SURROUNDING_DIGIT) }
}

private fun TextMeasurer.advanceBetween(piece: TextPiece, next: TextPiece, style: TextStyle): Float {
    val sample = SURROUNDING_DIGIT + piece.text + next.text + SURROUNDING_DIGIT
    val layout = measure(sample, style, softWrap = false, maxLines = 1)
    return layout.getHorizontalPosition(1 + piece.text.length, true) - layout.getHorizontalPosition(1, true)
}
