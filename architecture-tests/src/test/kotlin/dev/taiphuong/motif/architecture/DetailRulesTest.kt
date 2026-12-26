package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import java.io.File
import kotlin.test.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"

class DetailRulesTest {
    private val projectRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "gradlew").exists() }

    @Test
    fun `Detail imports nothing from generation`() {
        Konsist.scopeFromProject().files.withPackage("$ROOT.feature.detail.impl..").assertFalse(
            additionalMessage =
                "Editing a design never calls the model. The design and the prompt come from the recipe.",
        ) { file -> file.imports.any { it.name.startsWith("$ROOT.domain.generation.") } }
    }

    @Test
    fun `DetailViewModel has no SavedStateHandle`() {
        val viewModel = Konsist.scopeFromProject().classes().first { it.name == "DetailViewModel" }
        val parameterTypes = viewModel.constructors.flatMap { it.parameters }.map { it.type.text }
        val propertyTypes = viewModel.properties().mapNotNull { it.type?.text }

        assertFalse(
            (parameterTypes + propertyTypes).any { "SavedStateHandle" in it },
            "The values and the locks of a design stay in the ViewModel and never go into the saved state.",
        )
    }

    @Test
    fun `Detail does not depend on the generation module`() {
        val buildFile = projectRoot.resolve("feature/detail/impl/build.gradle.kts").readText()

        assertFalse(
            Regex("""domain[.:]generation""").containsMatchIn(buildFile),
            "Editing a design never calls the model, so :feature:detail:impl must not depend on :domain:generation.",
        )
    }
}
