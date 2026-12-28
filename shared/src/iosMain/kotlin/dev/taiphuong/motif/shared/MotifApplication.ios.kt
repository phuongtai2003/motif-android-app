package dev.taiphuong.motif.shared

import org.koin.core.context.startKoin

fun startMotif() {
    startKoin {
        allowOverride(false)
        modules(sharedModules)
    }
}
