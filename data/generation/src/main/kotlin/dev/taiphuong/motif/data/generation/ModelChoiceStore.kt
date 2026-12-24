package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.ModelId
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first

private const val CHOICES_FILE = "models"
private val pickKey = stringPreferencesKey("picked_model")

@Singleton
internal class ModelChoiceStore(private val dataStore: DataStore<Preferences>) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        createModelChoiceDataStore(CoroutineScope(Dispatchers.IO + SupervisorJob())) {
            context.preferencesDataStoreFile(CHOICES_FILE)
        },
    )

    suspend fun readPick(): ModelId? = try {
        dataStore.data.first()[pickKey]?.let(::ModelId)
    } catch (_: IOException) {
        null
    }

    suspend fun savePick(id: ModelId?): Boolean = try {
        dataStore.edit { it.replacePick(id) }
        true
    } catch (_: IOException) {
        false
    }
}

internal fun createModelChoiceDataStore(scope: CoroutineScope, produceFile: () -> File): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        scope = scope,
        produceFile = produceFile,
    )

private fun MutablePreferences.replacePick(id: ModelId?) {
    if (id == null) remove(pickKey) else set(pickKey, id.value)
}
