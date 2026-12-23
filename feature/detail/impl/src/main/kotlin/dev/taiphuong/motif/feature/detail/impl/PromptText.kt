package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDecoration
import dev.taiphuong.motif.domain.design.CompiledPrompt
import dev.taiphuong.motif.domain.design.PromptSegment

@Composable
internal fun PromptText(prompt: CompiledPrompt, highlightedToken: String?, onPhraseClick: (String) -> Unit) {
    val phrases = remember(prompt) { phrasesOf(prompt) }
    val phraseColor = MaterialTheme.colorScheme.primary
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = remember(prompt, highlightedToken, phraseColor) {
            styledPrompt(prompt.text, phrases, highlightedToken, phraseColor)
        },
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        onTextLayout = { layout = it },
        modifier = Modifier
            .pointerInput(phrases, onPhraseClick) {
                detectTapGestures { position ->
                    val character = layout?.characterAt(position)
                    phrases.find { character in it.start..<it.end }?.let { onPhraseClick(it.item) }
                }
            }
            .semantics {
                customActions = phrases.map { phrase ->
                    CustomAccessibilityAction(label = prompt.text.substring(phrase.start, phrase.end)) {
                        onPhraseClick(phrase.item)
                        true
                    }
                }
            },
    )
}

private fun phrasesOf(prompt: CompiledPrompt): List<AnnotatedString.Range<String>> {
    var end = 0
    return prompt.segments.mapNotNull { segment ->
        val start = end
        end += segment.text.length
        if (segment is PromptSegment.Phrase) AnnotatedString.Range(segment.token, start, end) else null
    }
}

private fun styledPrompt(
    promptText: String,
    phrases: List<AnnotatedString.Range<String>>,
    highlightedToken: String?,
    phraseColor: Color,
): AnnotatedString {
    val phraseStyle = SpanStyle(color = phraseColor, textDecoration = TextDecoration.Underline)
    val highlightedStyle = phraseStyle.copy(background = phraseColor.copy(alpha = 0.16f))
    return AnnotatedString(
        text = promptText,
        spanStyles = phrases.map { phrase ->
            val style = if (phrase.item == highlightedToken) highlightedStyle else phraseStyle
            AnnotatedString.Range(style, phrase.start, phrase.end)
        },
    )
}

private fun TextLayoutResult.characterAt(position: Offset): Int? {
    val nearestGap = getOffsetForPosition(position)
    return listOf(nearestGap - 1, nearestGap).firstOrNull { index ->
        index in layoutInput.text.indices && position in getBoundingBox(index)
    }
}
