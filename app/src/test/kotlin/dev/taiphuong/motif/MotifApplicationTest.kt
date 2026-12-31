package dev.taiphuong.motif

import androidx.work.WorkManager
import dev.taiphuong.motif.core.testing.fake.SilentDesignStorage
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.usecase.CreateCollection
import dev.taiphuong.motif.domain.design.usecase.RenameCollection
import dev.taiphuong.motif.domain.design.usecase.ShuffleDesign
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.CreateDesign
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipeBatch
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.generation.usecase.MakeNightlyDesigns
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import dev.taiphuong.motif.domain.generation.usecase.RunModelBenchmark
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.MakeTasteDesigns
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import dev.taiphuong.motif.shared.start.MainViewModel
import kotlin.reflect.KClass
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.android.getKoin
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.core.module.Module
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private val partsWithOneInstance: List<KClass<*>> = listOf(
    DesignRepository::class,
    CollectionRepository::class,
    DesignStorage::class,
    TemplateRepository::class,
    ModelRepository::class,
    AppearanceRepository::class,
    TasteRepository::class,
    TasteSettingsRepository::class,
    RateDesign::class,
    ModelSession::class,
    LoadMore::class,
)

private val useCases: List<KClass<*>> = listOf(
    AddQuickMix::class,
    ShuffleDesign::class,
    CreateCollection::class,
    RenameCollection::class,
    CreateDesign::class,
    DeleteModel::class,
    DownloadModel::class,
    FillFeedPage::class,
    GenerateRecipe::class,
    GenerateRecipeBatch::class,
    IsModelChoicePending::class,
    MakeNightlyDesigns::class,
    MakeTasteDesigns::class,
    PickModel::class,
    PlanFeedPage::class,
    ReadTastes::class,
    RunModelBenchmark::class,
    StartFeedAgain::class,
)

private val openingThatNeedsNoModel: Module = module {
    single<DesignStorage> { SilentDesignStorage() }
    single<ModelSession> { error("The opening builds the model session") }
    factory<WorkManager> { error("The opening starts WorkManager before the first screen is known") }
}

@RunWith(RobolectricTestRunner::class)
class MotifApplicationTest {
    private val application = RuntimeEnvironment.getApplication() as MotifApplication
    private val koin = application.getKoin()

    @Test
    fun `the started app builds every repository, the storage, the session and every use case`() =
        (partsWithOneInstance + BenchmarkRepository::class + useCases).forEach { part ->
            assertTrue(part.isInstance(koin.get<Any>(part)), part.simpleName)
        }

    @Test
    fun `the parts that keep a state are one instance`() =
        partsWithOneInstance.forEach { part -> assertSame(koin.get<Any>(part), koin.get<Any>(part), part.simpleName) }

    @Test
    fun `WorkManager gets the worker factory of Koin`() {
        assertIs<KoinWorkerFactory>(application.workManagerConfiguration.workerFactory)
    }

    @Test
    fun `the opening builds neither the model session nor WorkManager before the first screen is known`() {
        koin.loadModules(listOf(openingThatNeedsNoModel))

        assertNull(koin.get<MainViewModel>().state.value.startScreen)
    }
}
