package dev.taiphuong.motif.data.generation.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import okio.Path

internal fun TestScope.openDataStore(
    file: Path,
    job: Job = backgroundScope.coroutineContext.job,
): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(scope = CoroutineScope(backgroundScope.coroutineContext + job)) { file }
