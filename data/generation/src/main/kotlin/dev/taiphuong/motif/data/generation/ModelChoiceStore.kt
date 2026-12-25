package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.ModelId
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val CHOICES_FILE = "models"
private val pickKey = stringPreferencesKey("picked_model")
private val answeredKey = booleanPreferencesKey("choice_answered")

@Singleton
internal class ModelChoiceStore(private val dataStore: DataStore<Preferences>) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        createPreferencesDataStore(CoroutineScope(Dispatchers.IO + SupervisorJob())) {
            context.preferencesDataStoreFile(CHOICES_FILE)
        },
    )

    val isAnswered: Flow<Boolean> = dataStore.data
        .map { it[answeredKey] ?: false }
        .catch { error -> if (error is IOException) emit(false) else throw error }

    suspend fun saveAnswer() {
        try {
            dataStore.edit { it[answeredKey] = true }
        } catch (_: IOException) {
            return
        }
    }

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

private fun MutablePreferences.replacePick(id: ModelId?) {
    if (id == null) remove(pickKey) else set(pickKey, id.value)
}
