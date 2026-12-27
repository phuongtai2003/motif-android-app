package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

/** Rule 4: impl and data modules expose nothing except the entry builder and the Koin module. */
class VisibilityRulesTest {
    private val files = Konsist.scopeFromProduction().files.withPackage("..feature..impl..", "..data..")
    private val namesOfKoinModule = setOf("Module", "org.koin.core.module.Module")

    @Test
    fun `impl and data declarations are internal or private`() {
        val message = "Other modules must not reach into an impl or data module. Mark it internal. " +
            "The only public declarations are fun EntryProviderScope<NavKey>.xxxEntry() in an impl module and " +
            "the Koin module, val xxxModule: Module, in an impl or data module."

        files.flatMap { it.classesAndInterfacesAndObjects(includeNested = false) }
            .assertTrue(additionalMessage = message) { it.hasInternalModifier || it.hasPrivateModifier }

        files.flatMap { it.properties(includeNested = false) }
            .assertTrue(additionalMessage = message) { property ->
                property.hasInternalModifier || property.hasPrivateModifier ||
                    property.type?.name in namesOfKoinModule
            }

        files.flatMap { it.functions(includeNested = false) }
            .assertTrue(additionalMessage = message) { function ->
                function.hasInternalModifier || function.hasPrivateModifier ||
                    function.receiverType?.name?.startsWith("EntryProviderScope") == true
            }
    }
}
