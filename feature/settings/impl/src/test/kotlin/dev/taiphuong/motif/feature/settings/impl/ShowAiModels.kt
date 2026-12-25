package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.junit4.ComposeContentTestRule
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
