package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import org.junit.Test

private const val GENERATION_PACKAGE = "kotlin/dev/taiphuong/motif/data/generation"
private const val ANDROID_TRANSFER = "data/generation/src/androidMain/$GENERATION_PACKAGE/HttpModelTransfer.android.kt"
private const val IOS_TRANSFER = "data/generation/src/iosMain/$GENERATION_PACKAGE/UrlSessionModelTransfer.ios.kt"

class NetworkRulesTest {
    private val networkLibraries = fullNames("java.net", "javax.net", "android.net.http", "okhttp3", "io.ktor")

    private val urlSession = Regex("""\bNSURLSession""")

    private val otherDownloaders = fullNames(
        "com.google.ai.edge.litertlm.ModelSync",
        "com.google.ai.edge.litertlm.RangeFetcher",
        "android.app.DownloadManager",
        "android.webkit",
        "NSURLConnection",
        "dataWithContentsOfURL",
        "stringWithContentsOfURL",
        "contentsOfURL",
        "platform.Network",
        "platform.CFNetwork",
        "WKWebView",
        "platform.posix.socket",
        "platform.posix.connect",
        "platform.posix.getaddrinfo",
    )

    private val wildcardImports =
        Regex("""\bimport\s+(com\.google\.ai\.edge\.litertlm|android\.app|platform\.posix)\.\*""")

    @Test
    fun `only HttpModelTransfer names a network library`() {
        assertEquals(
            listOf(ANDROID_TRANSFER),
            productionFilesWith(networkLibraries),
            "The app opens a connection only to download a model. Leave that to HttpModelTransfer in :data:generation.",
        )
    }

    @Test
    fun `only UrlSessionModelTransfer names the network library of iOS`() {
        assertEquals(
            listOf(IOS_TRANSFER),
            productionFilesWith(urlSession),
            "The app opens a connection only to download a model. " +
                "Leave that to UrlSessionModelTransfer in :data:generation.",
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

    @Test
    fun `no file imports a whole package that holds another way to download`() {
        assertEquals(
            emptyList(),
            productionFilesWith(wildcardImports),
            "A wildcard import hides ModelSync, RangeFetcher, DownloadManager or socket from the rule above. " +
                "Import each class by its name.",
        )
    }

    @Test
    fun `a wildcard import of these packages is found, and an import of one class is not`() {
        val imports = listOf(
            "import com.google.ai.edge.litertlm.*",
            "import android.app.*",
            "import platform.posix.*",
            "import com.google.ai.edge.litertlm.Engine",
            "import android.app.Activity",
            "import android.app.job.*",
        )

        assertEquals(
            listOf("import com.google.ai.edge.litertlm.*", "import android.app.*", "import platform.posix.*"),
            imports.filter { wildcardImports.containsMatchIn(it) },
        )
    }

    @Test
    fun `Kotlin and Java files of every source folder that is not a test folder are read`() {
        val productionPaths = listOf(
            "app/src/main/kotlin/dev/taiphuong/motif/Example.kt",
            "app/src/main/java/dev/taiphuong/motif/Example.java",
            "app/src/debug/kotlin/dev/taiphuong/motif/Example.kt",
            "app/src/release/kotlin/dev/taiphuong/motif/Example.kt",
            "domain/design/src/commonMain/kotlin/dev/taiphuong/motif/domain/design/Example.kt",
            "domain/design/src/androidMain/kotlin/dev/taiphuong/motif/domain/design/Example.android.kt",
            "domain/design/src/iosMain/kotlin/dev/taiphuong/motif/domain/design/Example.ios.kt",
        )
        val otherPaths = listOf(
            "app/src/test/kotlin/dev/taiphuong/motif/ExampleTest.kt",
            "app/src/testDebug/kotlin/dev/taiphuong/motif/ExampleTest.kt",
            "app/src/androidTest/kotlin/dev/taiphuong/motif/ExampleTest.kt",
            "domain/design/src/commonTest/kotlin/dev/taiphuong/motif/domain/design/ExampleTest.kt",
            "domain/design/src/androidHostTest/kotlin/dev/taiphuong/motif/domain/design/ExampleTest.kt",
            "domain/design/src/iosSimulatorArm64Test/kotlin/dev/taiphuong/motif/domain/design/ExampleTest.kt",
            "app/build.gradle.kts",
        )

        assertEquals(productionPaths, (productionPaths + otherPaths).filter { isProductionSource(it) })
    }

    @Test
    fun `a folder named docs is skipped only at the top of the project`() {
        val foldersWithProductionCode = listOf(
            "domain/docs",
            "domain/docs/src/main/kotlin",
            "core/render/src/main/kotlin/dev/taiphuong/motif/build",
            "core/render/src/main/kotlin/dev/taiphuong/motif/docs",
        )
        val skippedFolders = listOf("docs", "core/model/build", ".git")

        assertEquals(
            foldersWithProductionCode,
            (foldersWithProductionCode + skippedFolders).filter { mayHoldProductionCode(it) },
        )
    }

    private fun fullNames(vararg names: String) =
        Regex(names.joinToString(separator = "|", prefix = """\b(""", postfix = """)\b""") { Regex.escape(it) })

    private fun productionFilesWith(names: Regex): List<String> = productionCodeFiles
        .filter { names.containsMatchIn(it.readText()) }
        .map { pathInProject(it) }
}
