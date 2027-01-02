package dev.taiphuong.motif.feature.detail.impl.component.prompt

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.theme.CodeTextStyle
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_copy_adds_imports
import dev.taiphuong.motif.feature.detail.impl.detail_show_all_lines
import dev.taiphuong.motif.feature.detail.impl.detail_show_less
import org.jetbrains.compose.resources.stringResource

private const val FIRST_LINES = 20

@Composable
internal fun CodePanel(code: String, importsToAdd: Int?) {
    var showsAll by rememberSaveable { mutableStateOf(false) }
    val lines = code.trimEnd().lines()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (importsToAdd != null) {
            Text(
                text = stringResource(Res.string.detail_copy_adds_imports, importsToAdd.withPhoneDigits()),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        CodeText(lines = if (showsAll) lines else lines.take(FIRST_LINES))
        if (lines.size > FIRST_LINES) {
            QuietButton(onClick = { showsAll = !showsAll }) {
                Text(
                    text = if (showsAll) {
                        stringResource(Res.string.detail_show_less)
                    } else {
                        stringResource(Res.string.detail_show_all_lines, lines.size.withPhoneDigits())
                    },
                )
            }
        }
    }
}

@Composable
private fun CodeText(lines: List<String>) {
    Text(
        text = lines.joinToString("\n"),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .horizontalScroll(rememberScrollState())
            .padding(12.dp),
        style = CodeTextStyle,
        color = MaterialTheme.colorScheme.onSurface,
        softWrap = false,
    )
}
