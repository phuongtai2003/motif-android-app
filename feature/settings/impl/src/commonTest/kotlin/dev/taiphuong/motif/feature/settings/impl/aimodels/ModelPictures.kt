package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.compactModel
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.miniModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.tinyModel
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.ModelCard

internal const val MILLIS_UNTIL_BAR_MOVED = 1_000L

private const val SAVED_BYTES = 1_900_000_000L

internal val oneInUseAndOneDownloading = AiModelsUiState(
    isLoading = false,
    models = listOf(
        ModelItem(smallModel, ModelState.Ready, isPicked = true, isRecommended = true),
        ModelItem(largeModel, ModelState.Downloading(SAVED_BYTES), isPicked = false),
    ),
)

internal val fiveModels = AiModelsUiState(
    isLoading = false,
    models = listOf(
        card(ModelState.NotInstalled(), model = compactModel).copy(isRecommended = true),
        card(ModelState.NotInstalled(), model = smallModel),
        card(ModelState.NotInstalled(), model = largeModel),
        card(ModelState.NotInstalled(), model = miniModel),
        card(ModelState.NotInstalled(), model = tinyModel),
    ),
)

internal val downloadCards = listOf(
    card(ModelState.NotInstalled()),
    card(ModelState.NotInstalled(SAVED_BYTES)),
    card(ModelState.WaitingForWifi(SAVED_BYTES)),
    card(ModelState.Downloading(SAVED_BYTES)),
)

internal val fileCards = listOf(
    card(ModelState.Checking),
    card(ModelState.Ready),
    ModelItem(smallModel, ModelState.Ready, isPicked = true, isRecommended = true),
    card(ModelState.NotInstalled(), model = largeModel.copy(isSlow = true)),
)

internal val errorCards = listOf(
    card(ModelState.Failed(DownloadFailure.NoSpace(missingBytes = 1_300_000_000), SAVED_BYTES)),
    card(ModelState.Failed(DownloadFailure.NoAccess, SAVED_BYTES)),
    card(ModelState.Failed(DownloadFailure.CheckFailed, savedBytes = 0)),
    card(ModelState.Failed(DownloadFailure.ServerError, savedBytes = 0)),
)

@Composable
internal fun AiModelsPicture(
    state: AiModelsUiState,
    darkTheme: Boolean,
    onIntent: (AiModelsIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        AiModelsContent(state = state, snackbarHostState = remember { SnackbarHostState() }, onIntent = onIntent)
    }
}

@Composable
internal fun ModelCardsPicture(items: List<ModelItem>, darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { ModelCard(item = it, canStartDownload = true, onIntent = {}) }
            }
        }
    }
}

private fun card(state: ModelState, model: ModelInfo = largeModel) =
    ModelItem(model, state, isPicked = false)
