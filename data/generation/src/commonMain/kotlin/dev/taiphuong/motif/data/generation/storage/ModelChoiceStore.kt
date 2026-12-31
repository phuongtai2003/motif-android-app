package dev.taiphuong.motif.data.generation.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.taiphuong.motif.core.datastore.SavedPreferences
import dev.taiphuong.motif.domain.generation.model.ModelId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import okio.IOException

private val pickKey = stringPreferencesKey("picked_model")
private val answeredKey = booleanPreferencesKey("choice_answered")

internal class ModelChoiceStore(private val dataStore: DataStore<Preferences>) {
    private val preferences = SavedPreferences(dataStore)

    val isAnswered: Flow<Boolean> = preferences.observe(ifUnreadable = false) { it[answeredKey] ?: false }

    suspend fun saveAnswer() {
        preferences.save { it[answeredKey] = true }
    }

    suspend fun readPick(): ModelId? = try {
        dataStore.data.first()[pickKey]?.let(::ModelId)
    } catch (_: IOException) {
        null
    }

    suspend fun savePick(id: ModelId?): Boolean = preferences.save { it.replacePick(id) }
}

private fun MutablePreferences.replacePick(id: ModelId?) {
    if (id == null) remove(pickKey) else set(pickKey, id.value)
}
