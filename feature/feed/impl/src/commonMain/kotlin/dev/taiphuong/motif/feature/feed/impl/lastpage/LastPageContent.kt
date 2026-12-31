package dev.taiphuong.motif.feature.feed.impl.lastpage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.feed.impl.Res
import dev.taiphuong.motif.feature.feed.impl.component.FeedFooter
import dev.taiphuong.motif.feature.feed.impl.component.FooterLine
import dev.taiphuong.motif.feature.feed.impl.component.LoadMoreFooter
import dev.taiphuong.motif.feature.feed.impl.feed_last_page_end
import dev.taiphuong.motif.feature.feed.impl.feed_last_page_more
import dev.taiphuong.motif.feature.feed.impl.feed_last_page_more_hint
import org.jetbrains.compose.resources.stringResource

private val LowestWindowWithSticker = 480.dp
private val LargestWidth = 480.dp

@Composable
internal fun LastPageContent(
    state: LastPageUiState,
    onIntent: (LastPageIntent) -> Unit,
    pageActions: List<CustomAccessibilityAction> = emptyList(),
    lastDesign: DesignId? = null,
) {
    val scrollState = rememberScrollState()
    val canScroll = scrollState.canScrollForward || scrollState.canScrollBackward
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = LargestWidth)
                .verticalScroll(scrollState, enabled = canScroll)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (LocalWindowInfo.current.containerDpSize.height >= LowestWindowWithSticker) {
                Sticker(StickerShape.GHOST, MaterialTheme.colorScheme.primaryContainer, Modifier.size(96.dp))
            }
            Text(
                text = stringResource(
                    if (state.isMoreOnTheWay) Res.string.feed_last_page_more else Res.string.feed_last_page_end,
                ),
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                    customActions = pageActions
                },
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
            if (state.isMoreOnTheWay) FooterLine(stringResource(Res.string.feed_last_page_more_hint))
            LastPageFooter(state, lastDesign, onIntent)
        }
    }
}

@Composable
private fun LastPageFooter(state: LastPageUiState, lastDesign: DesignId?, onIntent: (LastPageIntent) -> Unit) {
    val onQuickMix = { onIntent(LastPageIntent.QuickMix) }
    if (state.hasModel) {
        LoadMoreFooter(
            mix = state.mix,
            loadMore = state.loadMore,
            onLoadMore = { onIntent(LastPageIntent.LoadMore(lastDesign)) },
            onQuickMix = onQuickMix,
            onCancel = { onIntent(LastPageIntent.CancelLoadMore) },
        )
    } else {
        FeedFooter(state.mix, onQuickMix)
    }
}
