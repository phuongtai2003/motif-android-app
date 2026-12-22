package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.GlassSurface
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.domain.design.Recipe

@Composable
internal fun DetailScreen(
    state: DetailUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TopRow(title = state.design?.title.orEmpty(), onBack = onBack)
        when {
            state.isLoading -> Unit
            state.recipe == null -> NotFound()
            else -> Stage(recipe = state.recipe, modifier = Modifier.fillMaxWidth().weight(1f))
        }
    }
}

@Composable
private fun TopRow(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) {
            Text(text = stringResource(R.string.detail_back))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 8.dp).weight(1f),
        )
    }
}

@Composable
private fun Stage(recipe: Recipe, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    DesignView(
        recipe = recipe,
        highlightedToken = null,
        modifier = modifier
            .clip(shape)
            .border(Dp.Hairline, MaterialTheme.colorScheme.outline, shape),
    )
}

@Composable
private fun NotFound() {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.detail_not_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(24.dp),
        )
    }
}
