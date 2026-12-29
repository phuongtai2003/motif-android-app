package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.assertEquals
import org.junit.Test

private const val EXPERIMENTAL_OPT_IN = "ExperimentalMaterial3ExpressiveApi"
private const val DESIGN_SYSTEM_SOURCES =
    "/core/designsystem/src/commonMain/kotlin/dev/taiphuong/motif/core/designsystem"

class ExperimentalRulesTest {
    @Test
    fun `only ExperimentalMaterial names the experimental Material opt-in`() {
        val filesWithOptIn = Konsist.scopeFromProject().files
            .filter { it.name != ExperimentalRulesTest::class.simpleName }
            .filter { EXPERIMENTAL_OPT_IN in it.text }
            .map { it.projectPath }

        assertEquals(
            listOf("$DESIGN_SYSTEM_SOURCES/component/ExperimentalMaterial.kt"),
            filesWithOptIn,
            "Experimental Material parts are wrapped in ExperimentalMaterial.kt in :core:designsystem, " +
                "so a Material update that changes them breaks one file.",
        )
    }
}
