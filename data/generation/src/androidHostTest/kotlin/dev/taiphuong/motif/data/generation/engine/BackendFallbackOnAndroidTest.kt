package dev.taiphuong.motif.data.generation.engine

import com.google.ai.edge.litertlm.LiteRtLmJniException
import dev.taiphuong.motif.domain.generation.engine.Backend
import kotlin.test.assertEquals
import org.junit.Test

class BackendFallbackOnAndroidTest {
    @Test
    fun `an exception of the engine library on the GPU starts the CPU`() {
        val result = startWithFallback(
            startGpu = { throw LiteRtLmJniException("OpenCL not found") },
            startCpu = { "cpu engine" },
        )

        assertEquals(
            FallbackResult.Started("cpu engine", Backend.CPU, gpuError = "LiteRtLmJniException: OpenCL not found"),
            result,
        )
    }
}
