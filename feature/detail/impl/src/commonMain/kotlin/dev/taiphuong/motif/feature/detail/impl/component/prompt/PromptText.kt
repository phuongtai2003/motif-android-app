package dev.taiphuong.motif.feature.detail.impl.component.prompt

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.PromptSegment.Phrase
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_selected_phrase
import dev.taiphuong.motif.feature.detail.impl.tokenLabels
import org.jetbrains.compose.resources.stringResource

private val GapBetweenLines = 2.dp
private val SmallestPhraseTarget = 48.dp

internal data class PhraseBox(val token: String, val bounds: Rect)

@Composable
internal fun PromptText(prompt: CompiledPrompt, highlightedToken: String?, onPhraseClick: ((String) -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val boxShape = MaterialTheme.shapes.small
    val phrases = remember(prompt) { phrasesOf(prompt) }
    val selectedPhrase = phrases.map { it.item }
        .filter { it.token == highlightedToken }
        .distinct()
        .joinToString { it.text }
    val selectedDescription = stringResource(Res.string.detail_selected_phrase, selectedPhrase)
    var boxes by remember { mutableStateOf(emptyList<PhraseBox>()) }
    Text(
        text = remember(prompt, highlightedToken, colors) {
            styledPrompt(prompt.text, phrases, highlightedToken, colors)
        },
        style = MaterialTheme.typography.bodyLarge,
        color = colors.onSurface,
        onTextLayout = { boxes = it.boxesOf(phrases) },
        modifier = Modifier
            .drawBehind {
                boxes.forEach { drawBox(it.bounds, boxShape, colors.phraseContainer(it.token, highlightedToken)) }
            }
            .pointerInput(onPhraseClick) {
                if (onPhraseClick == null) return@pointerInput
                detectTapGestures { position ->
                    boxes.touchedAt(position, SmallestPhraseTarget.toPx(), size.toSize())
                        ?.let { onPhraseClick(it.token) }
                }
            }
            .semantics {
                if (onPhraseClick != null) customActions = phrases.map { phraseAction(it.item, onPhraseClick) }
                if (selectedPhrase.isNotEmpty()) stateDescription = selectedDescription
            },
    )
}

private fun phrasesOf(prompt: CompiledPrompt): List<AnnotatedString.Range<Phrase>> {
    var end = 0
    return prompt.segments.mapNotNull { segment ->
        val start = end
        end += segment.text.length
        if (segment is Phrase) AnnotatedString.Range(segment, start, end) else null
    }
}

private fun styledPrompt(
    promptText: String,
    phrases: List<AnnotatedString.Range<Phrase>>,
    highlightedToken: String?,
    colors: ColorScheme,
) = AnnotatedString(
    text = promptText,
    spanStyles = phrases.map { phrase ->
        val style = SpanStyle(color = colors.phraseContent(phrase.item.token, highlightedToken))
        AnnotatedString.Range(style, phrase.start, phrase.end)
    },
)

private fun ColorScheme.phraseContainer(token: String, highlightedToken: String?): Color =
    if (token == highlightedToken) primary else tokenLabels.getValue(token).panel.containerColor(this)

private fun ColorScheme.phraseContent(token: String, highlightedToken: String?): Color =
    if (token == highlightedToken) onPrimary else tokenLabels.getValue(token).panel.contentColor(this)

private fun phraseAction(phrase: Phrase, onPhraseClick: (String) -> Unit) =
    CustomAccessibilityAction(label = phrase.text) {
        onPhraseClick(phrase.token)
        true
    }

private fun DrawScope.drawBox(bounds: Rect, shape: Shape, color: Color) {
    val gap = GapBetweenLines.toPx()
    val boxSize = Size(bounds.width, bounds.height - gap)
    translate(bounds.left, bounds.top + gap / 2) {
        drawOutline(shape.createOutline(boxSize, layoutDirection, density = this), color)
    }
}

internal fun List<PhraseBox>.touchedAt(position: Offset, smallestTarget: Float, textSize: Size): PhraseBox? =
    find { position in it.bounds }
        ?: filter { position in it.bounds.grownTo(smallestTarget).movedInto(textSize) }
            .minByOrNull { it.bounds.distanceTo(position) }

private fun Rect.grownTo(smallestSide: Float): Rect {
    val grownSize = Size(maxOf(width, smallestSide), maxOf(height, smallestSide))
    return Rect(center - grownSize.center, grownSize)
}

private fun Rect.movedInto(textSize: Size): Rect {
    val fittingSize = Size(minOf(width, textSize.width), minOf(height, textSize.height))
    val insideText = Offset(
        x = left.coerceIn(0f, textSize.width - fittingSize.width),
        y = top.coerceIn(0f, textSize.height - fittingSize.height),
    )
    return Rect(insideText, fittingSize)
}

private fun Rect.distanceTo(position: Offset): Float {
    val nearestPoint = Offset(position.x.coerceIn(left, right), position.y.coerceIn(top, bottom))
    return (position - nearestPoint).getDistance()
}

private fun TextLayoutResult.boxesOf(phrases: List<AnnotatedString.Range<Phrase>>): List<PhraseBox> =
    phrases.flatMap { phrase ->
        phraseBoxes(TextRange(phrase.start, phrase.end)).map { PhraseBox(phrase.item.token, it) }
    }

internal fun TextLayoutResult.phraseBoxes(range: TextRange): List<Rect> {
    val lines = getLineForOffset(range.start)..getLineForOffset(range.end - 1)
    return lines.map { line ->
        val firstCharacter = maxOf(range.start, getLineStart(line))
        val lastCharacter = minOf(range.end, getLineEnd(line, visibleEnd = true)) - 1
        Rect(getBoundingBox(firstCharacter).topLeft, getBoundingBox(lastCharacter).bottomRight)
    }
}
