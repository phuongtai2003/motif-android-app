package dev.taiphuong.motif.feature.settings.impl.aimodels

import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState

private val previewModel = ModelInfo(
    name = "Preview model",
    description = "Writes designs on the phone.",
    repository = "motif/preview",
    revision = "0".repeat(40),
    fileName = "preview.model",
    sizeBytes = 2_500_000_000,
    sha256 = "0".repeat(64),
    memoryGb = 8,
)

internal val previewModels = AiModelsUiState(
    isLoading = false,
    models = listOf(
        ModelItem(previewModel, ModelState.Ready, isPicked = true, isRecommended = true),
        ModelItem(
            previewModel.copy(name = "Larger preview model", fileName = "larger.model", sizeBytes = 3_500_000_000),
            ModelState.NotInstalled(),
            isPicked = false,
        ),
    ),
)
