package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState

internal val noModelInstalled = AiModelsUiState(
    isLoading = false,
    models = listOf(
        ModelItem(smallModel, ModelState.NotInstalled(), isPicked = false, isRecommended = true),
        ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
    ),
)

internal val smallModelDownloading = noModelInstalled.copy(
    models = listOf(
        ModelItem(smallModel, ModelState.Downloading(300_000_000), isPicked = false, isRecommended = true),
        ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
    ),
)

@Composable
internal fun ChooseModelPicture(
    models: AiModelsUiState,
    isAnswered: Boolean,
    darkTheme: Boolean,
    onLeave: () -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        ChooseModelContent(
            models = models,
            state = ChooseModelUiState(isAnswered),
            snackbarHostState = remember { SnackbarHostState() },
            onModelsIntent = {},
            onIntent = { onLeave() },
        )
    }
}
