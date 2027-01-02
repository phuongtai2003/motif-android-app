package dev.taiphuong.motif.shared

import dev.taiphuong.motif.domain.generation.nightly.NightlyJob
import dev.taiphuong.motif.feature.widget.api.PhoneWidgets
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun startMotif(phoneWidgets: PhoneWidgets) {
    val application = startKoin {
        allowOverride(false)
        modules(sharedModules + module { single { phoneWidgets } })
    }
    application.koin.get<NightlyJob>().register()
}
