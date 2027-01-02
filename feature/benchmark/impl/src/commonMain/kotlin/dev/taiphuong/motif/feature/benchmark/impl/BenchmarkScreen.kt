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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.BackButton
import dev.taiphuong.motif.core.designsystem.button.ChoiceButtons
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.SoftButton
import dev.taiphuong.motif.core.designsystem.component.MotifLoadingIndicator
import dev.taiphuong.motif.core.designsystem.withDecimals
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.model.BENCHMARK_BATCH_SIZE
import dev.taiphuong.motif.domain.generation.model.BenchmarkRow
import dev.taiphuong.motif.domain.generation.model.BenchmarkSummary
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.model.ReadRequestResult
import dev.taiphuong.motif.domain.generation.model.SortingRow
import dev.taiphuong.motif.domain.generation.model.medianOf
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.model.sortingCases
import dev.taiphuong.motif.domain.generation.repository.SaveResult
import dev.taiphuong.motif.feature.benchmark.impl.component.LeaveAppEffect
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val BYTES_PER_GB = 1_000_000_000.0
private const val MILLIS_PER_SECOND = 1000.0

@Composable
internal fun BenchmarkScreen(viewModel: BenchmarkViewModel, onGoBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            BenchmarkEffect.GoBack -> onGoBack()
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(BenchmarkIntent.RefreshModels) }
    LeaveAppEffect(onLeave = { viewModel.onIntent(BenchmarkIntent.Cancel) })
    BenchmarkContent(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = if (state.isRunning) Modifier.keepScreenOn() else Modifier,
    )
}

@Composable
internal fun BenchmarkContent(
    state: BenchmarkUiState,
    onIntent: (BenchmarkIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { BenchmarkTopBar { onIntent(BenchmarkIntent.GoBack) } },
    ) { barPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = barPadding + PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.pickedModel?.let { model ->
                item {
                    PickedModelPanel(model, state.readyModels, !state.isRunning) {
                        onIntent(BenchmarkIntent.PickModel(it))
                    }
                }
            }
            if (state.isModelMissing) item { MissingModelPanel() }
            item { SettingsPanel(state, onIntent) }
            item { StatusPanel(state) }
            items(state.rows, key = { it.number }) { row -> RowPanel(row) }
            state.summary?.let { summary -> item { SummaryPanel(summary, state.rows.size, state.save) } }
            items(state.sortingRows, key = { it.number }) { row -> SortingRowPanel(row) }
            if (state.phase == RunPhase.FINISHED && state.sortingRows.isNotEmpty()) {
                item { SortingSummaryPanel(state.sortingRows) }
            }
        }
    }
}

@Composable
private fun BenchmarkTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(Res.string.benchmark_title),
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
        BodyText(
            stringResource(
                Res.string.benchmark_model_picked,
                model.name,
                (model.sizeBytes / BYTES_PER_GB).withDecimals(2),
            ),
        )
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
        BodyText(stringResource(Res.string.benchmark_model_missing))
    }
}

@Composable
private fun SettingsPanel(state: BenchmarkUiState, onIntent: (BenchmarkIntent) -> Unit) {
    Panel {
        SwitchRow(
            stringResource(Res.string.benchmark_multi_token),
            state.multiTokenPrediction,
            !state.isRunning,
        ) { on -> onIntent(BenchmarkIntent.SetMultiTokenPrediction(on)) }
        listOf(
            ReplyFormat.FULL to stringResource(Res.string.benchmark_full_reply),
            ReplyFormat.JSON_SCHEMA to stringResource(Res.string.benchmark_json_format),
            ReplyFormat.SHORT_BATCH to
                stringResource(Res.string.benchmark_batch_reply, BENCHMARK_BATCH_SIZE.withPhoneDigits()),
        ).forEach { (format, label) ->
            SwitchRow(label, state.replyFormat == format, !state.isRunning) { on ->
                onIntent(BenchmarkIntent.SetReplyFormat(if (on) format else ReplyFormat.SHORT))
            }
        }
        if (state.isRunning) {
            OutlinedButton(onClick = { onIntent(BenchmarkIntent.Cancel) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.benchmark_cancel))
            }
        } else {
            MainButton(
                onClick = { onIntent(BenchmarkIntent.Run) },
                enabled = state.canRun,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(Res.string.benchmark_run))
            }
            SoftButton(
                onClick = { onIntent(BenchmarkIntent.SortRequests) },
                enabled = state.canRun,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(Res.string.benchmark_sort, sortingCases.size.withPhoneDigits()))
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
                BodyText(stringResource(Res.string.benchmark_loading))
            }
        }
        if (state.loadMillis != null && state.backend != null) {
            LoadedText(state.loadMillis, state.backend, state.wasModelAlreadyLoaded)
        }
        state.gpuError?.let { BodyText(stringResource(Res.string.benchmark_gpu_error, it), muted = true) }
        if (state.phase == RunPhase.RUNNING) {
            val current = minOf(state.answeredCount + 1, state.requestCount)
            BodyText(
                stringResource(
                    Res.string.benchmark_progress,
                    current.withPhoneDigits(),
                    state.requestCount.withPhoneDigits(),
                ),
            )
        }
        if (state.phase == RunPhase.CANCELLED) BodyText(stringResource(Res.string.benchmark_cancelled))
        if (state.phase == RunPhase.FAILED) {
            FailureText(state.failureReason, state.failureDetail.orEmpty())
        }
    }
}

