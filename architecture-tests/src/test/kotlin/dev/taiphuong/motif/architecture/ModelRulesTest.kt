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
    private val engineName = Regex("""\b(LiteRt|Fake)?ModelEngine\b""")
    private val filesThatMayNameTheEngine = setOf(
        "domain/generation/src/commonMain/kotlin/dev/taiphuong/motif/domain/generation/ModelEngine.kt",
        "domain/generation/src/commonMain/kotlin/dev/taiphuong/motif/domain/generation/ModelSession.kt",
        fileThatMayNameTheLibrary,
        "data/generation/src/iosMain/kotlin/dev/taiphuong/motif/data/generation/LiteRtModelEngine.ios.kt",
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

    private fun valuesOf(key: String, list: String): List<String> =
        Regex(""""$key"\s*:\s*"([^"]+)"""").findAll(list).map { it.groupValues[1] }.toList()

    private fun filesWith(text: Regex): List<String> = (productionCodeFiles + stringResources)
        .filter { text.containsMatchIn(it.readText()) }
        .map { pathInProject(it) }
}
