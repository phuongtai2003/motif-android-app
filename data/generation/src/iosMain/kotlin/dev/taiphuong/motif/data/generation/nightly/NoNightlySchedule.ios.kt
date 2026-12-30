package dev.taiphuong.motif.data.generation.nightly

import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class NoNightlySchedule : NightlySchedule {
    override val isAvailable = false

    override fun observeIsOn(): Flow<Boolean> = flowOf(false)

    override suspend fun turnOn(): NightlyScheduleResult = NightlyScheduleResult.Failed

    override suspend fun turnOff(): NightlyScheduleResult = NightlyScheduleResult.Failed
}
