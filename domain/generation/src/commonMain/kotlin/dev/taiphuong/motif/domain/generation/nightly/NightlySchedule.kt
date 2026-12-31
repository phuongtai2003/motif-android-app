package dev.taiphuong.motif.domain.generation.nightly

import kotlinx.coroutines.flow.Flow

interface NightlySchedule {
    fun observeIsOn(): Flow<Boolean>

    suspend fun turnOn(): NightlyScheduleResult

    suspend fun turnOff(): NightlyScheduleResult
}

sealed interface NightlyScheduleResult {
    data object Changed : NightlyScheduleResult
    data object Failed : NightlyScheduleResult
    data object NotAllowed : NightlyScheduleResult
}
