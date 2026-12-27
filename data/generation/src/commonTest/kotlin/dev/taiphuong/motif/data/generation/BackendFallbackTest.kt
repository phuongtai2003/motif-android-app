package dev.taiphuong.motif.data.generation

import com.google.ai.edge.litertlm.LiteRtLmJniException
import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.FailureReason
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.Test

class BackendFallbackTest {
    @Test
    fun `the GPU is used when it starts, and the CPU is not tried`() {
        var cpuTried = false

        val result = startWithFallback(startGpu = { "gpu engine" }, startCpu = {
            cpuTried = true
            "cpu engine"
        })

        assertEquals(FallbackResult.Started("gpu engine", Backend.GPU, gpuError = null), result)
        assertEquals(false, cpuTried)
    }

    @Test
    fun `when the GPU start throws, the CPU is started and the GPU error is kept`() {
        val result = startWithFallback(
            startGpu = { throw LiteRtLmJniException("OpenCL not found") },
            startCpu = { "cpu engine" },
        )

        val started = assertIs<FallbackResult.Started<String>>(result)
        assertEquals(Backend.CPU, started.backend)
        assertEquals("cpu engine", started.value)
        assertEquals("LiteRtLmJniException: OpenCL not found", started.gpuError)
    }

    @Test
    fun `when both throw, the result is Failed with both errors`() {
        val result = startWithFallback<String>(
            startGpu = { throw LiteRtLmJniException("OpenCL not found") },
            startCpu = { throw IllegalStateException("bad model file") },
        )

        val failed = assertIs<FallbackResult.Failed>(result)
        assertEquals(FailureReason.UNKNOWN, failed.reason)
        assertTrue("OpenCL not found" in failed.detail)
        assertTrue("bad model file" in failed.detail)
    }

    @Test
    fun `running out of memory on both backends is reported as out of memory`() {
        val result = startWithFallback<String>(
            startGpu = { throw OutOfMemoryError("gpu") },
            startCpu = { throw OutOfMemoryError("cpu") },
        )

        assertEquals(FailureReason.OUT_OF_MEMORY, assertIs<FallbackResult.Failed>(result).reason)
    }
}
