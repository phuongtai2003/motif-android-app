package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class ModelRulesTest {
    private val projectRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "gradlew").exists() }

    private val foldersWithoutProductionCode =
        setOf("build", "docs", ".claude", ".git", ".gradle", ".idea", ".kotlin")

    private val productionFiles = projectRoot.walkTopDown()
        .onEnter { it.name !in foldersWithoutProductionCode }
        .filter { it.isFile && "/src/main/" in it.invariantSeparatorsPath }
        .toList()

    private val kotlinFiles = productionFiles.filter { it.extension == "kt" }
    private val stringResources = productionFiles.filter { it.name == "strings.xml" }

    private val modelName = Regex("""gemma|(?<!com\.google\.ai\.edge)\.litertlm\b""", RegexOption.IGNORE_CASE)
    private val developmentFolder = Regex("/data/local/tmp/motif")
    private val modelChange =
        Regex("""\b\w*modelRepository\s*(\?\.|\.|::)\s*(pick|download|delete)\b""", RegexOption.IGNORE_CASE)
    private val engineName = Regex("""\bModelEngine\b""")
    private val filesThatMayNameTheEngine =
        setOf("ModelEngine.kt", "ModelSession.kt", "LiteRtModelEngine.kt", "GenerationDataModule.kt")

    @Test
    fun `the rules read Kotlin files and string resources`() {
        assertTrue(kotlinFiles.isNotEmpty(), "No Kotlin files found under $projectRoot")
        assertTrue(stringResources.isNotEmpty(), "No strings.xml found under $projectRoot")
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
            "A model file is only looked for in models/ of the app's external files folder.",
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
                .filterNot {
                    it.startsWith("core/testing/") || it.substringAfterLast('/') in filesThatMayNameTheEngine
                },
            "Send requests to the model through ModelSession. It loads the picked model, runs one request at a time " +
                "and closes the engine.",
        )
    }

    private fun filesWith(text: Regex): List<String> = (kotlinFiles + stringResources)
        .filter { text.containsMatchIn(it.readText()) }
        .map { it.relativeTo(projectRoot).invariantSeparatorsPath }
}
