package dev.taiphuong.motif.feature.benchmark.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.generation.engine.Backend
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

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun BenchmarkPreview() {
    MotifTheme(darkTheme = false) {
        BenchmarkContent(
            state = BenchmarkUiState(
                models = listOf(ModelItem(previewModel, ModelState.Ready, isPicked = true)),
                phase = RunPhase.RUNNING,
                loadMillis = 8_100,
                backend = Backend.CPU,
            ),
            onIntent = {},
        )
    }
}
