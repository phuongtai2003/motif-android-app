package dev.taiphuong.motif.data.generation.download

import kotlin.time.Duration
import kotlin.time.TimeSource

internal actual fun modelTransfer(baseAddress: String, readTimeout: Duration, timeSource: TimeSource): ModelTransfer =
    UrlSessionModelTransfer(baseAddress, readTimeout = readTimeout, timeSource = timeSource)
