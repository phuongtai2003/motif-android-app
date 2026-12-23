package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.taiphuong.motif.core.designsystem.BackButton
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.StickerShape
import dev.taiphuong.motif.core.designsystem.stickerShape

@Composable
internal fun DetailTopBar(
    title: String,
    canExpand: Boolean,
    isExpanded: Boolean,
    onBack: () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
) {
    TopAppBar(
        title = { Text(text = title, style = MaterialTheme.typography.titleLargeEmphasized) },
        navigationIcon = { BackButton(onClick = onBack) },
        actions = { if (canExpand) ExpandButton(isExpanded, onExpandedChange) },
    )
}

@Composable
private fun ExpandButton(isExpanded: Boolean, onExpandedChange: (Boolean) -> Unit) {
    FilledTonalIconToggleButton(
        checked = isExpanded,
        onCheckedChange = onExpandedChange,
        shape = stickerShape(StickerShape.COOKIE),
        colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            checkedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Icon(
            painter = painterResource(if (isExpanded) MotifIcons.Collapse else MotifIcons.Expand),
            contentDescription = stringResource(if (isExpanded) R.string.detail_collapse else R.string.detail_expand),
        )
    }
}
