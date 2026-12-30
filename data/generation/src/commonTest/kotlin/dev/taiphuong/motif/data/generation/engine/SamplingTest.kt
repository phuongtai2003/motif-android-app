package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import kotlin.test.Test
import kotlin.test.assertEquals

class SamplingTest {
    @Test
    fun `with a seed the settings choose the top K`() {
        assertEquals(40, topKFor(seed = 7, EngineSettings(topK = 40)))
    }

    @Test
    fun `without a seed only the most likely word is left`() {
        assertEquals(1, topKFor(seed = null, EngineSettings(topK = 40)))
    }
}
