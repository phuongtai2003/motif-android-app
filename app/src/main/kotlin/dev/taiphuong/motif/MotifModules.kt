package dev.taiphuong.motif

import dev.taiphuong.motif.feature.benchmark.impl.benchmarkFeatureModule
import dev.taiphuong.motif.feature.library.impl.libraryFeatureModule
import dev.taiphuong.motif.feature.settings.impl.settingsFeatureModule
import dev.taiphuong.motif.shared.sharedModules
import org.koin.core.module.Module

internal val motifModules: List<Module> = sharedModules + listOf(
    benchmarkFeatureModule,
    libraryFeatureModule,
    settingsFeatureModule,
)
