package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.assertEquals
import org.junit.Test

private const val GENERATION_SOURCES = "/data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation"

class NetworkRulesTest {
    private val networkLibraries = fullNames("java.net", "javax.net", "android.net.http", "okhttp3", "io.ktor")

    private val otherDownloaders = fullNames(
        "com.google.ai.edge.litertlm.ModelSync",
        "com.google.ai.edge.litertlm.RangeFetcher",
        "android.app.DownloadManager",
        "android.webkit",
    )

    @Test
    fun `only ModelTransfer names a network library`() {
        assertEquals(
            listOf("$GENERATION_SOURCES/ModelTransfer.kt"),
            productionFilesWith(networkLibraries),
            "The app opens a connection only to download a model. Leave that to ModelTransfer in :data:generation.",
        )
    }

    @Test
    fun `no file names another way to download`() {
        assertEquals(
            emptyList(),
            productionFilesWith(otherDownloaders),
            "These classes open a connection of their own. ModelTransfer in :data:generation is the only download code.",
        )
    }

    private fun fullNames(vararg names: String) =
        Regex(names.joinToString(separator = "|", prefix = """\b(""", postfix = """)\b""") { Regex.escape(it) })

    private fun productionFilesWith(names: Regex): List<String> = Konsist.scopeFromProject().files
        .filter { "/src/main/" in it.projectPath }
        .filter { names.containsMatchIn(it.text) }
        .map { it.projectPath }
}
