package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** Rule 6: build files use implementation, never api. */
class GradleRulesTest {
    private val projectRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "gradlew").exists() }

    private val apiDependency = Regex("""(^|[^\w.])"?api"?\s*\(""", RegexOption.MULTILINE)

    @Test
    fun `no build file declares an api dependency`() {
        val buildFiles = projectRoot.walkTopDown()
            .onEnter { it.name !in setOf("build", ".gradle", ".kotlin", ".idea") }
            .filter { it.isFile }
            .filter {
                it.name == "build.gradle.kts" || it.path.contains("${File.separator}build-logic${File.separator}")
            }
            .toList()

        val offenders = buildFiles.filter { apiDependency.containsMatchIn(it.readText()) }

        assertTrue(buildFiles.isNotEmpty(), "No build files found under $projectRoot")
        assertTrue(
            offenders.isEmpty(),
            "Use implementation instead of api, so a change in one module does not recompile every module " +
                "above it. Found api in: ${offenders.map { it.relativeTo(projectRoot) }}",
        )
    }
}
