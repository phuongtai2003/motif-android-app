package dev.taiphuong.motif

import androidx.lifecycle.SavedStateHandle
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import dev.taiphuong.motif.shared.sharedModules
import kotlin.reflect.KClass
import kotlin.test.assertFailsWith
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import org.junit.Test
import org.koin.android.test.verify.verify
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.koin.test.verify.MissingKoinDefinitionException

private val navKeys: List<KClass<*>> =
    listOf(
        DetailNavKey::class,
        ReelNavKey::class,
        DesignList.Feed::class,
        PromptNavKey::class,
        AddToCollectionNavKey::class,
        AddWidgetNavKey::class,
        CollectionNavKey::class,
        ChangeTasteNavKey::class,
    )

private val typesOfTestConstructors: List<KClass<*>> =
    listOf(CoroutineScope::class, CoroutineDispatcher::class, TimeSource::class)

private val typeOfFunctionsWrittenInPlace: List<KClass<*>> = listOf(Function0::class, Function1::class)

class MotifGraphTest {
    @Test
    fun `every part of the app has a definition`() = checkGraph(module { includes(sharedModules) })

    @Test
    fun `a part without a definition fails the check`() {
        val graph = module { singleOf(::ClassWithMissingPart) }

        assertFailsWith<MissingKoinDefinitionException> { checkGraph(graph) }
    }

    @OptIn(KoinExperimentalAPI::class)
    private fun checkGraph(graph: Module) =
        graph.verify(
            extraTypes =
                navKeys + SavedStateHandle::class + typesOfTestConstructors + typeOfFunctionsWrittenInPlace,
        )
}

private class MissingPart

private class ClassWithMissingPart(val part: MissingPart)
