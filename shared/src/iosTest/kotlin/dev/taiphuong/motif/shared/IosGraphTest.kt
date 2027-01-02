package dev.taiphuong.motif.shared

import androidx.lifecycle.SavedStateHandle
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import dev.taiphuong.motif.feature.widget.api.PhoneWidgets
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.definition.BeanDefinition
import org.koin.core.error.InstanceCreationException
import org.koin.core.instance.InstanceFactory
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module

@OptIn(ExperimentalCoroutinesApi::class, KoinInternalApi::class)
class IosGraphTest {
    @BeforeTest
    fun holdMainDispatcher() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `every part of the app can be built`() {
        val phoneWidgetsModule = module { single<PhoneWidgets> { NoOpPhoneWidgets } }
        val builtParts = buildEveryPart(sharedModules + phoneWidgetsModule)

        val modulesWithoutABuiltPart = sharedModules.filter { module ->
            definitionsOf(module.mappings.values).none { it in builtParts }
        }
        assertTrue(builtParts.isNotEmpty(), "The test built nothing")
        assertEquals(emptyList(), modulesWithoutABuiltPart)
    }

    @Test
    fun `a part without a definition fails the check`() {
        val graph = module { singleOf(::ClassWithMissingPart) }

        assertFailsWith<InstanceCreationException> { buildEveryPart(listOf(graph)) }
    }

    private fun buildEveryPart(modules: List<Module>): Set<BeanDefinition<*>> {
        val application = koinApplication {
            allowOverride(false)
            modules(modules)
        }
        val definitions = definitionsOf(application.koin.instanceRegistry.instances.values)
        try {
            definitions.forEach { definition ->
                application.koin.get<Any>(definition.primaryType, definition.qualifier) {
                    parametersOf(
                        DetailNavKey(DesignId(1)),
                        ReelNavKey(DesignId(1), DesignList.History),
                        DesignList.Feed(type = null),
                        PromptNavKey(DesignId(1)),
                        AddToCollectionNavKey(DesignId(1)),
                        AddWidgetNavKey(DesignId(1)),
                        CollectionNavKey(CollectionId(1)),
                        ChangeTasteNavKey(TastePart.TONES),
                        SavedStateHandle(),
                    )
                }
            }
        } finally {
            application.close()
        }
        return definitions
    }

    private fun definitionsOf(factories: Collection<InstanceFactory<*>>): Set<BeanDefinition<*>> =
        factories.map { it.beanDefinition }.toSet()
}

private class MissingPart

private class ClassWithMissingPart(val part: MissingPart)

private object NoOpPhoneWidgets : PhoneWidgets {
    override fun reload() = Unit

    override fun findPicked(answer: (List<Long>?) -> Unit) = answer(emptyList())
}
