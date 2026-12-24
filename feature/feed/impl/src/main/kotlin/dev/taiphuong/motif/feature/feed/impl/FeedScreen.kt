package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.ColorClouds
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.Sticker
import dev.taiphuong.motif.core.designsystem.StickerShape
import dev.taiphuong.motif.core.designsystem.stickerShape
import dev.taiphuong.motif.core.model.DesignId

private const val TITLE_TILT_DEGREES = -3f
private val TitleTiltRoom = 4.dp

@Composable
internal fun FeedScreen(
    state: FeedUiState,
    onDesignClick: (DesignId) -> Unit,
    onAppearanceClick: () -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Box(modifier) {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = { FeedTopBar(scrollBehavior, onAppearanceClick, onModelBenchmarkClick) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) { barPadding ->
            FeedContent(state = state, onDesignClick = onDesignClick, barPadding = barPadding)
        }
    }
}

@Composable
private fun FeedContent(state: FeedUiState, onDesignClick: (DesignId) -> Unit, barPadding: PaddingValues) {
    if (state.cards.isEmpty() && !state.isLoading) {
        EmptyFeed(modifier = Modifier.padding(barPadding))
    } else {
        FeedGrid(cards = state.cards, onDesignClick = onDesignClick, barPadding = barPadding)
    }
}

@Composable
private fun FeedTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    onAppearanceClick: () -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
) {
    LargeFlexibleTopAppBar(
        title = { TitleBadge() },
        actions = {
            if (onModelBenchmarkClick != null) {
                IconButton(onClick = onModelBenchmarkClick) {
                    Icon(
                        painter = painterResource(MotifIcons.Flask),
                        contentDescription = stringResource(R.string.feed_model_benchmark),
                    )
                }
            }
            AppearanceButton(onAppearanceClick)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun AppearanceButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = stickerShape(StickerShape.COOKIE),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Icon(
            painter = painterResource(MotifIcons.Palette),
            contentDescription = stringResource(R.string.feed_appearance),
        )
    }
}

@Composable
private fun TitleBadge() {
    Text(
        text = stringResource(R.string.feed_title),
        style = MaterialTheme.typography.headlineMediumEmphasized,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .padding(vertical = TitleTiltRoom)
            .rotate(TITLE_TILT_DEGREES)
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.large)
            .padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

@Composable
private fun FeedGrid(cards: List<FeedCard>, onDesignClick: (DesignId) -> Unit, barPadding: PaddingValues) {
    BoxWithConstraints {
        LazyVerticalGrid(
            columns = GridCells.Fixed(feedColumns(maxWidth)),
            modifier = Modifier.fillMaxSize().endBelow(barPadding),
            contentPadding = barPadding + PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(cards, key = { it.id.value }) { card ->
                FeedDesignCard(card = card, onClick = { onDesignClick(card.id) })
            }
        }
    }
}

private fun Modifier.endBelow(barPadding: PaddingValues): Modifier = drawWithContent {
    clipRect(top = barPadding.calculateTopPadding().toPx()) {
        this@drawWithContent.drawContent()
    }
}

@Composable
private fun EmptyFeed(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Sticker(StickerShape.GHOST, MaterialTheme.colorScheme.primaryContainer, Modifier.size(96.dp))
        Text(
            text = stringResource(R.string.feed_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal fun feedColumns(width: Dp): Int = when {
    width < 600.dp -> 2
    width < 840.dp -> 3
    else -> 4
}
