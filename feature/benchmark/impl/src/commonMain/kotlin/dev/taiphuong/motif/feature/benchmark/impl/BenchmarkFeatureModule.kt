package dev.taiphuong.motif.feature.benchmark.impl

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val benchmarkFeatureModule: Module = module {
    viewModelOf(::BenchmarkViewModel)
}
