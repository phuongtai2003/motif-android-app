package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BackendFallbackTest {
    @Test
    fun `the GPU is used when it starts and the CPU is not tried`() {
        var cpuTried = false

        val result = startWithFallback(startGpu = { "gpu engine" }, startCpu = {
            cpuTried = true
            "cpu engine"
        })

        assertEquals(FallbackResult.Started("gpu engine", Backend.GPU, gpuError = null), result)
        assertEquals(false, cpuTried)
    }

    @Test
    fun `when the GPU start throws the CPU is started and the GPU error is kept`() {
        val result = startWithFallback(
            startGpu = { throw IllegalArgumentException("OpenCL not found") },
            startCpu = { "cpu engine" },
        )

        val started = assertIs<FallbackResult.Started<String>>(result)
        assertEquals(Backend.CPU, started.backend)
        assertEquals("cpu engine", started.value)
        assertEquals("IllegalArgumentException: OpenCL not found", started.gpuError)
    }

    @Test
    fun `when both throw the result is Failed with both errors`() {
        val result = startWithFallback<String>(
            startGpu = { throw IllegalArgumentException("OpenCL not found") },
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

    @Test
    fun `a CPU start without room for the cache is reported as no space with the missing size`() {
        val result = startWithFallback<String>(
            startGpu = { throw IllegalArgumentException("OpenCL not found") },
            startCpu = { throw NoRoomForCache(missingBytes = 250_000_000) },
        )

        val failed = assertIs<FallbackResult.Failed>(result)
        assertEquals(FailureReason.NO_SPACE, failed.reason)
        assertTrue("250 MB" in failed.detail)
    }

    @Test
    fun `with the CPU first the CPU is used when it starts and the GPU is not tried`() {
        var gpuTried = false

        val result = startWithFallback(
            startGpu = {
                gpuTried = true
                "gpu engine"
            },
            startCpu = { "cpu engine" },
            first = Backend.CPU,
        )

        assertEquals(FallbackResult.Started("cpu engine", Backend.CPU, gpuError = null), result)
        assertEquals(false, gpuTried)
    }

    @Test
    fun `with the CPU first and no room for its cache the GPU is started`() {
        var cpuTried = false

        val result = startWithFallback(
            startGpu = { "gpu engine" },
            startCpu = {
                cpuTried = true
                throw NoRoomForCache(missingBytes = 250_000_000)
            },
            first = Backend.CPU,
        )

        assertEquals(FallbackResult.Started("gpu engine", Backend.GPU, gpuError = null), result)
        assertEquals(true, cpuTried)
    }

    @Test
    fun `with the CPU first and both failing the reason is the one of the CPU and both errors are kept`() {
        val order = mutableListOf<Backend>()

        val result = startWithFallback<String>(
            startGpu = {
                order += Backend.GPU
                throw IllegalArgumentException("OpenCL not found")
            },
            startCpu = {
                order += Backend.CPU
                throw NoRoomForCache(missingBytes = 250_000_000)
            },
            first = Backend.CPU,
        )

        val failed = assertIs<FallbackResult.Failed>(result)
        assertEquals(listOf(Backend.CPU, Backend.GPU), order)
        assertEquals(FailureReason.NO_SPACE, failed.reason)
        assertTrue("OpenCL not found" in failed.detail)
        assertTrue("250 MB" in failed.detail)
    }
}
