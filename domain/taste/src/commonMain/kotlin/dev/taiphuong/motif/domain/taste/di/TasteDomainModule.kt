package dev.taiphuong.motif.domain.taste.di

import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.domain.taste.usecase.MakeTasteDesigns
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import dev.taiphuong.motif.domain.taste.usecase.StartNewDay
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val tasteDomainModule: Module = module {
    factoryOf(::AddQuickMix)
    factoryOf(::MakeTasteDesigns)
    factoryOf(::PlanFeedPage)
    factoryOf(::ReadTastes)
    factory { StartFeedAgain(get(), get(), get(), get()) }
    factory { StartNewDay(get(), get(), get(), get()) }
    singleOf(::ChangeTaste)
    singleOf(::OneTasteChangeAtATime)
    singleOf(::RateDesign)
}
