package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import kotlin.coroutines.cancellation.CancellationException

internal sealed interface FallbackResult<out T> {
    data class Started<T>(val value: T, val backend: Backend, val gpuError: String?) : FallbackResult<T>

    data class Failed(val reason: FailureReason, val detail: String) : FallbackResult<Nothing>
}

internal fun <T> startWithFallback(
    startGpu: () -> T,
    startCpu: () -> T,
    first: Backend = Backend.GPU,
): FallbackResult<T> {
    val order = if (first == Backend.GPU) listOf(Backend.GPU, Backend.CPU) else listOf(Backend.CPU, Backend.GPU)
    val errors = mutableMapOf<Backend, Throwable>()
    order.forEach { backend ->
        when (val attempt = tryStart(if (backend == Backend.GPU) startGpu else startCpu)) {
            is StartAttempt.Started ->
                return FallbackResult.Started(attempt.value, backend, errors[Backend.GPU]?.describe())

            is StartAttempt.Failed -> errors[backend] = attempt.error
        }
    }
    val gpuError = errors.getValue(Backend.GPU)
    val cpuError = errors.getValue(Backend.CPU)
    return FallbackResult.Failed(
        reason = cpuError.toFailureReason(),
        detail = "GPU: ${gpuError.describe()}. CPU: ${cpuError.describe()}",
    )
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
