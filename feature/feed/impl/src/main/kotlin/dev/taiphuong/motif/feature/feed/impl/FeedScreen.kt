package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.GlassSurface
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design

@Composable
internal fun FeedScreen(
    state: FeedUiState,
    onDesignClick: (DesignId) -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        Text(
            text = stringResource(R.string.feed_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        if (onModelBenchmarkClick != null) {
            TextButton(onClick = onModelBenchmarkClick, modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(text = stringResource(R.string.feed_model_benchmark))
            }
        }
        if (!state.isLoading && state.designs.isEmpty()) {
            Text(
                text = stringResource(R.string.feed_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.designs, key = { it.id.value }) { design ->
                DesignCell(design = design, onClick = { onDesignClick(design.id) })
            }
        }
    }
}

@Composable
private fun DesignCell(design: Design, onClick: () -> Unit) {
    GlassSurface(modifier = Modifier.aspectRatio(1f), onClick = onClick) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomStart) {
            Text(
                text = design.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
