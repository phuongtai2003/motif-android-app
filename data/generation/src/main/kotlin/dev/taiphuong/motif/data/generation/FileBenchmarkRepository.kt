package dev.taiphuong.motif.data.generation

import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.BenchmarkReport
import dev.taiphuong.motif.domain.generation.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.SaveResult
import java.io.File
import java.io.IOException
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class FileBenchmarkRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BenchmarkRepository {
    override suspend fun save(report: BenchmarkReport): SaveResult = withContext(Dispatchers.IO) {
        val folder = context.getExternalFilesDir(null)?.let { File(it, "benchmarks") }
            ?: return@withContext SaveResult.Failed("The external files folder is not available.")
        val now = ZonedDateTime.now()
        val file = File(folder, "benchmark-${now.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))}.json")
        val device = DeviceInfo(model = Build.MODEL, android = Build.VERSION.RELEASE, sdk = Build.VERSION.SDK_INT)
        try {
            folder.mkdirs()
            file.writeText(benchmarkJson(report, now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), device))
            SaveResult.Saved(file.absolutePath)
        } catch (e: IOException) {
            SaveResult.Failed(e.describe())
        }
    }
}
