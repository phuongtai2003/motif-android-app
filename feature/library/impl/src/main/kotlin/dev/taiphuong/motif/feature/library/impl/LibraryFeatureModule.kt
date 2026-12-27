package dev.taiphuong.motif.feature.library.impl

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryFeatureModule: Module = module {
    viewModelOf(::LibraryViewModel)
    viewModelOf(::CollectionListViewModel)
    viewModelOf(::CollectionViewModel)
    viewModelOf(::AddToCollectionViewModel)
}
