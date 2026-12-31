package dev.taiphuong.motif.feature.create.impl

import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.CreateDesign
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.generation.usecase.ReadDesignRequest
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes

internal fun createViewModelWith(
    session: ModelSession,
    models: ModelRepository,
    designs: DesignRepository,
    templates: TemplateRepository,
): CreateViewModel {
    val tastes = FakeTasteRepository()
    return CreateViewModel(
        designs,
        templates,
        models,
        ReadDesignRequest(session, templates),
        CreateDesign(
            templates,
            ReadTastes(tastes, FakeTasteSettingsRepository()),
            GenerateRecipe(session),
            ArrangeDesign(session, templates),
            models,
            RateDesign(designs, FakeCollectionRepository(), templates, tastes),
        ),
    )
}
