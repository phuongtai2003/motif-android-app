package dev.taiphuong.motif.feature.feed.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.CustomAccessibilityAction
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList

interface LastPageOfFeed {
    @Composable
    fun LoadByItself(list: DesignList.Feed, designsLeft: Int, lastDesign: DesignId)

    @Composable
    fun Content(list: DesignList.Feed, lastDesign: DesignId, pageActions: List<CustomAccessibilityAction>)
}
