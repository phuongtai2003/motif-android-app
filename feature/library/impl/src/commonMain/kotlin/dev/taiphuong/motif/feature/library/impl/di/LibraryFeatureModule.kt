package dev.taiphuong.motif.feature.library.impl.di

import dev.taiphuong.motif.feature.library.impl.addtocollection.AddToCollectionViewModel
import dev.taiphuong.motif.feature.library.impl.collection.CollectionViewModel
import dev.taiphuong.motif.feature.library.impl.collectionlist.CollectionListViewModel
import dev.taiphuong.motif.feature.library.impl.history.HistoryViewModel
import dev.taiphuong.motif.feature.library.impl.saved.LibraryViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryFeatureModule: Module = module {
    viewModelOf(::LibraryViewModel)
    viewModelOf(::CollectionListViewModel)
    viewModelOf(::HistoryViewModel)
    viewModelOf(::CollectionViewModel)
    viewModelOf(::AddToCollectionViewModel)
}
