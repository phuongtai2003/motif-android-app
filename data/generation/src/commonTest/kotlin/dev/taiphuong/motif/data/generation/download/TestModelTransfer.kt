package dev.taiphuong.motif.data.generation.download

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

internal expect fun modelTransfer(
    baseAddress: String,
    readTimeout: Duration = READ_TIMEOUT,
    timeSource: TimeSource = TimeSource.Monotonic,
): ModelTransfer

internal val clockWithASecondBetweenBlocks = object : TimeSource {
    override fun markNow() = TimeSource.Monotonic.markNow() - 1.seconds
}
