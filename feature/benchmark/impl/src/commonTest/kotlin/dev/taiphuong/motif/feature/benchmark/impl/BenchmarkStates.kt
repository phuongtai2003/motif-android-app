package dev.taiphuong.motif.feature.benchmark.impl

import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.model.BenchmarkRow
import dev.taiphuong.motif.domain.generation.model.summarize
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.repository.SaveResult

internal val noReadyModel = listOf(
    ModelItem(smallModel, ModelState.NotInstalled(), isPicked = false),
    ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
)

internal val oneReadyModel = listOf(
    ModelItem(smallModel, ModelState.Ready, isPicked = true),
    ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
)

internal val twoReadyModels = listOf(
    ModelItem(smallModel, ModelState.Ready, isPicked = true),
    ModelItem(largeModel, ModelState.Ready, isPicked = false),
)

internal val sampleRows: List<BenchmarkRow> = (1..10).map { number ->
    BenchmarkRow(
        number = number,
        millis = 3_000L + number * 400,
        valid = number != 4,
        usedRetry = number == 4 || number == 7,
        repairs = if (number == 2) 2 else 0,
        error = if (number == 4) "The JSON object is cut off before its closing brace." else null,
        reply = "",
        stats = null,
    )
}

internal val finishedState = BenchmarkUiState(
    models = oneReadyModel,
    phase = RunPhase.FINISHED,
    loadMillis = 8_100,
    backend = Backend.CPU,
    gpuError = "LiteRtLmJniException: OpenCL not found",
    rows = sampleRows,
    summary = summarize(sampleRows),
    save = SaveResult.Saved(
        "/storage/emulated/0/Android/data/dev.taiphuong.motif/files/benchmarks/benchmark-20261222-094107.json",
    ),
)

internal val scrollableState = finishedState.copy(multiTokenPrediction = true)
internal val pickerState = BenchmarkUiState(models = twoReadyModels)
