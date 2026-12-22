package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private const val DESIGN_SYSTEM = "dev.taiphuong.motif.core.designsystem"

class GlassRulesTest {
    private val files = Konsist.scopeFromProject().files

    @Test
    fun `only the design system imports Haze`() {
        files.filter { it.packagee?.name != DESIGN_SYSTEM }.assertFalse(
            additionalMessage = "Blur goes through GlassBackdrop, glassSource and glassBlur in :core:designsystem, " +
                "so the blur library can be replaced in one file.",
        ) { file -> file.imports.any { it.name.startsWith("dev.chrisbanes.haze") } }
    }
}
