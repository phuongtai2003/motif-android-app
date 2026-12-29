package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.properties
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

/** Rule 3: state changes go through `_state.update { }`, and only the ViewModel can change its state. */
class ViewModelRulesTest {
    private val scope = Konsist.scopeFromProject()

    @Test
    fun `state flows are never assigned with value`() {
        // Catches plain and compound assignments (=, +=, -= and so on), but not a == comparison.
        // Don't write an example here: this test also scans its own file.
        val assignment = Regex("""\b_\w+\.value\s*[-+*/%]?=(?!=)""")
        scope.files.assertFalse(
            additionalMessage = "Use _state.update { it.copy(...) }. Assigning .value reads and writes in two steps, " +
                "so two updates at the same time can lose one of them.",
        ) { file -> assignment.containsMatchIn(file.text) }
    }

    @Test
    fun `ViewModels expose no MutableStateFlow`() {
        scope.classes().withNameEndingWith("ViewModel").properties().assertFalse(
            additionalMessage = "Expose a read-only StateFlow (_state.asStateFlow()). " +
                "Only the ViewModel may change its state.",
        ) { property -> !property.hasPrivateModifier && property.text.contains("MutableStateFlow") }
    }

    @Test
    fun `the only public function of a ViewModel is onIntent`() {
        val sources = readAll(productionCodeFiles)
        assertTrue(sources.keys.any { it.endsWith("/FeedViewModel.kt") })

        assertEquals(
            emptyList(),
            otherPublicFunctionsOfViewModels(sources),
            "Take each action through onIntent(intent), and make the other functions private.",
        )
    }

    @Test
    fun `another public function of a ViewModel is found, and onIntent and hidden ones are not`() {
        val files = mapOf(
            "PlantedViewModel.kt" to """
                |internal class PlantedViewModel(
                |    private val id: Long,
                |) : ViewModel() {
                |    fun onIntent(intent: PlantedIntent) {}
                |    fun onTap() {}
                |    public suspend fun <T> load(value: T) = value
                |    private fun hide() {}
                |    internal fun show() {}
                |    override fun onCleared() {}
                |}
                |
                |private class Helper {
                |    fun help() {}
                |}
            """.trimMargin(),
        )

        assertEquals(
            listOf("PlantedViewModel.onTap", "PlantedViewModel.load"),
            otherPublicFunctionsOfViewModels(files),
        )
    }
}

private val viewModelClass = Regex("""(?m)^[\w ]*\bclass (\w+ViewModel)\b[\s\S]*?^}""")
private val publicFunction =
    Regex("""(?m)^ {4}(?:(?:public|open|final|suspend|inline|operator|infix|tailrec)\s+)*fun\s+(?:<[^>]*>\s*)?(\w+)""")

internal fun otherPublicFunctionsOfViewModels(files: Map<String, String>): List<String> = files.values
    .flatMap { viewModelClass.findAll(it) }
    .flatMap { viewModel ->
        publicFunction.findAll(viewModel.value)
            .map { it.groupValues[1] }
            .filterNot { it == "onIntent" }
            .map { "${viewModel.groupValues[1]}.$it" }
    }
