package dev.taiphuong.motif.feature.benchmark.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.BackButton
import dev.taiphuong.motif.core.designsystem.ChoiceButtons
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.MotifLoadingIndicator
import dev.taiphuong.motif.domain.generation.BENCHMARK_BATCH_SIZE
import dev.taiphuong.motif.domain.generation.BENCHMARK_CASE_COUNT
import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.BenchmarkRow
import dev.taiphuong.motif.domain.generation.BenchmarkSummary
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.SaveResult
import org.jetbrains.compose.resources.painterResource

private const val BYTES_PER_GB = 1_000_000_000.0
private const val MILLIS_PER_SECOND = 1000.0

@Composable
internal fun BenchmarkScreen(
    state: BenchmarkUiState,
    onBack: () -> Unit,
    onModelPick: (ModelId) -> Unit,
    onMultiTokenPredictionChange: (Boolean) -> Unit,
    onReplyFormatChange: (ReplyFormat) -> Unit,
    onRun: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier, topBar = { BenchmarkTopBar(onBack) }) { barPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = barPadding + PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.pickedModel?.let { model ->
                item { PickedModelPanel(model, state.readyModels, !state.isRunning, onModelPick) }
            }
            if (state.isModelMissing) item { MissingModelPanel() }
            item {
                SettingsPanel(
                    state = state,
                    onMultiTokenPredictionChange = onMultiTokenPredictionChange,
                    onReplyFormatChange = onReplyFormatChange,
                    onRun = onRun,
                    onCancel = onCancel,
                )
            }
            item { StatusPanel(state) }
            items(state.rows, key = { it.number }) { row -> RowPanel(row) }
            state.summary?.let { summary -> item { SummaryPanel(summary, state.rows.size, state.save) } }
        }
    }
}

@Composable
private fun BenchmarkTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.benchmark_title),
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
        },
        navigationIcon = { BackButton(onClick = onBack) },
    )
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
    }
}

@Composable
private fun BodyText(text: String, muted: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun PickedModelPanel(
    model: ModelInfo,
    readyModels: List<ModelInfo>,
    enabled: Boolean,
    onModelPick: (ModelId) -> Unit,
) {
    Panel {
        BodyText(stringResource(R.string.benchmark_model_picked, model.name, model.sizeBytes / BYTES_PER_GB))
        if (readyModels.size > 1) {
            ChoiceButtons(
                labels = readyModels.map { it.name },
                selectedIndex = readyModels.indexOf(model),
                onSelect = { onModelPick(readyModels[it].id) },
                enabled = enabled,
            )
        }
    }
}

@Composable
private fun MissingModelPanel() {
    Panel {
        BodyText(stringResource(R.string.benchmark_model_missing))
    }
}

@Composable
private fun SettingsPanel(
    state: BenchmarkUiState,
    onMultiTokenPredictionChange: (Boolean) -> Unit,
    onReplyFormatChange: (ReplyFormat) -> Unit,
    onRun: () -> Unit,
    onCancel: () -> Unit,
) {
    Panel {
        SwitchRow(
            stringResource(R.string.benchmark_multi_token),
            state.multiTokenPrediction,
            !state.isRunning,
            onMultiTokenPredictionChange,
        )
        listOf(
            ReplyFormat.FULL to stringResource(R.string.benchmark_full_reply),
            ReplyFormat.JSON_SCHEMA to stringResource(R.string.benchmark_json_format),
            ReplyFormat.SHORT_BATCH to stringResource(R.string.benchmark_batch_reply, BENCHMARK_BATCH_SIZE),
        ).forEach { (format, label) ->
            SwitchRow(label, state.replyFormat == format, !state.isRunning) { on ->
                onReplyFormatChange(if (on) format else ReplyFormat.SHORT)
            }
        }
        if (state.isRunning) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.benchmark_cancel))
            }
        } else {
            Button(onClick = onRun, enabled = state.canRun, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.benchmark_run))
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            thumbContent = if (checked) {
                { CheckIcon() }
            } else {
                null
            },
            enabled = enabled,
        )
    }
}

@Composable
private fun CheckIcon() {
    Icon(
        painter = painterResource(MotifIcons.Check),
        contentDescription = null,
        modifier = Modifier.size(SwitchDefaults.IconSize),
    )
}

@Composable
private fun StatusPanel(state: BenchmarkUiState) {
    if (state.phase == RunPhase.IDLE) return
    Panel {
        if (state.phase == RunPhase.LOADING_MODEL) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MotifLoadingIndicator()
                BodyText(stringResource(R.string.benchmark_loading))
            }
        }
        if (state.loadMillis != null && state.backend != null) {
            LoadedText(state.loadMillis, state.backend, state.wasModelAlreadyLoaded)
        }
        state.gpuError?.let { BodyText(stringResource(R.string.benchmark_gpu_error, it), muted = true) }
        if (state.phase == RunPhase.RUNNING) {
            val current = minOf(state.rows.size + 1, BENCHMARK_CASE_COUNT)
            BodyText(stringResource(R.string.benchmark_progress, current, BENCHMARK_CASE_COUNT))
        }
        if (state.phase == RunPhase.CANCELLED) BodyText(stringResource(R.string.benchmark_cancelled))
        if (state.phase == RunPhase.FAILED) {
            FailureText(state.failureReason, state.failureDetail.orEmpty())
        }
    }
}

@Composable
private fun LoadedText(loadMillis: Long, backend: Backend, wasModelAlreadyLoaded: Boolean) {
    BodyText(
        if (wasModelAlreadyLoaded) {
            stringResource(R.string.benchmark_already_loaded, backend.name)
        } else {
            stringResource(R.string.benchmark_loaded, loadMillis / MILLIS_PER_SECOND, backend.name)
        },
    )
}

@Composable
private fun FailureText(reason: FailureReason?, detail: String) {
    BodyText(
        if (reason == FailureReason.MODEL_MISSING) {
            stringResource(R.string.benchmark_model_missing)
        } else {
            stringResource(R.string.benchmark_failed, detail)
        },
    )
}

@Composable
private fun RowPanel(row: BenchmarkRow) {
    val parts = buildList {
        add(stringResource(if (row.valid) R.string.benchmark_valid else R.string.benchmark_invalid))
        if (row.usedRetry) add(stringResource(R.string.benchmark_retry))
        add(pluralStringResource(R.plurals.benchmark_repairs, row.repairs, row.repairs))
    }
    Panel {
        BodyText(
            stringResource(
                R.string.benchmark_row,
                row.number,
                row.millis / MILLIS_PER_SECOND,
                parts.joinToString(" · "),
            ),
        )
        row.error?.let { BodyText(it, muted = true) }
    }
}

@Composable
private fun SummaryPanel(summary: BenchmarkSummary, rowCount: Int, save: SaveResult?) {
    Panel {
        Text(
            text = stringResource(if (summary.passed) R.string.benchmark_pass else R.string.benchmark_fail),
            style = MaterialTheme.typography.headlineSmall,
            color = if (summary.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
        BodyText(stringResource(R.string.benchmark_summary_valid, summary.validCount, rowCount, summary.retryCount))
        BodyText(
            stringResource(
                R.string.benchmark_summary_times,
                summary.slowestMillis / MILLIS_PER_SECOND,
                summary.medianMillis / MILLIS_PER_SECOND,
            ),
        )
        when (save) {
            is SaveResult.Saved -> BodyText(stringResource(R.string.benchmark_saved, save.path), muted = true)
            is SaveResult.Failed -> BodyText(stringResource(R.string.benchmark_save_failed, save.detail), muted = true)
            null -> Unit
        }
    }
}
