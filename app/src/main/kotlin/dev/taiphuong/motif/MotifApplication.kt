package dev.taiphuong.motif

import android.app.Application
import androidx.work.Configuration
import dev.taiphuong.motif.shared.sharedModules
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

class MotifApplication :
    Application(),
    Configuration.Provider {

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(KoinWorkerFactory())
            .build()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            allowOverride(false)
            androidContext(this@MotifApplication)
            modules(sharedModules)
        }
    }

    override fun onTerminate() {
        stopKoin()
        super.onTerminate()
    }
}
