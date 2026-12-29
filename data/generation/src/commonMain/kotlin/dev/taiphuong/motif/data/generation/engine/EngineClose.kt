package dev.taiphuong.motif.data.generation.engine

import kotlin.coroutines.cancellation.CancellationException

internal fun closeAndCatch(close: () -> Unit): RuntimeException? = try {
    close()
    null
} catch (e: CancellationException) {
    throw e
} catch (e: RuntimeException) {
    e
}
