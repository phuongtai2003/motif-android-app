package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.MotifLoadingIndicator
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsAction
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.component.ContentMaxWidth

@Composable
internal fun ModelList(
    state: AiModelsUiState,
    onAction: (AiModelsAction) -> Unit,
    contentPadding: PaddingValues,
    header: @Composable () -> Unit = {},
    footer: @Composable () -> Unit = {},
) {
    ModelQuestions(state, onAction)
    if (state.isLoading) {
        CenteredLoadingIndicator(Modifier.padding(contentPadding))
    } else {
        ScrollingColumn(contentPadding) {
            header()
            ModelCards(state, onAction)
            footer()
        }
    }
}

@Composable
private fun CenteredLoadingIndicator(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) { MotifLoadingIndicator() }
}

@Composable
private fun ScrollingColumn(contentPadding: PaddingValues, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(16.dp)
            .fillMaxWidth()
            .wrapContentWidth()
            .widthIn(max = ContentMaxWidth),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        content()
    }
}

@Composable
private fun ModelCards(state: AiModelsUiState, onAction: (AiModelsAction) -> Unit) {
    state.models.forEach { item ->
        ModelCard(item = item, canStartDownload = state.canStartDownload(item.info.id), onAction = onAction)
    }
}
