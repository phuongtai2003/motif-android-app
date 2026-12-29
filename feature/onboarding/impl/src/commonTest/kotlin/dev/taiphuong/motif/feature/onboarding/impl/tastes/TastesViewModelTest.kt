package dev.taiphuong.motif.feature.onboarding.impl.tastes

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.TasteFakes
import dev.taiphuong.motif.feature.onboarding.impl.onePickOfEach
import dev.taiphuong.motif.feature.onboarding.impl.travel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private val storedFeel = Feel(energy = 0.2f)

@OptIn(ExperimentalCoroutinesApi::class)
class TastesViewModelTest {
    private val fakes = TasteFakes(feel = storedFeel)

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the stored taste shows and follows each change`() = runTest {
        val viewModel = viewModel()
        assertEquals(TastesUiState(onePickOfEach, storedFeel), viewModel.state.value)

        fakes.tastes.setPicked(travel, isPicked = true)
        fakes.settings.setFeel(Feel(density = 1f))

        assertEquals(TastesUiState(Picks(onePickOfEach.tags + travel), Feel(density = 1f)), viewModel.state.value)
    }

    @Test
    fun `a row opens its part and Back leaves`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        TastePart.entries.forEach { viewModel.onIntent(TastesIntent.Change(it)) }
        viewModel.onIntent(TastesIntent.GoBack)

        assertEquals(TastePart.entries.map(TastesEffect::ShowPart) + TastesEffect.GoBack, effects)
    }

    @Test
    fun `each button only asks and Cancel changes nothing`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        TasteQuestion.entries.forEach { question ->
            viewModel.onIntent(TastesIntent.Ask(question))
            assertEquals(question, viewModel.state.value.question)

            viewModel.onIntent(TastesIntent.Dismiss)
            assertNull(viewModel.state.value.question)
        }

        assertEquals(emptyList(), effects)
        assertEquals(onePickOfEach, fakes.tastes.picks())
        assertFalse(fakes.settings.wantsFreshFeed())
    }

    @Test
    fun `Fill again asks for a fresh Feed and shows it and a second tap does nothing`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        viewModel.onIntent(TastesIntent.Ask(TasteQuestion.FILL_AGAIN))
        viewModel.onIntent(TastesIntent.Confirm)
        viewModel.onIntent(TastesIntent.Confirm)

        assertTrue(fakes.settings.wantsFreshFeed())
        assertNull(viewModel.state.value.question)
        assertEquals(listOf<TastesEffect>(TastesEffect.ShowFeed), effects)
        assertEquals(onePickOfEach, fakes.tastes.picks())
    }

    @Test
    fun `a wish that can't be stored says so and stays`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)
        fakes.settings.failsWrites = true

        viewModel.onIntent(TastesIntent.Ask(TasteQuestion.FILL_AGAIN))
        viewModel.onIntent(TastesIntent.Confirm)

        assertEquals(listOf<TastesEffect>(TastesEffect.ShowFillFailure), effects)
    }

    @Test
    fun `Start over opens its screen and stores nothing`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        viewModel.onIntent(TastesIntent.Ask(TasteQuestion.START_OVER))
        viewModel.onIntent(TastesIntent.Confirm)

        assertEquals(listOf<TastesEffect>(TastesEffect.ShowStartOver), effects)
        assertEquals(onePickOfEach, fakes.tastes.picks())
        assertFalse(fakes.settings.wantsFreshFeed())
    }

    @Test
    fun `Reset empties the taste and stays and asks for a fresh Feed`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        viewModel.onIntent(TastesIntent.Ask(TasteQuestion.RESET))
        viewModel.onIntent(TastesIntent.Confirm)

        assertEquals(TastesUiState(picks = Picks(), feel = Feel()), viewModel.state.value)
        assertTrue(fakes.settings.wantsFreshFeed())
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `a reset that can't be stored says so and keeps the taste`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)
        fakes.tastes.failsWrites = true

        viewModel.onIntent(TastesIntent.Ask(TasteQuestion.RESET))
        viewModel.onIntent(TastesIntent.Confirm)

        assertEquals(TastesUiState(onePickOfEach, storedFeel), viewModel.state.value)
        assertFalse(fakes.settings.wantsFreshFeed())
        assertEquals(listOf<TastesEffect>(TastesEffect.ShowResetFailure), effects)
    }

    private fun viewModel() =
        TastesViewModel(fakes.tastes, fakes.settings, ChangeTaste(fakes.tastes, fakes.settings, fakes.oneAtATime))

    private fun effectsOf(viewModel: TastesViewModel): List<TastesEffect> {
        val effects = mutableListOf<TastesEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        return effects
    }
}
