package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

/** Rule 4: impl and data modules expose nothing except the entry builder. */
class VisibilityRulesTest {
    private val files = Konsist.scopeFromProduction().files.withPackage("..feature..impl..", "..data..")

    @Test
    fun `impl and data declarations are internal or private`() {
        val message = "Other modules must not reach into an impl or data module. Mark it internal. " +
            "The only public declaration in an impl module is fun EntryProviderScope<NavKey>.xxxEntry()."

        files.flatMap { it.classesAndInterfacesAndObjects(includeNested = false) }
            .assertTrue(additionalMessage = message) { it.hasInternalModifier || it.hasPrivateModifier }

        files.flatMap { it.properties(includeNested = false) }
            .assertTrue(additionalMessage = message) { it.hasInternalModifier || it.hasPrivateModifier }

        files.flatMap { it.functions(includeNested = false) }
            .assertTrue(additionalMessage = message) { function ->
                function.hasInternalModifier || function.hasPrivateModifier ||
                    function.receiverType?.name?.startsWith("EntryProviderScope") == true
            }
    }
}
