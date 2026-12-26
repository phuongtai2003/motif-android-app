package dev.taiphuong.motif

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import kotlin.test.assertEquals
import org.junit.Test

class NavigationPlaceTest {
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
    fun `only the first screen of a destination shows the navigation`() {
        val keys = listOf(
            FeedNavKey,
            LibraryNavKey,
            DetailNavKey(DesignId(1)),
            SettingsNavKey,
            AppearanceNavKey,
            AiModelsNavKey,
            ChooseModelNavKey,
            BenchmarkNavKey,
        )

        assertEquals(listOf(FeedNavKey, LibraryNavKey), keys.filter(::showsNavigation))
    }
}
