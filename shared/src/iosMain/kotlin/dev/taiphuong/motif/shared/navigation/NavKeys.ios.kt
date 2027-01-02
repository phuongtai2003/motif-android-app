package dev.taiphuong.motif.shared.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.onboarding.api.OnboardingNavKey
import dev.taiphuong.motif.feature.onboarding.api.StartOverNavKey
import dev.taiphuong.motif.feature.onboarding.api.TastesNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import dev.taiphuong.motif.feature.widget.api.DesignOfTheDayNavKey
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

internal val savedNavKeys = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(AddToCollectionNavKey::class)
            subclass(AddWidgetNavKey::class)
            subclass(DesignOfTheDayNavKey::class)
            subclass(AiModelsNavKey::class)
            subclass(AppearanceNavKey::class)
            subclass(BenchmarkNavKey::class)
            subclass(ChangeTasteNavKey::class)
            subclass(ChooseModelNavKey::class)
            subclass(CollectionListNavKey::class)
            subclass(CollectionNavKey::class)
            subclass(CreateNavKey::class)
            subclass(DetailNavKey::class)
            subclass(FeedNavKey::class)
            subclass(HistoryNavKey::class)
            subclass(LibraryNavKey::class)
            subclass(OnboardingNavKey::class)
            subclass(PracticeNavKey::class)
            subclass(PromptNavKey::class)
            subclass(ReelNavKey::class)
            subclass(SettingsNavKey::class)
            subclass(TastesNavKey::class)
            subclass(StartOverNavKey::class)
        }
    }
}
