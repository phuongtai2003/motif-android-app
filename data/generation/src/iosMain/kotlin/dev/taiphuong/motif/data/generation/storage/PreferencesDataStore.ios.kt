package dev.taiphuong.motif.data.generation.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.taiphuong.motif.core.datastore.createPreferencesDataStore
import dev.taiphuong.motif.data.generation.device.IosDevice
import kotlinx.coroutines.CoroutineScope

internal fun createModelChoiceDataStore(device: IosDevice, scope: CoroutineScope): DataStore<Preferences> =
    createPreferencesDataStore(device.supportFolder, "models.preferences_pb", scope)

internal fun createRunHistoryDataStore(device: IosDevice, scope: CoroutineScope): DataStore<Preferences> =
    createPreferencesDataStore(device.supportFolder, "run_history.preferences_pb", scope)
