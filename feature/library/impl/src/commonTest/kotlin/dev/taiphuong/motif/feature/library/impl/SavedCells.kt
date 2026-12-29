package dev.taiphuong.motif.feature.library.impl

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.toCells

internal fun savedCells(vararg titles: String): List<DesignCell> =
    titles.mapIndexed { index, title -> sampleDesign(index + 1L, title).copy(isSaved = true) }
        .toCells(mapOf(musicCard03.id to musicCard03))
