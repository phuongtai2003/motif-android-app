package dev.taiphuong.motif.feature.benchmark.impl.di

import dev.taiphuong.motif.feature.benchmark.impl.BenchmarkViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val benchmarkFeatureModule: Module = module {
    viewModelOf(::BenchmarkViewModel)
}
