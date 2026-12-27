package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class ModelRulesTest {
    private val stringResources = productionFiles.filter { it.name == "strings.xml" }

    private val modelList = File(projectRoot, "data/generation/models.json").readText()
    private val modelNames = valuesOf("name", modelList)
    private val modelFamilies = modelNames.map { name -> name.takeWhile { it.isLetter() } }
    private val modelFileNames = valuesOf("modelFile", modelList)
    private val modelFileExtension = """(?<!com\.google\.ai\.edge)\.litertlm\b"""
    private val modelName = Regex(
        ((modelFamilies + modelFileNames).distinct().map(Regex::escape) + modelFileExtension).joinToString("|"),
        RegexOption.IGNORE_CASE,
    )
    private val developmentFolder = Regex("/data/local/tmp/motif")
    private val externalFolder = Regex(
        """\b(get)?(External(Files|Cache|Media)Dirs?|ObbDirs?)\b|\bEnvironment\s*\.\s*getExternal""",
        RegexOption.IGNORE_CASE,
    )
    private val fileThatMayNameTheExternalFolder =
        "data/generation/src/androidMain/kotlin/dev/taiphuong/motif/data/generation/AndroidDevice.android.kt"
    private val modelChange =
        Regex("""\b\w*modelRepository\s*(\?\.|\.|::)\s*(pick|download|delete)\b""", RegexOption.IGNORE_CASE)
    private val libraryName = Regex("""\bcom\W+google\W+ai\W+edge\W+litertlm\b""")
    private val fileThatMayNameTheLibrary =
        "data/generation/src/androidMain/kotlin/dev/taiphuong/motif/data/generation/LiteRtModelEngine.android.kt"
    private val cLibraryName = Regex("""(?<![\w.])litertlm\s*\.""")
    private val fileThatMayNameTheCLibrary =
        "data/generation/src/iosMain/kotlin/dev/taiphuong/motif/data/generation/LiteRtModelEngine.ios.kt"
    private val definitionOfTheCLibrary = "data/generation/src/nativeInterop/cinterop/litertlm.def"
    private val headersThatMayBeBound =
        setOf("CLiteRTLM/engine.h", "CLiteRTLM/conversation.h", "CLiteRTLM/error_reporter.h")
    private val definitionOfTheCipherLibrary = "core/database/src/nativeInterop/cinterop/sqlcipher.def"
    private val headersOfTheCipherLibrary = setOf("SQLCipher/sqlite3.h")
    private val boundHeader = Regex("""[\w/.]*(\.h\b|\*)|\bmodules\b""")
    private val headerName = Regex("""\w\.h\b""")
    private val frameworkName = Regex("LiteRT-?LM", RegexOption.IGNORE_CASE)
    private val linkerFlag = Regex(""""-framework",\s*CLiteRTLM,""")
    private val engineName = Regex("""\b(LiteRt|Fake)?ModelEngine\b""")
    private val filesThatMayNameTheEngine = setOf(
        "domain/generation/src/commonMain/kotlin/dev/taiphuong/motif/domain/generation/ModelEngine.kt",
        "domain/generation/src/commonMain/kotlin/dev/taiphuong/motif/domain/generation/ModelSession.kt",
        fileThatMayNameTheLibrary,
        fileThatMayNameTheCLibrary,
        "data/generation/src/androidMain/kotlin/dev/taiphuong/motif/data/generation/GenerationDataModule.android.kt",
        "data/generation/src/iosMain/kotlin/dev/taiphuong/motif/data/generation/GenerationDataModule.ios.kt",
    )

    @Test
    fun `the rules read code files, string resources and the list of models`() {
        assertTrue(productionCodeFiles.isNotEmpty(), "No Kotlin or Java files found under $projectRoot")
        assertTrue(stringResources.isNotEmpty(), "No strings.xml found under $projectRoot")
        assertTrue(modelNames.isNotEmpty(), "No model name found in models.json")
        assertEquals(modelNames.size, modelFileNames.size, "Not every name and file of models.json was read")
    }

    @Test
    fun `a value of the list is read with any white space around its colon`() {
        val list = """
            { "name": "First model" },
            { "name" : "Second model" },
            { "name"
                :
                "Third model" }
        """

        assertEquals(listOf("First model", "Second model", "Third model"), valuesOf("name", list))
    }

    @Test
    fun `only the list of models names a model or a model file`() {
        assertEquals(
            emptyList(),
            filesWith(modelName),
            "Models are named in models.json of :data:generation only, so a model can be added or replaced there. " +
                "Ask ModelRepository for the name and the file of a model.",
        )
    }

    @Test
    fun `no file names the old development folder`() {
        assertEquals(
            emptyList(),
            filesWith(developmentFolder),
            "A model file is only looked for in models/ of the app's private files folder.",
        )
    }

    @Test
    fun `only the benchmark results name the external files folder`() {
        assertEquals(
            emptyList(),
            filesWith(externalFolder) - fileThatMayNameTheExternalFolder,
            "A computer with adb can write the external files folder. Keep the files of the app in context.filesDir.",
        )
    }

    @Test
    fun `no feature picks, downloads or deletes a model through the repository`() {
        assertEquals(
            emptyList(),
            filesWith(modelChange).filter { it.startsWith("feature/") },
            "Call the use cases PickModel, DownloadModel and DeleteModel. They hold the rules of these actions.",
        )
    }

    @Test
    fun `only the session and the engine itself name the engine`() {
        assertEquals(
            emptyList(),
            filesWith(engineName)
                .filterNot { it.startsWith("core/testing/") || it in filesThatMayNameTheEngine },
            "Send requests to the model through ModelSession. It loads the picked model, runs one request at a time " +
                "and closes the engine.",
        )
    }

    @Test
    fun `only LiteRtModelEngine names the library that runs the models`() {
        assertEquals(
            emptyList(),
            filesWith(libraryName) - fileThatMayNameTheLibrary,
            "Send requests to the model through ModelSession. Only LiteRtModelEngine calls the library.",
        )
    }

    @Test
    fun `only LiteRtModelEngine of iOS names the C library that runs the models`() {
        assertEquals(
            listOf(fileThatMayNameTheCLibrary),
            filesThatName(cLibraryName, readAll(productionCodeFiles)),
            "Send requests to the model through ModelSession. Only LiteRtModelEngine.ios.kt calls the C library.",
        )
    }

    @Test
    fun `only the definitions of the two C libraries bind headers, and only the ones that are needed`() {
        assertEquals(
            mapOf(
                definitionOfTheCLibrary to headersThatMayBeBound,
                definitionOfTheCipherLibrary to headersOfTheCipherLibrary,
            ),
            headersByDefinition(readAll(cinteropDefinitions)),
            "LiteRtModelEngine needs three headers only, and the driver of the database one. Take the others out of " +
                "the .def file: model_sync.h downloads, and the app has its own download. Another C library gets its own entry in this rule.",
        )
        assertEquals(
            emptyList(),
            filesThatName(headerName, readAll(buildFiles)),
            "Name the headers of a C library in its .def file, where this rule reads them.",
        )
    }

    @Test
    fun `no Swift file names the library that runs the models`() {
        assertEquals(
            emptyList(),
            filesThatName(frameworkName, readAll(swiftFiles)),
            "Model code is shared Kotlin code. Call a function of :shared, which sends the request through " +
                "ModelSession.",
        )
    }

    @Test
    fun `the Xcode project only links the library that runs the models`() {
        assertEquals(
            emptyList(),
            projectsThatDoMoreThanLink(readAll(xcodeProjects)),
            "The task embedEngineForXcode of :shared fetches the library, checks it and copies it into the app. " +
                "Leave only the linker flag -framework CLiteRTLM in the project file, with no package and no file of " +
                "the library.",
        )
    }

    @Test
    fun `a second Kotlin file that names the C library is found, and the library of Android is not`() {
        val offenders = mapOf(
            "data/generation/src/iosMain/kotlin/Planted.ios.kt" to "import litertlm.litert_lm_engine_create",
            "shared/src/iosMain/kotlin/Planted.kt" to "val engine = litertlm.litert_lm_engine_create(settings)",
        )
        val others = mapOf(
            "data/generation/src/androidMain/kotlin/Engine.android.kt" to "import com.google.ai.edge.litertlm.Engine",
            "data/generation/src/commonMain/kotlin/ModelFiles.kt" to "val name = \"small.litertlm.part\"",
        )

        assertEquals(offenders.keys.toList(), filesThatName(cLibraryName, offenders + others))
    }

    @Test
    fun `a definition with the header of the downloader or with every header is found`() {
        val definitions = mapOf(
            "downloader.def" to "headers = CLiteRTLM/engine.h CLiteRTLM/model_sync.h",
            "everything.def" to "headerFilter = CLiteRTLM/*",
            "module.def" to "modules = CLiteRTLM",
        )

        assertEquals(
            mapOf(
                "downloader.def" to setOf("CLiteRTLM/engine.h", "CLiteRTLM/model_sync.h"),
                "everything.def" to setOf("CLiteRTLM/*"),
                "module.def" to setOf("modules"),
            ),
            headersByDefinition(definitions),
        )
    }

    @Test
    fun `a build file that binds a header is found, and a linker option is not`() {
        val files = mapOf(
            "data/planted/build.gradle.kts" to "cinterops.create(\"planted\") { header(\"CLiteRTLM/model_sync.h\") }",
            "data/generation/build.gradle.kts" to "linkerOpts(\"-framework\", \"CLiteRTLM\")",
        )

        assertEquals(listOf("data/planted/build.gradle.kts"), filesThatName(headerName, files))
    }

    @Test
    fun `a Swift file that names the library is found`() {
        val files = mapOf(
            "iosApp/iosApp/Planted.swift" to "import CLiteRTLM",
            "iosApp/iosApp/Package.swift" to "import LiteRTLM",
            "iosApp/iosApp/MotifApp.swift" to "import Shared",
        )

        assertEquals(
            listOf("iosApp/iosApp/Planted.swift", "iosApp/iosApp/Package.swift"),
            filesThatName(frameworkName, files),
        )
    }

    @Test
    fun `a project file that embeds the library or loads its package is found, and a linker flag is not`() {
        val flag = "\"-framework\",\n\t\t\t\t\tCLiteRTLM,\n"
        val projects = mapOf(
            "linked" to flag,
            "embedded" to "$flag path = Frameworks/CLiteRTLM.xcframework;",
            "package" to "repositoryURL = \"https://github.com/google-ai-edge/LiteRT-LM\";",
        )

        assertEquals(listOf("embedded", "package"), projectsThatDoMoreThanLink(projects))
    }

    private fun headersByDefinition(definitions: Map<String, String>): Map<String, Set<String>> =
        definitions.mapValues { (_, text) -> boundHeader.findAll(text).map { it.value }.toSet() }

    private fun projectsThatDoMoreThanLink(projects: Map<String, String>): List<String> =
        filesThatName(frameworkName, projects.mapValues { (_, text) -> text.replace(linkerFlag, "") })

    private fun valuesOf(key: String, list: String): List<String> =
        Regex(""""$key"\s*:\s*"([^"]+)"""").findAll(list).map { it.groupValues[1] }.toList()

    private fun filesWith(text: Regex): List<String> = (productionCodeFiles + stringResources)
        .filter { text.containsMatchIn(it.readText()) }
        .map { pathInProject(it) }
}
