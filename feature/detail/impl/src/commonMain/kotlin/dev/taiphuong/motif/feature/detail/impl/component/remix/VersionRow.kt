package dev.taiphuong.motif.feature.detail.impl.component.remix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.pick.PickButton
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.VersionKind
import dev.taiphuong.motif.domain.generation.remix.RemixWish
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_remix_by_hand
import dev.taiphuong.motif.feature.detail.impl.detail_remix_original
import dev.taiphuong.motif.feature.detail.impl.detail_remix_version
import org.jetbrains.compose.resources.stringResource

private val VersionSize = 104.dp

@Composable
internal fun VersionRow(
    versions: List<DesignVersion>,
    shownDesign: DesignId?,
    enabled: Boolean,
    onVersionClick: (DesignId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shownIndex = versions.indexOfFirst { it.design.id == shownDesign }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = shownIndex.coerceAtLeast(0))
    LaunchedEffect(shownIndex) {
        if (shownIndex >= 0) listState.animateScrollToItem(shownIndex)
    }
    LazyRow(modifier = modifier, state = listState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(versions, key = { _, version -> version.design.id.value }) { index, version ->
            val name = version.kind.displayName()
            val description = stringResource(
                Res.string.detail_remix_version,
                name,
                (index + 1).withPhoneDigits(),
                versions.size.withPhoneDigits(),
            )
            PickButton(
                name = name,
                isPicked = index == shownIndex,
                onClick = { onVersionClick(version.design.id) },
                modifier = Modifier.width(VersionSize).semantics { contentDescription = description },
                enabled = enabled,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                DesignPreview(version.design.recipe, Modifier.height(VersionSize).clip(MaterialTheme.shapes.small))
            }
        }
    }
}

@Composable
private fun VersionKind.displayName(): String = when (this) {
    VersionKind.First -> stringResource(Res.string.detail_remix_original)

    VersionKind.ByHand -> stringResource(Res.string.detail_remix_by_hand)

    is VersionKind.Remix ->
        RemixWish.entries.find { it.words == wish }?.let { stringResource(it.displayName) } ?: wish
}
