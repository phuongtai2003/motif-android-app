package dev.taiphuong.motif.feature.onboarding.impl

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.MakeTasteDesigns
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

internal class OnboardingFakes(step: OnboardingStep = OnboardingStep.WELCOME, picks: Picks = Picks()) {
    val tastes = FakeTasteRepository(picks = picks)
    val settings = FakeTasteSettingsRepository(step)
    val designs = FakeDesignRepository(templates = allTemplates)
    val models = FakeModelRepository(readyModels = emptyList())

    private val viewModels = mutableListOf<OnboardingViewModel>()

    fun runViewModelTest(test: suspend TestScope.() -> Unit) = runTest {
        try {
            test()
        } finally {
            viewModels.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() }
        }
    }

    fun viewModel(tasteRepository: TasteRepository = tastes): OnboardingViewModel {
        val templates = variedTemplates()
        val readTastes = ReadTastes(tasteRepository, settings)
        return OnboardingViewModel(
            tasteRepository = tasteRepository,
            tasteSettingsRepository = settings,
            templateRepository = templates,
            makeTasteDesigns = MakeTasteDesigns(templates, readTastes),
            startFeedAgain = StartFeedAgain(
                designs,
                PlanFeedPage(designs, templates, readTastes),
                settings,
                OneTasteChangeAtATime(),
            ),
            isModelChoicePending = IsModelChoicePending(models),
        ).also(viewModels::add)
    }
}

internal fun effectsOf(viewModel: OnboardingViewModel): List<OnboardingEffect> {
    val effects = mutableListOf<OnboardingEffect>()
    viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
    return effects
}
