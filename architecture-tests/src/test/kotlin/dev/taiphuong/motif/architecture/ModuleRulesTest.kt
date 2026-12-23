package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"

/** Rule 2: modules of the same kind stay independent of each other. */
class ModuleRulesTest {
    private val files = Konsist.scopeFromProject().files

    @Test
    fun `a data module never imports another data module`() {
        files.withPackage("$ROOT.data..").assertFalse(
            additionalMessage =
                "Data modules can't depend on each other. Shared storage code belongs in a core module.",
        ) { file ->
            val own = "$ROOT.data." + file.packagee!!.name.removePrefix("$ROOT.data.").substringBefore('.')
            file.imports.any { it.name.startsWith("$ROOT.data.") && !it.name.startsWith("$own.") }
        }
    }

    @Test
    fun `a feature impl module never imports another feature impl module`() {
        files.withPackage("$ROOT.feature..impl..").assertFalse(
            additionalMessage = "Features reach each other only through the other feature's api module " +
                "(its NavKey). Depending on an impl module couples two screens and slows the build.",
        ) { file ->
            val own = file.packagee!!.name.substringBefore(".impl") + ".impl"
            file.imports.any {
                it.name.startsWith("$ROOT.feature.") && it.name.contains(".impl.") && !it.name.startsWith("$own.")
            }
        }
    }

    @Test
    fun `a feature api module imports nothing from the project except core model`() {
        files.withPackage("$ROOT.feature..api..").assertFalse(
            additionalMessage = "An api module is the contract other features compile against. " +
                "Keep it tiny: its NavKey and types from :core:model only.",
        ) { file ->
            val own = file.packagee!!.name.substringBefore(".api") + ".api"
            file.imports.any {
                it.name.startsWith("$ROOT.") && !it.name.startsWith("$own.") && !it.name.startsWith("$ROOT.core.model.")
            }
        }
    }
}
