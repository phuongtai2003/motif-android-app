package dev.taiphuong.motif.data.generation.di

import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import dev.taiphuong.motif.data.generation.DailyDropWorker
import dev.taiphuong.motif.data.generation.ModelDownloadWorker
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.nightly.NightWithFakes
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlin.test.assertIs
import kotlin.test.assertSame
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GenerationDataModuleTest {
    private val context = RuntimeEnvironment.getApplication()
    private lateinit var koin: Koin

    @Before
    fun startWorkManagerAndKoin() {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        koin = startKoin {
            androidContext(context)
            modules(generationDataModule, module { factory { NightWithFakes().makeNightlyDesigns } })
        }.koin
    }

    @After
    fun closeKoin() = stopKoin()

    @Test
    fun `the worker factory of Koin builds the download worker`() {
        val worker = TestListenableWorkerBuilder<ModelDownloadWorker>(context)
            .setWorkerFactory(KoinWorkerFactory())
            .build()

        assertIs<ModelDownloadWorker>(worker)
    }

    @Test
    fun `the worker factory of Koin builds the worker of the night`() {
        val worker = TestListenableWorkerBuilder<DailyDropWorker>(context)
            .setWorkerFactory(KoinWorkerFactory())
            .build()

        assertIs<DailyDropWorker>(worker)
    }

    @Test
    fun `the parts that keep a state are one instance`() {
        assertSame(koin.get<ModelEngine>(), koin.get<ModelEngine>())
        assertSame(koin.get<ModelRepository>(), koin.get<ModelRepository>())
        assertSame(koin.get<RunHistoryStore>(), koin.get<RunHistoryStore>())
        assertSame(koin.get<ModelChoiceStore>(), koin.get<ModelChoiceStore>())
        assertSame(koin.get<DownloadFailures>(), koin.get<DownloadFailures>())
    }
}
