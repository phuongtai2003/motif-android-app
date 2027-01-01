package dev.taiphuong.motif.domain.generation.di

import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.remix.RemixDesign
import dev.taiphuong.motif.domain.generation.usecase.CreateDesign
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipeBatch
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.generation.usecase.MakeNightlyDesigns
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import dev.taiphuong.motif.domain.generation.usecase.ReadDesignRequest
import dev.taiphuong.motif.domain.generation.usecase.RunModelBenchmark
import dev.taiphuong.motif.domain.generation.usecase.RunSortingBenchmark
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val generationDomainModule: Module = module {
    single { ModelSession(get(), get()) }
    single { LoadMore(get(), get()) }
    factoryOf(::ArrangeDesign)
    factoryOf(::CreateDesign)
    factoryOf(::DeleteModel)
    factoryOf(::DownloadModel)
    factoryOf(::FillFeedPage)
    factoryOf(::GenerateRecipe)
    factoryOf(::GenerateRecipeBatch)
    factory { RunModelBenchmark(get(), get(), get(), get(), get()) }
    factoryOf(::IsModelChoicePending)
    factoryOf(::MakeNightlyDesigns)
    factoryOf(::PickModel)
    factoryOf(::ReadDesignRequest)
    factoryOf(::RemixDesign)
    factory { RunSortingBenchmark(get(), get()) }
}
