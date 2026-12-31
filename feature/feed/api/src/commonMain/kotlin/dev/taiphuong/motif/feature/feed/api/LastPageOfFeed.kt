package dev.taiphuong.motif.feature.feed.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.model.DesignList

interface LastPageOfFeed {
    @Composable
    fun LoadByItself(list: DesignList.Feed, designsLeft: Int)

    @Composable
    fun Content(list: DesignList.Feed, modifier: Modifier)
}
