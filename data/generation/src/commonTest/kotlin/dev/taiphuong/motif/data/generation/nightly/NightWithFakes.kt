package dev.taiphuong.motif.data.generation.nightly

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignStorage
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.generation.usecase.MakeNightlyDesigns
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

internal class NightWithFakes(scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)) {
    val designs = FakeDesignRepository()
    val engine = FakeModelEngine()
    val makeNightlyDesigns: MakeNightlyDesigns

    init {
        val templates = FakeTemplateRepository()
        val tasteSettings = FakeTasteSettingsRepository(OnboardingStep.DONE)
        val models = FakeModelRepository()
        val session = ModelSession(engine, models, scope)
        val planFeedPage = PlanFeedPage(designs, templates, ReadTastes(FakeTasteRepository(), tasteSettings))
        makeNightlyDesigns = MakeNightlyDesigns(
            FakeDesignStorage(),
            designs,
            tasteSettings,
            models,
            StartFeedAgain(designs, planFeedPage, tasteSettings, OneTasteChangeAtATime()),
            FillFeedPage(
                planFeedPage,
                templates,
                designs,
                GenerateRecipe(session),
                FakePhoneCondition(),
                models,
                ArrangeDesign(session, templates),
            ),
            session,
        )
    }
}
