package dev.taiphuong.motif.feature.benchmark.impl

import dev.taiphuong.motif.core.testing.FOUND_MODEL_FILE
import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.BenchmarkRow
import dev.taiphuong.motif.domain.generation.SaveResult
import dev.taiphuong.motif.domain.generation.summarize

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
    modelFile = FOUND_MODEL_FILE,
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
