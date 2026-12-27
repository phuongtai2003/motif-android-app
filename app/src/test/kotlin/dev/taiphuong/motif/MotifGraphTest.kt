package dev.taiphuong.motif

import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import kotlin.reflect.KClass
import kotlin.test.assertFailsWith
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import org.junit.Test
import org.koin.android.test.verify.verify
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.koin.test.verify.MissingKoinDefinitionException

private val navKeys: List<KClass<*>> =
    listOf(DetailNavKey::class, AddToCollectionNavKey::class, CollectionNavKey::class)

private val typesOfTestConstructors: List<KClass<*>> =
    listOf(Function0::class, CoroutineScope::class, TimeSource::class)

private val typesThatDatabaseModuleBuilds: List<KClass<*>> =
    listOf(
        Function0::class,
        Class.forName("dev.taiphuong.motif.core.database.PassphraseCipher").kotlin,
        Class.forName("dev.taiphuong.motif.core.database.DatabaseFileCheck").kotlin,
    )

class MotifGraphTest {
    @Test
    fun `every part of the app has a definition`() = checkGraph(module { includes(motifModules) })

    @Test
    fun `a part without a definition fails the check`() {
        val graph = module { singleOf(::ClassWithMissingPart) }

        assertFailsWith<MissingKoinDefinitionException> { checkGraph(graph) }
    }

    @OptIn(KoinExperimentalAPI::class)
    private fun checkGraph(graph: Module) =
        graph.verify(extraTypes = navKeys + typesOfTestConstructors + typesThatDatabaseModuleBuilds)
}

private class MissingPart

private class ClassWithMissingPart(val part: MissingPart)
