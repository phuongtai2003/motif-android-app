package dev.taiphuong.motif.domain.design.di

import dev.taiphuong.motif.domain.design.usecase.CreateCollection
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.domain.design.usecase.ObserveIdsOfList
import dev.taiphuong.motif.domain.design.usecase.RenameCollection
import dev.taiphuong.motif.domain.design.usecase.ShuffleDesign
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val designDomainModule: Module = module {
    factoryOf(::ShuffleDesign)
    factoryOf(::FindOtherDesigns)
    factoryOf(::CreateCollection)
    factoryOf(::RenameCollection)
    factoryOf(::ObserveIdsOfList)
}
