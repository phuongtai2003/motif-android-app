package dev.taiphuong.motif.data.generation.di

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.koinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GenerationDataModuleOnAndroidTest {
    private val koin = koinApplication {
        androidContext(RuntimeEnvironment.getApplication())
        modules(generationDataModule)
    }.koin

    @Test
    fun `the space check counts the cache of the engine`() {
        val model = smallModel.copy(sizeBytes = 1_000_000_000_000_000, cacheBytes = 1_000_000_000_000_000)

        assertTrue(koin.get<DownloadSpace>().missingBytes(model, savedBytes = 0) > model.sizeBytes + model.cacheBytes)
    }
}
