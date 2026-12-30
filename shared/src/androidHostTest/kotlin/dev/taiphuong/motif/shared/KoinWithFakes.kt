package dev.taiphuong.motif.shared

import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import org.junit.rules.ExternalResource
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class KoinWithFakes(private val designs: FakeDesignRepository) : ExternalResource() {
    private val fakes = module {
        single<DesignRepository> { designs }
        single<CollectionRepository> { FakeCollectionRepository() }
        single<TemplateRepository> { FakeTemplateRepository() }
        single<TasteRepository> { FakeTasteRepository() }
        single<TasteSettingsRepository> { FakeTasteSettingsRepository() }
    }

    override fun before() {
        startKoin { modules(sharedModules + fakes) }
    }

    override fun after() = stopKoin()
}
