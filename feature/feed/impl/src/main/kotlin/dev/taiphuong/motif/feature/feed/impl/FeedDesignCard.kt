package dev.taiphuong.motif.feature.feed.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.DisplayOnly
import dev.taiphuong.motif.core.designsystem.Sticker
import dev.taiphuong.motif.core.designsystem.StickerShape
import dev.taiphuong.motif.core.render.DesignFrame
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.Recipe

private val PreviewSize = DpSize(528.dp, 440.dp)

@Composable
internal fun FeedDesignCard(card: FeedCard, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(card.type.descriptionId(), card.title)
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        DesignPreview(recipe = card.recipe, modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleSmallEmphasized,
                modifier = Modifier.weight(1f).semantics { contentDescription = description },
            )
            TypeSticker(type = card.type, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun DesignPreview(recipe: Recipe, modifier: Modifier) {
    val densityWithNormalFontSize = Density(LocalDensity.current.density, fontScale = 1f)
    DisplayOnly(
        modifier = modifier
            .aspectRatio(PreviewSize.width / PreviewSize.height)
            .clip(MaterialTheme.shapes.large),
    ) {
        CompositionLocalProvider(LocalDensity provides densityWithNormalFontSize) {
            DesignFrame(
                recipe = recipe,
                width = PreviewSize.width,
                height = PreviewSize.height,
                highlightedToken = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun TypeSticker(type: ComponentType, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    when (type) {
        ComponentType.CARD -> Sticker(StickerShape.CLOVER, colors.secondaryContainer, modifier)
        ComponentType.BUTTON -> Sticker(StickerShape.BURST, colors.tertiaryContainer, modifier)
        else -> Sticker(StickerShape.COOKIE, colors.primaryContainer, modifier)
    }
}

@StringRes
private fun ComponentType.descriptionId(): Int = when (this) {
    ComponentType.CARD -> R.string.feed_design_card
    ComponentType.BUTTON -> R.string.feed_design_button
    ComponentType.INPUT -> R.string.feed_design_input
    ComponentType.TOGGLE -> R.string.feed_design_toggle
    ComponentType.NAVIGATION -> R.string.feed_design_navigation
    ComponentType.LIST -> R.string.feed_design_list
    ComponentType.CHART -> R.string.feed_design_chart
    ComponentType.LOADER -> R.string.feed_design_loader
    ComponentType.DATE_PICKER -> R.string.feed_design_date_picker
    ComponentType.EMPTY_STATE -> R.string.feed_design_empty_state
}
