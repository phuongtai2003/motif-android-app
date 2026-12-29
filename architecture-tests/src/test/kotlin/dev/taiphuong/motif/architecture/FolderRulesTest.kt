package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import org.junit.Test

private const val MOST_FILES_IN_A_FOLDER = 12
private const val WORKER = "dev.taiphuong.motif.data.generation.ModelDownloadWorker"
private const val DATABASE = "dev.taiphuong.motif.core.database.MotifDatabase"
private const val GENERATION_IN_COMMON = "data/generation/src/commonMain/kotlin/dev/taiphuong/motif/data/generation"
private const val GENERATION_ON_ANDROID = "data/generation/src/androidMain/kotlin/dev/taiphuong/motif/data/generation"

class FolderRulesTest {
    private val packageName = Regex("""(?m)^package\s+([\w.]+)""")
    private val code = readAll(productionCodeFiles)

    @Test
    fun `no folder holds more than 12 production files in one source set`() {
        assertEquals(
            emptyList(),
            crowdedFolders(code.keys),
            "Split the folder by subject, as conventions.md says under Architecture.",
        )
    }

    @Test
    fun `the download worker and the database keep their full class name`() {
        assertEquals(
            listOf(WORKER, DATABASE),
            fullNamesOf(WORKER, code) + fullNamesOf(DATABASE, code),
            "WorkManager keeps the full name of ModelDownloadWorker on the phone, and Room names its schema folder " +
                "after the one of MotifDatabase. Put the class back into the package of its module.",
        )
    }

    @Test
    fun `a folder with 13 files is found, and one with 12 beside a subfolder and another source set is not`() {
        val crowded = filesIn("$GENERATION_IN_COMMON/download", count = 13)
        val full = filesIn("$GENERATION_IN_COMMON/storage", count = 12)
        val subfolder = filesIn("$GENERATION_IN_COMMON/storage/history", count = 1)
        val otherSourceSet = filesIn("$GENERATION_ON_ANDROID/storage", count = 12)

        assertEquals(
            listOf("$GENERATION_IN_COMMON/download"),
            crowdedFolders(crowded + full + subfolder + otherSourceSet),
        )
    }

    @Test
    fun `a moved worker and a moved database are found`() {
        val files = mapOf(
            "$GENERATION_ON_ANDROID/download/ModelDownloadWorker.android.kt" to
                "package dev.taiphuong.motif.data.generation.download\n\ninternal class ModelDownloadWorker(",
            "core/database/src/commonMain/kotlin/MotifDatabase.kt" to
                "package dev.taiphuong.motif.core.database.room\n\ninternal abstract class MotifDatabase :",
        )

        assertEquals(
            listOf("dev.taiphuong.motif.data.generation.download.ModelDownloadWorker"),
            fullNamesOf(WORKER, files),
        )
        assertEquals(listOf("dev.taiphuong.motif.core.database.room.MotifDatabase"), fullNamesOf(DATABASE, files))
    }

    @Test
    fun `a renamed worker is missed, and its use in another file does not stand in for it`() {
        val files = mapOf(
            "$GENERATION_ON_ANDROID/ModelDownloadWorker.android.kt" to
                "package dev.taiphuong.motif.data.generation\n\ninternal class ModelDownloadWorkerForAll(",
            "$GENERATION_ON_ANDROID/di/GenerationDataModule.android.kt" to
                "package dev.taiphuong.motif.data.generation.di\n\nval module = module { workerOf(::ModelDownloadWorker) }",
        )

        assertEquals(emptyList(), fullNamesOf(WORKER, files))
    }

    private fun crowdedFolders(paths: Collection<String>): List<String> =
        paths.groupingBy { it.substringBeforeLast('/') }.eachCount()
            .filterValues { it > MOST_FILES_IN_A_FOLDER }.keys.sorted()

    private fun fullNamesOf(fullName: String, files: Map<String, String>): List<String> {
        val name = fullName.substringAfterLast('.')
        val declaration = Regex("""(?m)^[\w @().]*\bclass\s+$name\b""")
        return files.values.filter { declaration.containsMatchIn(it) }
            .map { "${packageName.find(it)?.groupValues?.get(1)}.$name" }
    }

    private fun filesIn(folder: String, count: Int): List<String> = List(count) { "$folder/File$it.kt" }
}
