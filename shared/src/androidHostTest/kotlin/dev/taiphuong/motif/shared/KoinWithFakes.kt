package dev.taiphuong.motif.shared

import android.content.Context
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.nightly.FakeNightlySchedule
import dev.taiphuong.motif.core.testing.fake.practice.FakeGuessRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.practice.repository.GuessRepository
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import org.junit.rules.ExternalResource
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.robolectric.RuntimeEnvironment

class KoinWithFakes(
    private val designs: FakeDesignRepository,
    private val templates: TemplateRepository = FakeTemplateRepository(),
    private val models: ModelRepository = FakeModelRepository(readyModels = emptyList()),
    private val engine: ModelEngine = FakeModelEngine(),
    private val moreFakes: Module = module { },
) : ExternalResource() {
    private val fakes = module {
        single<Context> { RuntimeEnvironment.getApplication() }
        single<DesignRepository> { designs }
        single<CollectionRepository> { FakeCollectionRepository() }
        single<TemplateRepository> { templates }
        single<ModelRepository> { models }
        single<ModelEngine> { engine }
        single<NightlySchedule> { FakeNightlySchedule() }
        single<GuessRepository> { FakeGuessRepository() }
        single<TasteRepository> { FakeTasteRepository() }
        single<TasteSettingsRepository> { FakeTasteSettingsRepository() }
        single<HomeWidgetRepository> { FakeHomeWidgetRepository() }
        single<HomeScreen> { FakeHomeScreen() }
        single<WidgetPainter> { FakeWidgetPainter() }
    }

    override fun before() {
        startKoin { modules(sharedModules + fakes + moreFakes) }
    }

    override fun after() = stopKoin()
}
