package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import kotlin.coroutines.cancellation.CancellationException

internal sealed interface FallbackResult<out T> {
    data class Started<T>(val value: T, val backend: Backend, val gpuError: String?) : FallbackResult<T>

    data class Failed(val reason: FailureReason, val detail: String) : FallbackResult<Nothing>
}

internal fun <T> startWithFallback(startGpu: () -> T, startCpu: () -> T): FallbackResult<T> {
    val gpuError = when (val gpu = tryStart(startGpu)) {
        is StartAttempt.Started -> return FallbackResult.Started(gpu.value, Backend.GPU, gpuError = null)
        is StartAttempt.Failed -> gpu.error
    }
    return when (val cpu = tryStart(startCpu)) {
        is StartAttempt.Started -> FallbackResult.Started(cpu.value, Backend.CPU, gpuError.describe())

        is StartAttempt.Failed -> FallbackResult.Failed(
            reason = cpu.error.toFailureReason(),
            detail = "GPU: ${gpuError.describe()}. CPU: ${cpu.error.describe()}",
        )
    }
}

internal fun Throwable.toFailureReason(): FailureReason = when (this) {
    is OutOfMemoryError -> FailureReason.OUT_OF_MEMORY
    is NoRoomForCache -> FailureReason.NO_SPACE
    else -> FailureReason.UNKNOWN
}

internal fun Throwable.describe(): String = "${this::class.simpleName}: ${message ?: "no message"}"

private sealed interface StartAttempt<out T> {
    data class Started<T>(val value: T) : StartAttempt<T>

    data class Failed(val error: Throwable) : StartAttempt<Nothing>
}

private fun <T> tryStart(start: () -> T): StartAttempt<T> = try {
    StartAttempt.Started(start())
} catch (e: CancellationException) {
    throw e
} catch (e: RuntimeException) {
    StartAttempt.Failed(e)
} catch (e: OutOfMemoryError) {
    StartAttempt.Failed(e)
}
