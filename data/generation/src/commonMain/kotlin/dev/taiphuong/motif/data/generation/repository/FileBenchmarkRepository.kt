package dev.taiphuong.motif.data.generation.repository

import dev.taiphuong.motif.data.generation.engine.describe
import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.domain.generation.model.BenchmarkReport
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.repository.SaveResult
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.IOException
import okio.Path

internal data class SaveTime(val forFileName: String, val withOffset: String)

internal class FileBenchmarkRepository(
    private val benchmarksFolder: () -> Path?,
    private val device: () -> DeviceInfo,
    private val now: () -> SaveTime,
) : BenchmarkRepository {
    override suspend fun save(report: BenchmarkReport): SaveResult = withContext(ioDispatcher) {
        val folder = benchmarksFolder()
            ?: return@withContext SaveResult.Failed("The external files folder is not available.")
        val time = now()
        val file = folder.resolve("benchmark-${time.forFileName}.json")
        val json = benchmarkJson(report, time.withOffset, device())
        try {
            FileSystem.SYSTEM.createDirectories(folder)
            FileSystem.SYSTEM.write(file) { writeUtf8(json) }
            SaveResult.Saved(file.toString())
        } catch (e: IOException) {
            SaveResult.Failed(e.describe())
        }
    }
}
