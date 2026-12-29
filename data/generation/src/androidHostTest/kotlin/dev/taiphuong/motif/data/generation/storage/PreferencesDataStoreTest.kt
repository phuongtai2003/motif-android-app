package dev.taiphuong.motif.data.generation.storage

import android.content.Context
import dev.taiphuong.motif.data.generation.di.generationDataModule
import dev.taiphuong.motif.domain.generation.model.ModelId
import java.io.File
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.koinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class PreferencesDataStoreTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val id = ModelId("Small model")
    private val koin = koinApplication {
        androidContext(context)
        modules(generationDataModule)
    }.koin

    @After
    fun closeKoin() = koin.close()

    @Test
    fun `the picked model is in the file datastore models`() = runTest {
        koin.get<ModelChoiceStore>().savePick(id)

        assertEquals(listOf("models.preferences_pb"), storedFiles())
    }

    @Test
    fun `the run history is in the file datastore run_history`() = runTest {
        koin.get<RunHistoryStore>().addRunWithoutProgress(id)

        assertEquals(listOf("run_history.preferences_pb"), storedFiles())
    }

    private fun storedFiles(): List<String> = File(context.filesDir, "datastore").list().orEmpty().toList()
}
