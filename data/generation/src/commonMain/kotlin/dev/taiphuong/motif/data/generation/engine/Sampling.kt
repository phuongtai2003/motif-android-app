package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.domain.generation.engine.EngineSettings

private const val ONLY_THE_MOST_LIKELY_WORD = 1

internal fun topKFor(seed: Int?, settings: EngineSettings): Int =
    if (seed == null) ONLY_THE_MOST_LIKELY_WORD else settings.topK
