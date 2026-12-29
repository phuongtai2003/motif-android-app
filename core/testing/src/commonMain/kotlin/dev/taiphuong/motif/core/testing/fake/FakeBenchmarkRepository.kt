package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.domain.generation.model.BenchmarkReport
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.repository.SaveResult

class FakeBenchmarkRepository(
    var result: SaveResult = SaveResult.Saved("/sdcard/Android/data/dev.taiphuong.motif/files/benchmarks/run.json"),
) : BenchmarkRepository {
    val savedReports = mutableListOf<BenchmarkReport>()

    override suspend fun save(report: BenchmarkReport): SaveResult {
        savedReports += report
        return result
    }
}
