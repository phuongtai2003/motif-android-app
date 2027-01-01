package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.model.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.model.ReadRequestResult
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.model.sortingCases
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class RunSortingBenchmarkTest {
    private val engine = FakeModelEngine()

    private suspend fun TestScope.runSorting(): List<BenchmarkProgress> {
        val session = ModelSession(engine, FakeModelRepository(), backgroundScope)
        val readDesignRequest = ReadDesignRequest(session, FakeTemplateRepository())
        return RunSortingBenchmark(session, readDesignRequest, testScheduler.timeSource)().toList()
    }

    @Test
    fun `one wrong one failed and one wrong widget kind give 40 timed rows with 37 right and then the end`() = runTest {
        engine.loadMillis = 3_000
        engine.replyMillis = 2_000
        val replies: MutableList<EngineReply> = sortingCases.map { case ->
            val name = case.widget?.requestName ?: case.component.requestName
            EngineReply.Text("""{"component":"$name"}""", null)
        }.toMutableList()
        replies[0] = EngineReply.Text("""{"component":"none"}""", null)
        replies[1] = EngineReply.Failed(FailureReason.TIMED_OUT, "slow")
        replies[20] = EngineReply.Text("""{"component":"date widget"}""", null)
        engine.queueReplies(*replies.toTypedArray())

        val progress = runSorting()

        val rows = progress.filterIsInstance<BenchmarkProgress.RequestSorted>().map { it.row }
        val loaded = BenchmarkProgress.ModelLoaded(3_000, Backend.GPU, gpuError = null, wasAlreadyLoaded = false)
        assertEquals(listOf(BenchmarkProgress.LoadingModel, loaded), progress.take(2))
        assertEquals((1..40).toList(), rows.map { it.number })
        assertEquals(sortingCases, rows.map { it.case })
        assertTrue(rows.all { it.millis == 2_000L })
        assertEquals(listOf(1, 2, 21), rows.filterNot { it.isRight }.map { it.number })
        assertEquals(ReadRequestResult.Failed(FailureReason.TIMED_OUT), rows[1].result)
        assertEquals(BenchmarkProgress.SortingFinished, progress.last())
    }

    @Test
    fun `a failed load gives its reason and no row`() = runTest {
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")

        val failed = BenchmarkProgress.Failed(FailureReason.OUT_OF_MEMORY, "no memory")
        assertEquals(listOf(BenchmarkProgress.LoadingModel, failed), runSorting())
        assertTrue(engine.prompts.isEmpty())
    }
}
