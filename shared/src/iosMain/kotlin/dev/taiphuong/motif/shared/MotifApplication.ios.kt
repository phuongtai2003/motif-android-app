package dev.taiphuong.motif.shared

import dev.taiphuong.motif.domain.generation.nightly.NightlyJob
import org.koin.core.context.startKoin

fun startMotif() {
    val application = startKoin {
        allowOverride(false)
        modules(sharedModules)
    }
    application.koin.get<NightlyJob>().register()
}
