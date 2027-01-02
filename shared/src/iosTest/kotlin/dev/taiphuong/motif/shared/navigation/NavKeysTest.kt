package dev.taiphuong.motif.shared.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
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
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.api.TastesNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import dev.taiphuong.motif.feature.widget.api.DesignOfTheDayNavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.PolymorphicSerializer

class NavKeysTest {
    @Test
    fun `every screen of a back stack comes back equal through the saved state`() {
        val keys = listOf(
            FeedNavKey,
            CreateNavKey,
            DetailNavKey(DesignId(7)),
            PromptNavKey(DesignId(7)),
            ReelNavKey(DesignId(7), DesignList.Feed(type = null)),
            ReelNavKey(DesignId(7), DesignList.Feed(ComponentType.BUTTON)),
            ReelNavKey(DesignId(7), DesignList.Saved("warm")),
            ReelNavKey(DesignId(7), DesignList.InCollection(CollectionId(9))),
            ReelNavKey(DesignId(7), DesignList.History),
            ReelNavKey(DesignId(7), DesignList.OnlyThisOne),
            AddToCollectionNavKey(DesignId(8)),
            AddWidgetNavKey(DesignId(8)),
            DesignOfTheDayNavKey,
            LibraryNavKey,
            CollectionListNavKey,
            CollectionNavKey(CollectionId(9)),
            HistoryNavKey,
            PracticeNavKey,
            SettingsNavKey,
            AppearanceNavKey,
            AiModelsNavKey,
            ChooseModelNavKey,
            BenchmarkNavKey,
            OnboardingNavKey,
            ChangeTasteNavKey(TastePart.TONES),
            StartOverNavKey,
            TastesNavKey,
        )
        val serializer = NavBackStackSerializer(PolymorphicSerializer(NavKey::class))

        val saved = encodeToSavedState(serializer, NavBackStack(*keys.toTypedArray()), savedNavKeys)
        val restored = decodeFromSavedState(serializer, saved, savedNavKeys)

        assertEquals(keys, restored.toList())
    }
}
