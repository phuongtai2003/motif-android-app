package dev.taiphuong.motif.feature.settings.impl.home

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.nightly.FakeNightlySchedule
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.onboarding.api.TastesNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    private val schedule = FakeNightlySchedule()
    private val models = FakeModelRepository()

    @Test
    fun `the switch shows whether the job is on when there is a model`() {
        listOf(false, true).forEach { isOn ->
            val viewModel = SettingsViewModel(FakeNightlySchedule(isOn), models)

            assertEquals(NightlySwitch(isOn, hasModel = true), viewModel.state.value.nightlySwitch)
        }
    }

    @Test
    fun `without a model the switch is off also when the job is on and it is on again with a new model`() {
        val viewModel = SettingsViewModel(FakeNightlySchedule(isOn = true), models)

        models.show(smallModel, ModelState.NotInstalled())
        assertEquals(NightlySwitch(isOn = false, hasModel = false), viewModel.state.value.nightlySwitch)

        models.show(smallModel, ModelState.Ready)
        assertEquals(NightlySwitch(isOn = true, hasModel = true), viewModel.state.value.nightlySwitch)
    }

    @Test
    fun `the job follows the switch`() = runTest {
        val viewModel = SettingsViewModel(schedule, models)

        viewModel.onIntent(SettingsIntent.TurnNightlyDesigns(isOn = true))
        assertEquals(true, schedule.observeIsOn().first())
        assertEquals(true, viewModel.state.value.nightlySwitch?.isOn)

        viewModel.onIntent(SettingsIntent.TurnNightlyDesigns(isOn = false))
        assertEquals(false, schedule.observeIsOn().first())
        assertEquals(false, viewModel.state.value.nightlySwitch?.isOn)
    }

    @Test
    fun `a change that can't be saved shows the failure and the switch stays`() {
        listOf(false, true).forEach { isOn ->
            val failingSchedule = FakeNightlySchedule(isOn).apply { result = NightlyScheduleResult.Failed }
            val viewModel = SettingsViewModel(failingSchedule, models)
            val effects = effectsOf(viewModel)

            viewModel.onIntent(SettingsIntent.TurnNightlyDesigns(!isOn))

            assertEquals(listOf<SettingsEffect>(SettingsEffect.ShowSaveFailure), effects)
            assertEquals(isOn, viewModel.state.value.nightlySwitch?.isOn)
        }
    }

    @Test
    fun `a night that is not allowed says so and the switch stays off`() {
        schedule.result = NightlyScheduleResult.NotAllowed
        val viewModel = SettingsViewModel(schedule, models)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(SettingsIntent.TurnNightlyDesigns(isOn = true))

        assertEquals(listOf<SettingsEffect>(SettingsEffect.ShowNotAllowed), effects)
        assertEquals(false, viewModel.state.value.nightlySwitch?.isOn)
    }

    @Test
    fun `each row opens its screen and Back leaves Settings`() {
        val viewModel = SettingsViewModel(schedule, models)
        val effects = effectsOf(viewModel)

        listOf(
            SettingsIntent.OpenTastes,
            SettingsIntent.OpenAppearance,
            SettingsIntent.OpenAiModels,
            SettingsIntent.GoBack,
        ).forEach(viewModel::onIntent)

        assertEquals(
            listOf(
                SettingsEffect.Navigate(TastesNavKey),
                SettingsEffect.Navigate(AppearanceNavKey),
                SettingsEffect.Navigate(AiModelsNavKey),
                SettingsEffect.GoBack,
            ),
            effects,
        )
    }

    @Test
    fun `Open phone settings sends its effect`() {
        val viewModel = SettingsViewModel(schedule, models)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(SettingsIntent.OpenPhoneSettings)

        assertEquals(listOf<SettingsEffect>(SettingsEffect.OpenPhoneSettings), effects)
    }

    private fun effectsOf(viewModel: SettingsViewModel): List<SettingsEffect> {
        val effects = mutableListOf<SettingsEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        return effects
    }
}
