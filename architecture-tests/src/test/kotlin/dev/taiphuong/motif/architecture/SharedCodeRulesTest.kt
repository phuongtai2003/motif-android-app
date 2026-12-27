package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class SharedCodeRulesTest {
    private val sharedSource = Regex("""(core/model|domain/[^/]+|data/generation|feature/[^/]+/api)/src/.+""")
    private val allowedPlace =
        Regex(""".+/src/(commonMain/.+|androidMain/.+\.android\.kt|iosMain/.+\.ios\.kt)""")
    private val sharedBuildFile =
        Regex("""(core/model|core/testing|domain/[^/]+|data/generation|feature/[^/]+/api)/build\.gradle\.kts""")
    private val sharedPlugin = Regex("""\bid\("motif\.(shared\.library|feature\.api)"\)""")
    private val frameworkDeclaration = Regex("""\b(XCF|f)ramework\s*[({]""")
    private val projectBuildFiles = projectRoot.walkTopDown()
        .onEnter { mayHoldProductionCode(pathInProject(it)) }
        .filter { it.isFile && isBuildFile(pathInProject(it)) }
        .associate { pathInProject(it) to it.readText() }

    @Test
    fun `every production file of a shared module is in commonMain or is named for its platform`() {
        val sources = productionCodeFiles.map { pathInProject(it) }.filter { sharedSource.matches(it) }

        assertTrue(sources.isNotEmpty(), "No production file of a shared module found under $projectRoot")
        assertEquals(
            emptyList(),
            sourcesInTheWrongPlace(sources),
            "The models, the domain and the nav keys are the same on Android and iOS, so their code is in " +
                "src/commonMain. A function that needs the platform is in src/androidMain/.../Name.android.kt " +
                "and src/iosMain/.../Name.ios.kt.",
        )
    }

    @Test
    fun `every shared module applies a shared plugin`() {
        val sharedBuildFiles = projectBuildFiles.filterKeys { sharedBuildFile.matches(it) }

        assertTrue(sharedBuildFiles.isNotEmpty(), "No build file of a shared module found under $projectRoot")
        assertEquals(
            emptyList(),
            buildFilesWithoutSharedPlugin(sharedBuildFiles),
            "These modules build for Android and iOS. Apply motif.shared.library, or motif.feature.api in the " +
                "api module of a feature.",
        )
    }

    @Test
    fun `the module shared is the only one that makes an iOS framework`() {
        assertEquals(
            listOf("shared/build.gradle.kts"),
            buildFilesWithFramework(projectBuildFiles),
            "The iOS app links one framework, and :shared makes it. A second framework would bring its own copy " +
                "of the shared code and of Kotlin. Add the module to the dependencies of :shared instead.",
        )
    }

    @Test
    fun `a use case for Android only and a module for the JVM only are found`() {
        val useCase = "domain/design/src/androidMain/kotlin/dev/taiphuong/motif/domain/design/usecase/Planted.kt"
        val sources = listOf(
            useCase,
            "domain/design/src/commonMain/kotlin/dev/taiphuong/motif/domain/design/usecase/Shared.kt",
            "domain/design/src/androidMain/kotlin/dev/taiphuong/motif/domain/design/Platform.android.kt",
            "domain/design/src/iosMain/kotlin/dev/taiphuong/motif/domain/design/Platform.ios.kt",
        )
        val buildFiles = mapOf(
            "domain/planted/build.gradle.kts" to "plugins { id(\"motif.jvm.library\") }",
            "domain/design/build.gradle.kts" to "plugins { id(\"motif.shared.library\") }",
            "feature/feed/api/build.gradle.kts" to "plugins { id(\"motif.feature.api\") }",
        )

        assertEquals(listOf(useCase), sourcesInTheWrongPlace(sources))
        assertEquals(listOf("domain/planted/build.gradle.kts"), buildFilesWithoutSharedPlugin(buildFiles))
    }

    @Test
    fun `a second module that makes a framework is found`() {
        val buildFiles = mapOf(
            "shared/build.gradle.kts" to "kotlin { iosArm64().binaries.framework { isStatic = true } }",
            "domain/planted/build.gradle.kts" to "kotlin { iosArm64 { binaries.framework(\"Planted\") } }",
            "domain/design/build.gradle.kts" to "plugins { id(\"motif.shared.library\") }",
        )

        assertEquals(
            listOf("shared/build.gradle.kts", "domain/planted/build.gradle.kts"),
            buildFilesWithFramework(buildFiles),
        )
    }

    private fun isBuildFile(pathInProject: String): Boolean =
        pathInProject.endsWith(".gradle.kts") || pathInProject.startsWith("build-logic/")

    private fun sourcesInTheWrongPlace(sources: List<String>): List<String> =
        sources.filterNot { allowedPlace.matches(it) }

    private fun buildFilesWithoutSharedPlugin(buildFiles: Map<String, String>): List<String> =
        buildFiles.filterValues { !sharedPlugin.containsMatchIn(it) }.keys.toList()

    private fun buildFilesWithFramework(buildFiles: Map<String, String>): List<String> =
        buildFiles.filterValues { frameworkDeclaration.containsMatchIn(it) }.keys.toList()
}
