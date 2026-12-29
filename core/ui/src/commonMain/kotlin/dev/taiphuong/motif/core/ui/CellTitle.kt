package dev.taiphuong.motif.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.designsystem.text.WholeWordsAutoSize
import dev.taiphuong.motif.core.designsystem.text.withRelativeLineHeight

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
        style = style.withRelativeLineHeight(),
    )
}
