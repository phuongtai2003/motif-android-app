package dev.taiphuong.motif.feature.benchmark.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.generation.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import dev.taiphuong.motif.domain.generation.usecase.RunModelBenchmark
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class BenchmarkViewModel @Inject constructor(
    private val modelRepository: ModelRepository,
    private val pickModel: PickModel,
    private val runModelBenchmark: RunModelBenchmark,
) : ViewModel() {
    private val _state = MutableStateFlow(BenchmarkUiState())
    val state: StateFlow<BenchmarkUiState> = _state.asStateFlow()

    private var runJob: Job? = null
    private var pickJob: Job? = null

    init {
        refreshModels()
    }

    fun refreshModels() {
        viewModelScope.launch { readModels() }
    }

    fun pick(id: ModelId) {
        val current = _state.value
        if (current.isRunning || current.pickedModel?.id == id || pickJob?.isActive == true) return
        pickJob = viewModelScope.launch {
            pickModel(id)
            readModels()
        }
    }

    fun setMultiTokenPrediction(on: Boolean) {
        _state.update { if (it.isRunning) it else it.copy(multiTokenPrediction = on) }
    }

    fun setReplyFormat(format: ReplyFormat) {
        _state.update { if (it.isRunning) it else it.copy(replyFormat = format) }
    }

    fun run() {
        val current = _state.value
        if (!current.canRun || runJob?.isActive == true) return
        val settings =
            EngineSettings(multiTokenPrediction = current.multiTokenPrediction, replyFormat = current.replyFormat)
        _state.update {
            BenchmarkUiState(
                models = it.models,
                multiTokenPrediction = it.multiTokenPrediction,
                replyFormat = it.replyFormat,
                phase = RunPhase.LOADING_MODEL,
            )
        }
        val previousRun = runJob
        runJob = viewModelScope.launch {
            previousRun?.join()
            pickJob?.join()
            runModelBenchmark(settings).collect(::onProgress)
        }
    }

    fun cancel() {
        runJob?.cancel()
        _state.update { if (it.isRunning) it.copy(phase = RunPhase.CANCELLED) else it }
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

                is BenchmarkProgress.Failed -> state.copy(
                    phase = RunPhase.FAILED,
                    failureReason = progress.reason,
                    failureDetail = progress.detail,
                )
            }
        }
    }
}
