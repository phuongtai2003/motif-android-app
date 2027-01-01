package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.feature.detail.impl.component.NotFound
import dev.taiphuong.motif.feature.detail.impl.component.prompt.PromptPanel

@Composable
internal fun PromptScreen(viewModel: PromptViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PromptContent(state, onIntent = viewModel::onIntent)
}

@Composable
internal fun PromptContent(state: PromptUiState, onIntent: (PromptIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        when {
            state.isLoading -> Unit

            state.prompt == null || state.recipe == null -> NotFound()

            else -> PromptPanel(
                prompt = state.prompt,
                recipe = state.recipe,
                vague = state.vague,
                otherDesigns = state.otherDesigns,
                view = state.view,
                highlightedToken = null,
                includeScreenSizes = state.includeScreenSizes,
                onPhraseClick = null,
                onIncludeScreenSizesChange = { onIntent(PromptIntent.SetIncludeScreenSizes(it)) },
                onViewChange = { onIntent(PromptIntent.SelectView(it)) },
            )
        }
    }
}
