package dev.taiphuong.motif.data.generation.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

internal fun createModelChoiceDataStore(context: Context): DataStore<Preferences> =
    createPreferencesDataStore(context, name = "models")

internal fun createRunHistoryDataStore(context: Context): DataStore<Preferences> =
    createPreferencesDataStore(context, name = "run_history")

internal fun createPreferencesDataStore(scope: CoroutineScope, produceFile: () -> File): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        scope = scope,
        produceFile = produceFile,
    )

private fun createPreferencesDataStore(context: Context, name: String): DataStore<Preferences> =
    createPreferencesDataStore(CoroutineScope(Dispatchers.IO + SupervisorJob())) {
        context.preferencesDataStoreFile(name)
    }
