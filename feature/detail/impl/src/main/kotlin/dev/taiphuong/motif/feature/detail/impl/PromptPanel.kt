package dev.taiphuong.motif.feature.detail.impl

import android.content.ClipData
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.GlassSurface
import dev.taiphuong.motif.domain.design.CompiledPrompt
import dev.taiphuong.motif.domain.design.PromptSegment
import kotlinx.coroutines.launch

@Composable
internal fun PromptPanel(
    prompt: CompiledPrompt,
    highlightedToken: String?,
    includeScreenSizes: Boolean,
    onPhraseClick: (String) -> Unit,
    onIncludeScreenSizesChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSurface(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp)) {
            HeadingRow(promptText = prompt.text)
            Text(
                text = promptWithLinks(prompt, highlightedToken, MaterialTheme.colorScheme.primary, onPhraseClick),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ScreenSizesRow(checked = includeScreenSizes, onCheckedChange = onIncludeScreenSizesChange)
        }
    }
}

@Composable
private fun HeadingRow(promptText: String) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val heading = stringResource(R.string.detail_prompt)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        TextButton(
            onClick = {
                scope.launch { clipboard.setClipEntry(ClipData.newPlainText(heading, promptText).toClipEntry()) }
            },
        ) {
            Text(text = stringResource(R.string.detail_copy))
        }
    }
}

@Composable
private fun ScreenSizesRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.detail_include_screen_sizes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}

private fun promptWithLinks(
    prompt: CompiledPrompt,
    highlightedToken: String?,
    linkColor: Color,
    onPhraseClick: (String) -> Unit,
): AnnotatedString {
    val phraseStyle = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)
    val highlightedStyle = phraseStyle.copy(background = linkColor.copy(alpha = 0.16f))
    return buildAnnotatedString {
        prompt.segments.forEach { segment ->
            when (segment) {
                is PromptSegment.Plain -> append(segment.text)
                is PromptSegment.Phrase -> {
                    val style = if (segment.token == highlightedToken) highlightedStyle else phraseStyle
                    val link = LinkAnnotation.Clickable(segment.token, TextLinkStyles(style)) {
                        onPhraseClick(segment.token)
                    }
                    withLink(link) { append(segment.text) }
                }
            }
        }
    }
}
