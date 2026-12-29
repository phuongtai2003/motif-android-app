package dev.taiphuong.motif.feature.onboarding.impl

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class OneFailedWriteTest {
    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `a swap whose removal fails takes the new theme out again`() = runTest {
        val fourThemes = List(4) { Tag(TagKind.THEME, "theme $it") }
        val storedTastes = FakeTasteRepository(picks = Picks(fourThemes + music))
        val storing = CompletableDeferred<Unit>()
        val tastes = object : TasteRepository by storedTastes {
            override suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult {
                storing.await()
                return if (tag == music) TasteWriteResult.Failed else storedTastes.setPicked(tag, isPicked)
            }
        }
        val viewModel = OnboardingViewModel(
            tastes,
            FakeTasteSettingsRepository(OnboardingStep.THEMES),
            variedTemplates(),
            IsModelChoicePending(FakeModelRepository(readyModels = emptyList())),
        )
        val effects = mutableListOf<OnboardingEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }

        viewModel.onIntent(OnboardingIntent.Toggle(music))
        viewModel.onIntent(OnboardingIntent.Toggle(travel))
        storing.complete(Unit)

        assertEquals(Picks(fourThemes + music), viewModel.state.value.picks)
        assertEquals(Picks(fourThemes + music), storedTastes.picks())
        assertEquals(List<OnboardingEffect>(2) { OnboardingEffect.ShowSaveFailure }, effects)
    }
}
