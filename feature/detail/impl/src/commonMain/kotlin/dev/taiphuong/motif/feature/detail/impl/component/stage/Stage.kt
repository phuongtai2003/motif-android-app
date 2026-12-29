package dev.taiphuong.motif.feature.detail.impl.component.stage

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.core.render.DesignFrame
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.feature.detail.impl.DesignSize
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_size_foldable
import dev.taiphuong.motif.feature.detail.impl.detail_size_phone
import dev.taiphuong.motif.feature.detail.impl.detail_size_tablet
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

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

private val DesignSize.label: StringResource
    get() = when (this) {
        DesignSize.PHONE -> Res.string.detail_size_phone
        DesignSize.FOLDABLE -> Res.string.detail_size_foldable
        DesignSize.TABLET -> Res.string.detail_size_tablet
    }
