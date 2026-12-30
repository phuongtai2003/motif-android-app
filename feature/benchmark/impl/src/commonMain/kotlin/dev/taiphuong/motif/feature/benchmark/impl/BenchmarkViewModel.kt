package dev.taiphuong.motif.feature.benchmark.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.model.BENCHMARK_CASE_COUNT
import dev.taiphuong.motif.domain.generation.model.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.sortingCases
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import dev.taiphuong.motif.domain.generation.usecase.RunModelBenchmark
import dev.taiphuong.motif.domain.generation.usecase.RunSortingBenchmark
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class BenchmarkViewModel(
    private val modelRepository: ModelRepository,
    private val pickModel: PickModel,
    private val runModelBenchmark: RunModelBenchmark,
    private val runSortingBenchmark: RunSortingBenchmark,
) : ViewModel() {
    private val _state = MutableStateFlow(BenchmarkUiState())
    val state: StateFlow<BenchmarkUiState> = _state.asStateFlow()
    private val _effects = Channel<BenchmarkEffect>(Channel.BUFFERED)
    val effects: Flow<BenchmarkEffect> = _effects.receiveAsFlow()

    private var runJob: Job? = null
    private var pickJob: Job? = null

    init {
        refreshModels()
    }

    fun onIntent(intent: BenchmarkIntent) {
        when (intent) {
            BenchmarkIntent.RefreshModels -> refreshModels()
            is BenchmarkIntent.PickModel -> pick(intent.id)
            is BenchmarkIntent.SetMultiTokenPrediction -> setMultiTokenPrediction(intent.on)
            is BenchmarkIntent.SetReplyFormat -> setReplyFormat(intent.format)
            BenchmarkIntent.Run -> run()
            BenchmarkIntent.SortRequests -> startRun(sortingCases.size, runSortingBenchmark())
            BenchmarkIntent.Cancel -> cancel()
            BenchmarkIntent.GoBack -> goBack()
        }
    }

    private fun refreshModels() {
        viewModelScope.launch { readModels() }
    }

    private fun pick(id: ModelId) {
        val current = _state.value
        if (current.isRunning || current.pickedModel?.id == id || pickJob?.isActive == true) return
        pickJob = viewModelScope.launch {
            pickModel(id)
            readModels()
        }
    }

    private fun setMultiTokenPrediction(on: Boolean) {
        _state.update { if (it.isRunning) it else it.copy(multiTokenPrediction = on) }
    }

    private fun setReplyFormat(format: ReplyFormat) {
        _state.update { if (it.isRunning) it else it.copy(replyFormat = format) }
    }

    private fun run() {
        val current = _state.value
        val settings =
            EngineSettings(multiTokenPrediction = current.multiTokenPrediction, replyFormat = current.replyFormat)
        startRun(BENCHMARK_CASE_COUNT, runModelBenchmark(settings))
    }

    private fun startRun(requestCount: Int, progress: Flow<BenchmarkProgress>) {
        if (!_state.value.canRun || runJob?.isActive == true) return
        _state.update {
            BenchmarkUiState(
                models = it.models,
                multiTokenPrediction = it.multiTokenPrediction,
                replyFormat = it.replyFormat,
                phase = RunPhase.LOADING_MODEL,
                requestCount = requestCount,
            )
        }
        val previousRun = runJob
        runJob = viewModelScope.launch {
            previousRun?.join()
            pickJob?.join()
            progress.collect(::onProgress)
        }
    }

    private fun cancel() {
        runJob?.cancel()
        _state.update { if (it.isRunning) it.copy(phase = RunPhase.CANCELLED) else it }
    }

    private fun goBack() {
        cancel()
        _effects.trySend(BenchmarkEffect.GoBack)
    }

    private suspend fun readModels() {
        val models = modelRepository.models.first()
        _state.update { it.copy(models = models) }
    }

    private fun onProgress(progress: BenchmarkProgress) {
        _state.update { state ->
            when (progress) {
                BenchmarkProgress.LoadingModel -> state.copy(phase = RunPhase.LOADING_MODEL)

                is BenchmarkProgress.ModelLoaded -> state.copy(
                    phase = RunPhase.RUNNING,
                    loadMillis = progress.loadMillis,
                    wasModelAlreadyLoaded = progress.wasAlreadyLoaded,
                    backend = progress.backend,
                    gpuError = progress.gpuError,
                )

                is BenchmarkProgress.RowFinished -> state.copy(rows = state.rows + progress.row)

                is BenchmarkProgress.Finished -> state.copy(
                    phase = RunPhase.FINISHED,
                    summary = progress.report.summary,
                    save = progress.save,
                )

                is BenchmarkProgress.RequestSorted -> state.copy(sortingRows = state.sortingRows + progress.row)

                BenchmarkProgress.SortingFinished -> state.copy(phase = RunPhase.FINISHED)

                is BenchmarkProgress.Failed -> state.copy(
                    phase = RunPhase.FAILED,
                    failureReason = progress.reason,
                    failureDetail = progress.detail,
                )
            }
        }
    }
}