@Composable
private fun LoadedText(loadMillis: Long, backend: Backend, wasModelAlreadyLoaded: Boolean) {
    BodyText(
        if (wasModelAlreadyLoaded) {
            stringResource(Res.string.benchmark_already_loaded, backend.name)
        } else {
            stringResource(Res.string.benchmark_loaded, loadMillis.asSeconds(), backend.name)
        },
    )
}

@Composable
private fun FailureText(reason: FailureReason?, detail: String) {
    BodyText(
        if (reason == FailureReason.MODEL_MISSING) {
            stringResource(Res.string.benchmark_model_missing)
        } else {
            stringResource(Res.string.benchmark_failed, detail)
        },
    )
}

@Composable
private fun RowPanel(row: BenchmarkRow) {
    val parts = buildList {
        add(stringResource(if (row.valid) Res.string.benchmark_valid else Res.string.benchmark_invalid))
        if (row.usedRetry) add(stringResource(Res.string.benchmark_retry))
        add(pluralStringResource(Res.plurals.benchmark_repairs, row.repairs, row.repairs.withPhoneDigits()))
    }
    Panel {
        BodyText(
            stringResource(
                Res.string.benchmark_row,
                row.number.withPhoneDigits(),
                row.millis.asSeconds(),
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
            text = stringResource(if (summary.passed) Res.string.benchmark_pass else Res.string.benchmark_fail),
            style = MaterialTheme.typography.headlineSmall,
            color = if (summary.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
        BodyText(
            stringResource(
                Res.string.benchmark_summary_valid,
                summary.validCount.withPhoneDigits(),
                rowCount.withPhoneDigits(),
                summary.retryCount.withPhoneDigits(),
            ),
        )
        TimesText(summary.slowestMillis, summary.medianMillis)
        when (save) {
            is SaveResult.Saved -> BodyText(stringResource(Res.string.benchmark_saved, save.path), muted = true)

            is SaveResult.Failed -> BodyText(
                stringResource(Res.string.benchmark_save_failed, save.detail),
                muted = true,
            )

            null -> Unit
        }
    }
}

@Composable
private fun TimesText(slowestMillis: Long, medianMillis: Long) {
    BodyText(
        stringResource(Res.string.benchmark_summary_times, slowestMillis.asSeconds(), medianMillis.asSeconds()),
    )
}

@Composable
private fun SortingRowPanel(row: SortingRow) {
    val verdict = if (row.isRight) {
        stringResource(Res.string.benchmark_right)
    } else {
        stringResource(Res.string.benchmark_wrong, row.case.component.requestName)
    }
    val found = when (val result = row.result) {
        is ReadRequestResult.Read -> result.wishes.names().ifEmpty {
            listOf(stringResource(Res.string.benchmark_nothing_found))
        }.joinToString()

        is ReadRequestResult.Failed -> result.reason.name
    }
    Panel {
        BodyText(
            stringResource(Res.string.benchmark_row, row.number.withPhoneDigits(), row.millis.asSeconds(), verdict),
        )
        BodyText(row.case.text)
        BodyText(found, muted = true)
    }
}

@Composable
private fun SortingSummaryPanel(rows: List<SortingRow>) {
    Panel {
        Text(
            text = stringResource(
                Res.string.benchmark_right_types,
                rows.count { it.isRight }.withPhoneDigits(),
                rows.size.withPhoneDigits(),
            ),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        TimesText(rows.maxOf { it.millis }, medianOf(rows.map { it.millis }))
    }
}

private fun DesignWishes.names(): List<String> =
    listOfNotNull(component?.requestName, theme) + styles + listOfNotNull(tone)

private fun Long.asSeconds(): String = (this / MILLIS_PER_SECOND).withDecimals(1)
