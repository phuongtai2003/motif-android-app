package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
import dev.taiphuong.motif.feature.settings.impl.component.IconSticker
import dev.taiphuong.motif.feature.settings.impl.component.animated
import dev.taiphuong.motif.feature.settings.impl.settings_model_in_use
import dev.taiphuong.motif.feature.settings.impl.settings_model_recommended
import dev.taiphuong.motif.feature.settings.impl.settings_model_slow
import org.jetbrains.compose.resources.stringResource

private val ModelStickerSize = 24.dp

@Composable
internal fun ModelCard(
    item: ModelItem,
    canStartDownload: Boolean,
    onIntent: (AiModelsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val cardColor = if (item.isPicked) colors.primaryContainer else colors.surfaceContainer
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = animated(cardColor),
            contentColor = animated(contentColorFor(cardColor)),
        ),
    ) {
        Column(
            modifier = Modifier
                .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NameAndMark(item)
            ModelFacts(item)
            ModelProgress(item)
            StateAndButtons(item, canStartDownload, onIntent)
        }
    }
}

@Composable
private fun NameAndMark(item: ModelItem) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        StickerAndName(item, Modifier.padding(end = 8.dp))
        MarkOrNote(item)
    }
}

@Composable
private fun StickerAndName(item: ModelItem, modifier: Modifier = Modifier) {
    val inUse = stringResource(Res.string.settings_model_in_use)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ModelSticker(item.isPicked)
        Text(
            text = item.info.name,
            modifier = Modifier.semantics {
                heading()
                if (item.isPicked) stateDescription = inUse
            },
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
    }
}

@Composable
private fun ModelSticker(isPicked: Boolean) {
    val colors = MaterialTheme.colorScheme
    val size = Modifier.size(ModelStickerSize)
    if (isPicked) {
        IconSticker(MotifIcons.Check, StickerShape.COOKIE, colors.primary, size)
    } else {
        Sticker(StickerShape.CLOVER, colors.secondaryContainer, size)
    }
}

@Composable
private fun MarkOrNote(item: ModelItem) {
    val colors = MaterialTheme.colorScheme
    if (item.isRecommended) Label(stringResource(Res.string.settings_model_recommended), colors.tertiaryContainer)
    if (item.info.isSlow) Label(stringResource(Res.string.settings_model_slow), colors.secondaryContainer)
}

@Composable
private fun Label(text: String, color: Color) {
    Text(
        text = text,
        modifier = Modifier
            .background(color, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        color = contentColorFor(color),
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
private fun ModelFacts(item: ModelItem) {
    val color = if (item.isPicked) LocalContentColor.current else MaterialTheme.colorScheme.onSurfaceVariant
    Text(text = item.info.description, color = color, style = MaterialTheme.typography.bodyMedium)
    Text(text = sizeAndMemoryText(item.info), color = color, style = sizeTextStyle())
}

@Composable
private fun StateAndButtons(item: ModelItem, canStartDownload: Boolean, onIntent: (AiModelsIntent) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        StateText(item)
        ModelButtons(item, canStartDownload, onIntent, Modifier.weight(1f))
    }
}

@Composable
private fun StateText(item: ModelItem) {
    val isError = item.state is ModelState.Failed
    Text(
        text = stateText(item),
        modifier = Modifier.semantics { if (isError) liveRegion = LiveRegionMode.Polite },
        color = if (isError) MaterialTheme.colorScheme.error else LocalContentColor.current,
        style = sizeTextStyle(),
    )
}

@Composable
private fun sizeTextStyle(): TextStyle = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
