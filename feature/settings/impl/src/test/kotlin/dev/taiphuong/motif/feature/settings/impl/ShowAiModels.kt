package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState

internal val oneInUseAndOneDownloading = AiModelsUiState(
    isLoading = false,
    models = listOf(
        ModelItem(smallModel, ModelState.Ready, isPicked = true),
        ModelItem(largeModel, ModelState.Downloading(savedBytes = 1_900_000_000), isPicked = false),
    ),
)

internal fun ComposeContentTestRule.showAiModels(
    state: AiModelsUiState,
    darkTheme: Boolean = false,
    onAction: (AiModelsAction) -> Unit = {},
    onBack: () -> Unit = {},
) = setContent {
    MotifTheme(darkTheme = darkTheme) {
        AiModelsScreen(state = state, onAction = onAction, onBack = onBack)
    }
}

internal fun ComposeContentTestRule.showModelCards(items: List<ModelItem>, darkTheme: Boolean) = setContent {
    MotifTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { ModelCard(item = it, canStartDownload = true, onAction = {}) }
            }
        }
    }
}
