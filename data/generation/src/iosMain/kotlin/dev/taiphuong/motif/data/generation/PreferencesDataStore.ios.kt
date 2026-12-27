package dev.taiphuong.motif.data.generation

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.CoroutineScope

internal fun createModelChoiceDataStore(device: IosDevice, scope: CoroutineScope): DataStore<Preferences> =
    createPreferencesDataStore(device, scope, fileName = "models.preferences_pb")

internal fun createRunHistoryDataStore(device: IosDevice, scope: CoroutineScope): DataStore<Preferences> =
    createPreferencesDataStore(device, scope, fileName = "run_history.preferences_pb")

private fun createPreferencesDataStore(
    device: IosDevice,
    scope: CoroutineScope,
    fileName: String,
): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    scope = scope,
    produceFile = { device.dataStoreFolder() / fileName },
)
