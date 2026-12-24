package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.assertEquals
import org.junit.Test

private const val GENERATION_SOURCES = "/data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation"

class NetworkRulesTest {
    private val networkPackages = listOf("java.net", "javax.net", "android.net.http", "okhttp3", "io.ktor")

    @Test
    fun `only ModelTransfer imports a network library`() {
        val filesWithNetwork = Konsist.scopeFromProject().files
            .filter { "/src/main/" in it.projectPath }
            .filter { file -> file.imports.any { isFromNetworkPackage(it.name) } }
            .map { it.projectPath }

        assertEquals(
            listOf("$GENERATION_SOURCES/ModelTransfer.kt"),
            filesWithNetwork,
            "The app opens a connection only to download a model. Leave that to ModelTransfer in :data:generation.",
        )
    }

    private fun isFromNetworkPackage(importName: String) = networkPackages.any { importName.startsWith("$it.") }
}
