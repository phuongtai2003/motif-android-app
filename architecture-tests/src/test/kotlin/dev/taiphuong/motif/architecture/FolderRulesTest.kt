package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import org.junit.Test

private const val MOST_FILES_IN_A_FOLDER = 12
private const val DOWNLOAD_WORKER = "dev.taiphuong.motif.data.generation.ModelDownloadWorker"
private const val NIGHT_WORKER = "dev.taiphuong.motif.data.generation.DailyDropWorker"
private const val HOME_WIDGET_RECEIVER = "dev.taiphuong.motif.feature.widget.impl.HomeWidgetReceiver"
private const val DATABASE = "dev.taiphuong.motif.core.database.MotifDatabase"
private const val GENERATION_IN_COMMON = "data/generation/src/commonMain/kotlin/dev/taiphuong/motif/data/generation"
private const val GENERATION_ON_ANDROID = "data/generation/src/androidMain/kotlin/dev/taiphuong/motif/data/generation"
private const val WIDGET_ON_ANDROID =
    "feature/widget/impl/src/androidMain/kotlin/dev/taiphuong/motif/feature/widget/impl"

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
    fun `the two workers, the widget receiver and the database keep their full class name`() {
        val names = listOf(DOWNLOAD_WORKER, NIGHT_WORKER, HOME_WIDGET_RECEIVER, DATABASE)
        assertEquals(
            names,
            names.flatMap { fullNamesOf(it, code) },
            "WorkManager keeps the full names of ModelDownloadWorker and DailyDropWorker on the phone, home screens " +
                "store the full name of HomeWidgetReceiver, and Room names its schema folder after the one of " +
                "MotifDatabase. Put the class back into the package of its module.",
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
            "$GENERATION_ON_ANDROID/nightly/DailyDropWorker.android.kt" to
                "package dev.taiphuong.motif.data.generation.nightly\n\ninternal class DailyDropWorker(",
            "$WIDGET_ON_ANDROID/homescreen/HomeWidgetReceiver.android.kt" to
                "package dev.taiphuong.motif.feature.widget.impl.homescreen\n\ninternal class HomeWidgetReceiver(",
            "core/database/src/commonMain/kotlin/MotifDatabase.kt" to
                "package dev.taiphuong.motif.core.database.room\n\ninternal abstract class MotifDatabase :",
        )

        assertEquals(
            listOf("dev.taiphuong.motif.data.generation.download.ModelDownloadWorker"),
            fullNamesOf(DOWNLOAD_WORKER, files),
        )
        assertEquals(
            listOf("dev.taiphuong.motif.data.generation.nightly.DailyDropWorker"),
            fullNamesOf(NIGHT_WORKER, files),
        )
        assertEquals(
            listOf("dev.taiphuong.motif.feature.widget.impl.homescreen.HomeWidgetReceiver"),
            fullNamesOf(HOME_WIDGET_RECEIVER, files),
        )
        assertEquals(listOf("dev.taiphuong.motif.core.database.room.MotifDatabase"), fullNamesOf(DATABASE, files))
    }

    @Test
    fun `a renamed worker is missed, and its use in another file does not stand in for it`() {
        listOf(DOWNLOAD_WORKER, NIGHT_WORKER).forEach { worker ->
            val name = worker.substringAfterLast('.')
            val files = mapOf(
                "$GENERATION_ON_ANDROID/$name.android.kt" to
                    "package dev.taiphuong.motif.data.generation\n\ninternal class ${name}ForAll(",
                "$GENERATION_ON_ANDROID/di/GenerationDataModule.android.kt" to
                    "package dev.taiphuong.motif.data.generation.di\n\nval module = module { workerOf(::$name) }",
            )

            assertEquals(emptyList(), fullNamesOf(worker, files))
        }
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
