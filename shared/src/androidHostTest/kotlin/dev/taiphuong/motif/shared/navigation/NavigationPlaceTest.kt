package dev.taiphuong.motif.shared.navigation

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.CollectionId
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
import dev.taiphuong.motif.feature.onboarding.api.OnboardingNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import dev.taiphuong.motif.shared.pane.PaneLayout
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class NavigationPlaceTest {
    private val twoPanes = PaneLayout.TwoPanes(listPaneWidth = 400.dp)

    @Test
    fun `a narrow window that is not low has a bar`() {
        val windows = listOf(DpSize(599.dp, 480.dp), DpSize(360.dp, 800.dp))

        assertEquals(listOf(NavigationPlace.BAR, NavigationPlace.BAR), windows.map(::navigationPlace))
    }

    @Test
    fun `a wide or a low window has a rail`() {
        val windows = listOf(DpSize(600.dp, 900.dp), DpSize(412.dp, 479.dp), DpSize(915.dp, 412.dp))

        assertEquals(List(windows.size) { NavigationPlace.RAIL }, windows.map(::navigationPlace))
    }

    @Test
    fun `Feed, Create, Library, Collections, a collection, History and Practice show the navigation in both layouts`() {
        val keys = listOf(
            FeedNavKey,
            CreateNavKey,
            LibraryNavKey,
            CollectionListNavKey,
            CollectionNavKey(CollectionId(1)),
            HistoryNavKey,
            PracticeNavKey,
        )

        assertEquals(keys, keys.filter { showsNavigation(it, PaneLayout.OnePane) })
        assertEquals(keys, keys.filter { showsNavigation(it, twoPanes) })
    }

    @Test
    fun `Detail shows the navigation only with two panes`() {
        val detail = DetailNavKey(DesignId(1))

        assertFalse(showsNavigation(detail, PaneLayout.OnePane))
        assertTrue(showsNavigation(detail, twoPanes))
    }

    @Test
    fun `the reel shows the navigation only with two panes`() {
        val reel = ReelNavKey(DesignId(1), DesignList.History)

        assertFalse(showsNavigation(reel, PaneLayout.OnePane))
        assertTrue(showsNavigation(reel, twoPanes))
    }

    @Test
    fun `every other screen never shows the navigation`() {
        val keys = listOf(
            OnboardingNavKey,
            SettingsNavKey,
            AppearanceNavKey,
            AiModelsNavKey,
            ChooseModelNavKey,
            BenchmarkNavKey,
        )

        assertEquals(emptyList(), keys.filter { showsNavigation(it, PaneLayout.OnePane) })
        assertEquals(emptyList(), keys.filter { showsNavigation(it, twoPanes) })
    }

    @Test
    fun `only Practice makes room for the keyboard and only in a low window`() {
        val low = DpSize(915.dp, 412.dp)

        assertTrue(makesRoomForKeyboard(PracticeNavKey, low))
        assertFalse(makesRoomForKeyboard(PracticeNavKey, DpSize(880.dp, 600.dp)))
        assertFalse(makesRoomForKeyboard(CreateNavKey, low))
    }

    @Test
    fun `the screen below a sheet is the key under it`() {
        val detail = DetailNavKey(DesignId(1))

        assertEquals(detail, listOf(FeedNavKey, detail, AddToCollectionNavKey(DesignId(1))).screenBelowSheets())
        assertEquals(detail, listOf(FeedNavKey, detail, PromptNavKey(DesignId(1))).screenBelowSheets())
    }

    @Test
    fun `without a sheet the screen below is the top key`() {
        val detail = DetailNavKey(DesignId(1))

        assertEquals(detail, listOf(FeedNavKey, detail).screenBelowSheets())
    }
}
