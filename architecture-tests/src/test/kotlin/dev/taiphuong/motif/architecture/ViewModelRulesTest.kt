package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.properties
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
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
}
