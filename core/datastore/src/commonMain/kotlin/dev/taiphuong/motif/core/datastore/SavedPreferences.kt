package dev.taiphuong.motif.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.update
import okio.IOException

class SavedPreferences(private val dataStore: DataStore<Preferences>) {
    private val saveCount = MutableStateFlow(0)

    fun <Value> observe(ifUnreadable: Value, valueOf: (Preferences) -> Value): Flow<Value> = flow {
        var countBeforeRead = 0
        val values = dataStore.data
            .onStart { countBeforeRead = saveCount.value }
            .map(valueOf)
            .retryWhen { error, _ ->
                if (error !is IOException) return@retryWhen false
                emit(ifUnreadable)
                saveCount.first { it != countBeforeRead }
                true
            }
        emitAll(values)
    }

    suspend fun save(change: (MutablePreferences) -> Unit): Boolean = try {
        dataStore.edit { change(it) }
        saveCount.update { it + 1 }
        true
    } catch (_: IOException) {
        false
    }
}
