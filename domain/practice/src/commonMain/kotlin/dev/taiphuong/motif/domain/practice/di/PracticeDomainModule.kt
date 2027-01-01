package dev.taiphuong.motif.domain.practice.di

import dev.taiphuong.motif.domain.practice.usecase.CheckGuess
import dev.taiphuong.motif.domain.practice.usecase.FindPracticeDesign
import dev.taiphuong.motif.domain.practice.usecase.PickPracticeDesign
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val practiceDomainModule: Module = module {
    factoryOf(::CheckGuess)
    factoryOf(::FindPracticeDesign)
    factoryOf(::PickPracticeDesign)
}
