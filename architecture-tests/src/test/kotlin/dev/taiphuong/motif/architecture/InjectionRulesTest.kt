package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val IOS_START = "shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/MotifApplication.ios.kt"

class InjectionRulesTest {
    private val koin = nameOutsideStrings("org.koin")
    private val fileThatMayNameKoin =
        Regex(
            """\w*Modules?(\.(android|ios))?\.kt|\w*Entry\.kt|MotifApplication(\.ios)?\.kt|MainActivity\.kt""" +
                """|MainViewController\.ios\.kt""",
        )

    private val overrideLoggerOrComment = Regex("""\ballowOverride\([^)]*\)|\w*(?i:logger)\w*|//.*|/\*""")
    private val replacedLibraries = Regex("""hilt|dagger|javax\.inject""", RegexOption.IGNORE_CASE)
    private val fileThatCanNameALibrary =
        Regex(""".*\.(kt|java|gradle\.kts|pro|keep)|libs\.versions\.toml|AndroidManifest\.xml""")
    private val fileThatMayNameTheReplacedLibraries =
        "architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/InjectionRulesTest.kt"
    private val filesThatCanNameALibrary = projectRoot.walkTopDown()
        .onEnter { mayHoldProductionCode(pathInProject(it)) }
        .filter { it.isFile && fileThatCanNameALibrary.matches(it.name) }

    @Test
    fun `only module files, entry files and the files that start an app name Koin`() {
        assertEquals(
            emptyList(),
            otherFilesThatNameKoin(productionCodeFiles.associate { pathInProject(it) to it.readText() }),
            "Give a class its parts through its constructor and write its definition in the XxxModule.kt of its " +
                "module, so the class does not know the injection library.",
        )
    }

    @Test
    fun `a ViewModel and a screen that name Koin are found, and the files that may name it are not`() {
        val offenders = listOf(
            "feature/feed/impl/src/commonMain/kotlin/FeedViewModel.kt",
            "shared/src/commonMain/kotlin/MainViewModel.kt",
            "shared/src/iosMain/kotlin/MotifIosApp.ios.kt",
        )
        val allowed = listOf(
            "data/design/src/main/kotlin/DesignDataModule.kt",
            "data/generation/src/androidMain/kotlin/GenerationDataModule.android.kt",
            "data/generation/src/iosMain/kotlin/GenerationDataModule.ios.kt",
            "app/src/main/kotlin/MotifModules.kt",
            "shared/src/commonMain/kotlin/SharedModules.kt",
            "feature/feed/impl/src/commonMain/kotlin/FeedEntry.kt",
            "app/src/main/kotlin/MotifApplication.kt",
            "app/src/main/kotlin/MainActivity.kt",
            "shared/src/iosMain/kotlin/MotifApplication.ios.kt",
            "shared/src/iosMain/kotlin/MainViewController.ios.kt",
        )
        val files = (allowed + offenders).associateWith { "import org.koin.core.component.KoinComponent" }

        assertEquals(offenders, otherFilesThatNameKoin(files))
    }

    @Test
    fun `the iOS app starts Koin without a logger and with each definition once`() {
        assertTrue(
            startsKoinSafely(File(projectRoot, IOS_START).readText()),
            "Koin would log the names of its classes, or one definition could replace another without a word. Keep " +
                "allowOverride(false) in $IOS_START, and name no logger there.",
        )
    }

    @Test
    fun `a start of Koin with a logger or without allowOverride false is found, and a safe one is not`() {
        val safe = "startKoin {\n    allowOverride(false)\n    modules(sharedModules)\n}"
        val offenders = listOf(
            safe.replace("allowOverride(false)", "printLogger(Level.DEBUG)"),
            safe.replace("modules(", "printLogger()\n    modules("),
            safe.replace("modules(", "logger(PrintLogger())\n    modules("),
            safe.replace("allowOverride(false)", "allowOverride(true)"),
            safe.replace("allowOverride(false)", "// allowOverride(false)"),
            safe.replace("    allowOverride(false)\n", ""),
        )

        assertEquals(offenders, (offenders + safe).filterNot(::startsKoinSafely))
    }

    @Test
    fun `no code, build file, keep rule or manifest names Hilt, Dagger or javax inject`() {
        assertEquals(
            listOf(fileThatMayNameTheReplacedLibraries),
            filesThatNameReplacedLibraries(filesThatCanNameALibrary.associate { pathInProject(it) to it.readText() }),
            "Koin builds the app. Give a class a plain constructor and write its definition in the XxxModule.kt of " +
                "its module.",
        )
    }

    @Test
    fun `every kind of file that names Hilt, Dagger or javax inject is found`() {
        val offenders = mapOf(
            "domain/design/src/main/kotlin/ShuffleDesign.kt" to "import javax.inject.Inject",
            "app/src/test/kotlin/MainActivityTest.kt" to "@HiltAndroidTest",
            "build-logic/convention/src/main/kotlin/motif.example.gradle.kts" to
                "id(\"com.google.dagger.hilt.android\")",
            "gradle/libs.versions.toml" to "hilt = \"2.61\"",
            "app/proguard-rules.pro" to "-keep class dagger.** { *; }",
            "app/src/main/AndroidManifest.xml" to "android:name=\".Hilt_MotifApplication\"",
        )
        val others = mapOf(
            "data/design/src/main/kotlin/DesignDataModule.kt" to "import org.koin.dsl.module",
            "docs/motif.md" to "Hilt",
        )

        assertEquals(offenders.keys.toList(), filesThatNameReplacedLibraries(offenders + others))
    }

    private fun startsKoinSafely(code: String): Boolean =
        overrideLoggerOrComment.findAll(code).map { it.value }.toList() == listOf("allowOverride(false)")

    private fun filesThatNameReplacedLibraries(files: Map<String, String>): List<String> = files
        .filter { (path, text) ->
            fileThatCanNameALibrary.matches(File(path).name) && replacedLibraries.containsMatchIn(text)
        }
        .keys.toList()

    private fun otherFilesThatNameKoin(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> koin.containsMatchIn(text) && !fileThatMayNameKoin.matches(File(path).name) }
        .keys.toList()
}
