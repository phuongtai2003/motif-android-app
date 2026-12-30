package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import dev.taiphuong.motif.core.designsystem.text.withRelativeLineHeight

@Composable
fun FittingTitle(
    title: String,
    modifier: Modifier = Modifier,
    maxHeight: Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
) {
    val style = MaterialTheme.typography.titleLargeEmphasized
    Text(
        text = title,
        style = style.withRelativeLineHeight(),
        autoSize = TextAutoSize.StepBased(
            minFontSize = MaterialTheme.typography.labelSmall.fontSize,
            maxFontSize = style.fontSize,
        ),
        modifier = modifier.heightIn(max = maxHeight),
    )
}
