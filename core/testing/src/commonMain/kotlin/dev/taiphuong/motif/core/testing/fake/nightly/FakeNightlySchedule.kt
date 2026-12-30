package dev.taiphuong.motif.core.testing.fake.nightly

import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeNightlySchedule(isOn: Boolean = false) : NightlySchedule {
    private val isOn = MutableStateFlow(isOn)
    var result: NightlyScheduleResult = NightlyScheduleResult.Changed

    override fun observeIsOn(): Flow<Boolean> = isOn

    override suspend fun turnOn(): NightlyScheduleResult = write(isOn = true)

    override suspend fun turnOff(): NightlyScheduleResult = write(isOn = false)

    private fun write(isOn: Boolean): NightlyScheduleResult {
        if (result == NightlyScheduleResult.Changed) this.isOn.update { isOn }
        return result
    }
}
