package dev.taiphuong.motif.data.generation.download

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.taiphuong.motif.domain.generation.model.ModelId
import kotlinx.coroutines.flow.first
import okio.IOException

private val activeDownloadKey = stringPreferencesKey("active_download")

internal class ActiveDownloadStore(private val dataStore: DataStore<Preferences>) {
    suspend fun remember(id: ModelId) {
        try {
            dataStore.edit { it[activeDownloadKey] = id.value }
        } catch (_: IOException) {
            return
        }
    }

    suspend fun forget(id: ModelId) {
        try {
            dataStore.edit { if (it[activeDownloadKey] == id.value) it.remove(activeDownloadKey) }
        } catch (_: IOException) {
            return
        }
    }

    suspend fun read(): ModelId? = try {
        dataStore.data.first()[activeDownloadKey]?.let(::ModelId)
    } catch (_: IOException) {
        null
    }
}
