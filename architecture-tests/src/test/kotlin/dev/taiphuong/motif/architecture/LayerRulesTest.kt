package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"

/** Rule 1: presentation and data depend on domain, never the other way round. */
class LayerRulesTest {
    private val files = Konsist.scopeFromProject().files

    @Test
    fun `domain imports only domain and core model, and nothing from Android`() {
        val allowed = listOf("$ROOT.domain.", "$ROOT.core.model.")
        val allowedInTests = allowed + "$ROOT.core.testing."
        files.withPackage("..domain..", "..core.model..").assertFalse(
            additionalMessage = "Domain is pure Kotlin and sits at the center. It may use other domain modules " +
                "and :core:model only. It must not know about data, screens or Android, so it stays easy to " +
                "test and reuse. Only androidx.paging is allowed. Its tests may also use the fakes in :core:testing.",
        ) { file ->
            val allowed = if (file.sourceSetName.endsWith("test", ignoreCase = true)) allowedInTests else allowed
            file.imports.any { import ->
                val name = import.name
                (name.startsWith("$ROOT.") && allowed.none { name.startsWith(it) }) ||
                    (
                        (name.startsWith("android.") || name.startsWith("androidx.")) &&
                            !name.startsWith("androidx.paging.")
                        )
            }
        }
    }

    @Test
    fun `data imports nothing from features`() {
        files.withPackage("$ROOT.data..").assertFalse(
            additionalMessage = "Data implements domain interfaces. It must not know which screens use it.",
        ) { file -> file.imports.any { it.name.startsWith("$ROOT.feature.") } }
    }

    @Test
    fun `features import nothing from data`() {
        files.withPackage("$ROOT.feature..").assertFalse(
            additionalMessage = "Features talk to domain interfaces. Only :app and :shared wire in the data " +
                "modules, so a storage change never touches a screen.",
        ) { file -> file.imports.any { it.name.startsWith("$ROOT.data.") } }
    }

    @Test
    fun `only the app imports from shared`() {
        files.withPackage("$ROOT.feature..", "$ROOT.domain..", "$ROOT.data..", "$ROOT.core..").assertFalse(
            additionalMessage = ":shared puts the app together for Android and iOS, so it knows the data modules. " +
                "A module that imports it would reach them too. Move what the module needs to :domain or :core.",
        ) { file -> file.imports.any { it.name.startsWith("$ROOT.shared.") } }
    }
}
