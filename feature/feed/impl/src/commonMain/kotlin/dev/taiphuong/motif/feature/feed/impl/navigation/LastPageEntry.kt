package dev.taiphuong.motif.feature.feed.impl.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.domain.generation.loadmore.DESIGNS_LEFT_FOR_NEXT_PAGE
import dev.taiphuong.motif.feature.feed.api.LastPageOfFeed
import dev.taiphuong.motif.feature.feed.impl.lastpage.LastPageContent
import dev.taiphuong.motif.feature.feed.impl.lastpage.LastPageIntent
import dev.taiphuong.motif.feature.feed.impl.lastpage.LastPageViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal class LastPageEntry : LastPageOfFeed {
    @Composable
    override fun LoadByItself(list: DesignList.Feed, designsLeft: Int, lastDesign: DesignId) {
        val viewModel = lastPageViewModel(list)
        val state by viewModel.state.collectAsStateWithLifecycle()
        val needsNextPage = state.startsNextPageByItself && designsLeft < DESIGNS_LEFT_FOR_NEXT_PAGE
        LaunchedEffect(viewModel, needsNextPage, designsLeft, lastDesign) {
            if (needsNextPage) viewModel.onIntent(LastPageIntent.NearEnd(lastDesign))
        }
    }

    @Composable
    override fun Content(list: DesignList.Feed, lastDesign: DesignId, pageActions: List<CustomAccessibilityAction>) {
        val viewModel = lastPageViewModel(list)
        val state by viewModel.state.collectAsStateWithLifecycle()
        LastPageContent(state, viewModel::onIntent, pageActions, lastDesign)
    }

    @Composable
    private fun lastPageViewModel(list: DesignList.Feed): LastPageViewModel = koinViewModel { parametersOf(list) }
}
