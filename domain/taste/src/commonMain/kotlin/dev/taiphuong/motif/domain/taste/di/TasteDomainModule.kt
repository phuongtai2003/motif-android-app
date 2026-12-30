package dev.taiphuong.motif.domain.taste.di

import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.domain.taste.usecase.MakeTasteDesigns
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val tasteDomainModule: Module = module {
    factoryOf(::AddQuickMix)
    factoryOf(::MakeTasteDesigns)
    factoryOf(::PlanFeedPage)
    factoryOf(::ReadTastes)
    factoryOf(::StartFeedAgain)
    singleOf(::ChangeTaste)
    singleOf(::OneTasteChangeAtATime)
    singleOf(::RateDesign)
}
