package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private val SmallestTitleSize = 9.sp

@Composable
internal fun CellTitle(title: String, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.titleSmallEmphasized
    Text(
        text = title,
        modifier = modifier,
        autoSize = WholeWordsAutoSize(
            minFontSize = SmallestTitleSize,
            maxFontSize = style.fontSize,
        ),
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
        style = style.copy(lineHeight = style.relativeLineHeight().em),
    )
}

private fun TextStyle.relativeLineHeight(): Float = lineHeight.value / fontSize.value

private data class WholeWordsAutoSize(
    private val minFontSize: TextUnit,
    private val maxFontSize: TextUnit,
) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(constraints: Constraints, text: AnnotatedString): TextUnit {
        var fontSize = maxFontSize
        while (fontSize > minFontSize && !longestWordFits(constraints, text, fontSize)) {
            fontSize = maxOf(fontSize.value - 1, minFontSize.value).sp
        }
        return fontSize
    }

    private fun TextAutoSizeLayoutScope.longestWordFits(
        constraints: Constraints,
        text: AnnotatedString,
        fontSize: TextUnit,
    ): Boolean {
        val layout = performLayout(constraints, text, fontSize)
        return layout.multiParagraph.minIntrinsicWidth <= constraints.maxWidth
    }
}
