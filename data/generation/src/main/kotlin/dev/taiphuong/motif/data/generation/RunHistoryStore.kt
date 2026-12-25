package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.ModelId
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first

private const val HISTORY_FILE = "run_history"

@Singleton
internal class RunHistoryStore(private val dataStore: DataStore<Preferences>) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        createPreferencesDataStore(CoroutineScope(Dispatchers.IO + SupervisorJob())) {
            context.preferencesDataStoreFile(HISTORY_FILE)
        },
    )

    suspend fun startJob(id: ModelId, savedBytes: Long) {
        try {
            dataStore.edit { history ->
                history.startCount(id, savedBytes)
                history[loadedBytesKey(id)] = 0
            }
        } catch (_: IOException) {
            return
        }
    }

    suspend fun keepProgress(id: ModelId, savedBytes: Long): Boolean = try {
        var madeProgress = false
        dataStore.edit { history ->
            madeProgress = savedBytes > (history[mostBytesKey(id)] ?: 0)
            if (madeProgress) history.startCount(id, savedBytes)
        }
        madeProgress
    } catch (_: IOException) {
        false
    }

    suspend fun addLoadedBytes(id: ModelId, newBytes: Long) {
        try {
            val key = loadedBytesKey(id)
            dataStore.edit { it[key] = (it[key] ?: 0) + newBytes }
        } catch (_: IOException) {
            return
        }
    }

    suspend fun loadedBytes(id: ModelId): Long = try {
        dataStore.data.first()[loadedBytesKey(id)] ?: 0
    } catch (_: IOException) {
        0
    }

    suspend fun addRunWithoutProgress(id: ModelId): Int? = try {
        val key = runsWithoutProgressKey(id)
        dataStore.edit { it[key] = (it[key] ?: 0) + 1 }[key]
    } catch (_: IOException) {
        null
    }
}

private fun MutablePreferences.startCount(id: ModelId, mostBytes: Long) {
    set(mostBytesKey(id), mostBytes)
    set(runsWithoutProgressKey(id), 0)
}

private fun mostBytesKey(id: ModelId) = longPreferencesKey("most_bytes/${id.value}")

private fun loadedBytesKey(id: ModelId) = longPreferencesKey("loaded_bytes/${id.value}")

private fun runsWithoutProgressKey(id: ModelId) = intPreferencesKey("runs_without_progress/${id.value}")
