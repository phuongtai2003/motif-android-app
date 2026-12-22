package dev.taiphuong.motif.feature.detail.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignFrame
import dev.taiphuong.motif.domain.design.Recipe

@Composable
internal fun Stage(
    recipe: Recipe,
    size: DesignSize,
    highlightedToken: String?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    DesignFrame(
        recipe = recipe,
        width = size.width.dp,
        height = size.height.dp,
        highlightedToken = highlightedToken,
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f), shape)
            .border(Dp.Hairline, MaterialTheme.colorScheme.outline, shape)
            .padding(8.dp),
    )
}

@Composable
internal fun SizeRow(
    selectedSize: DesignSize,
    isExpanded: Boolean,
    onSizeSelect: (DesignSize) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        SingleChoiceSegmentedButtonRow {
            DesignSize.entries.forEachIndexed { index, size ->
                SegmentedButton(
                    selected = size == selectedSize,
                    onClick = { onSizeSelect(size) },
                    shape = SegmentedButtonDefaults.itemShape(index, DesignSize.entries.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(0.dp),
                    icon = {},
                ) {
                    Text(
                        text = stringResource(size.label),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 10.sp,
                            maxFontSize = MaterialTheme.typography.labelLarge.fontSize,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
        TextButton(onClick = { onExpandedChange(!isExpanded) }) {
            Text(text = stringResource(if (isExpanded) R.string.detail_collapse else R.string.detail_expand))
        }
    }
}

@get:StringRes
private val DesignSize.label: Int
    get() = when (this) {
        DesignSize.PHONE -> R.string.detail_size_phone
        DesignSize.FOLDABLE -> R.string.detail_size_foldable
        DesignSize.TABLET -> R.string.detail_size_tablet
    }
