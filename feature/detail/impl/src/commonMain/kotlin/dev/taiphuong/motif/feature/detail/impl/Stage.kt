package dev.taiphuong.motif.feature.detail.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.ChoiceButtons
import dev.taiphuong.motif.core.render.DesignFrame
import dev.taiphuong.motif.domain.design.Recipe

@Composable
internal fun Stage(
    recipe: Recipe,
    size: DesignSize,
    highlightedToken: String?,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.extraLarge
    DesignFrame(
        recipe = recipe,
        width = size.width.dp,
        height = size.height.dp,
        highlightedToken = highlightedToken,
        modifier = modifier
            .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, shape)
            .clip(shape),
    )
}

@Composable
internal fun SizeButtons(
    selectedSize: DesignSize,
    onSizeSelect: (DesignSize) -> Unit,
    modifier: Modifier = Modifier,
) {
    ChoiceButtons(
        labels = DesignSize.entries.map { stringResource(it.label) },
        selectedIndex = selectedSize.ordinal,
        onSelect = { onSizeSelect(DesignSize.entries[it]) },
        modifier = modifier,
    )
}

@get:StringRes
private val DesignSize.label: Int
    get() = when (this) {
        DesignSize.PHONE -> R.string.detail_size_phone
        DesignSize.FOLDABLE -> R.string.detail_size_foldable
        DesignSize.TABLET -> R.string.detail_size_tablet
    }
