package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em

@Composable
fun FittingTitle(
    title: String,
    modifier: Modifier = Modifier,
    maxHeight: Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
) {
    val style = MaterialTheme.typography.titleLargeEmphasized
    Text(
        text = title,
        style = style.copy(lineHeight = style.relativeLineHeight().em),
        autoSize = TextAutoSize.StepBased(
            minFontSize = MaterialTheme.typography.labelSmall.fontSize,
            maxFontSize = style.fontSize,
        ),
        modifier = modifier.heightIn(max = maxHeight),
    )
}

private fun TextStyle.relativeLineHeight(): Float = lineHeight.value / fontSize.value
