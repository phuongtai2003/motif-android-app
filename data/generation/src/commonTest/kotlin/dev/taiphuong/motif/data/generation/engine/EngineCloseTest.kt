package dev.taiphuong.motif.data.generation.engine

import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class EngineCloseTest {
    @Test
    fun `a close that throws returns its exception`() {
        val error = IllegalStateException("Engine is not initialized")

        assertSame(error, closeAndCatch { throw error })
    }

    @Test
    fun `a close that works returns null`() {
        assertNull(closeAndCatch { })
    }

    @Test
    fun `a cancelled close is thrown on`() {
        assertFailsWith<CancellationException> { closeAndCatch { throw CancellationException("cancelled") } }
    }
}
