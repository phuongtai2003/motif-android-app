package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.assertTrue
import org.junit.Test

/** Rule 5: a use case is a class with one public `operator fun invoke`. No interface with an implementation in data. */
class UseCaseRulesTest {
    private val scope = Konsist.scopeFromProduction()
    private val useCases = scope.classes().withPackage("..domain..usecase..")

    @Test
    fun `the rule finds the use cases`() {
        assertTrue(useCases.isNotEmpty(), "No class found in a usecase package of a domain module")
    }

    @Test
    fun `use cases are classes with a public operator invoke`() {
        val message = "A use case is a plain class in domain (preferences.md). " +
            "An interface would need an implementation somewhere else and adds a layer that holds no logic."

        // Passes when there are no use cases yet: strict = false allows an empty list.
        scope.interfaces().withPackage("..domain..usecase..")
            .assertTrue(strict = false, additionalMessage = message) { false }
        scope.objects().withPackage("..domain..usecase..")
            .assertTrue(strict = false, additionalMessage = message) { false }
        useCases.assertTrue(strict = false, additionalMessage = message) { useCase ->
            useCase.functions().any {
                it.name == "invoke" && it.hasOperatorModifier && it.hasPublicOrDefaultModifier
            }
        }
    }
}
