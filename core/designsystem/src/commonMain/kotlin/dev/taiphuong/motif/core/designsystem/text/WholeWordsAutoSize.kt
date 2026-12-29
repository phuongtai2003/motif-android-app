package dev.taiphuong.motif.core.designsystem.text

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

data class WholeWordsAutoSize(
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
