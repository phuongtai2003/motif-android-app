package dev.taiphuong.motif.shared.pane

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.SceneStrategy
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.shared.Res
import dev.taiphuong.motif.shared.pick_a_design
import dev.taiphuong.motif.shared.your_design_appears_here

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun rememberPaneSceneStrategy(layout: PaneLayout, screenBelowSheets: NavKey): SceneStrategy<NavKey> =
    when (layout) {
        PaneLayout.OnePane -> rememberListDetailSceneStrategy(
            backNavigationBehavior = backBehavior(screenBelowSheets),
            directive = PaneScaffoldDirective.Default,
        )

        is PaneLayout.TwoPanes -> rememberListDetailSceneStrategy(
            backNavigationBehavior = backBehavior(screenBelowSheets),
            directive = twoPanesDirective(layout.listPaneWidth),
            paneExpansionState = rememberFixedListPane(layout.listPaneWidth),
        )
    }

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun backBehavior(screen: NavKey): BackNavigationBehavior =
    if (screen is DetailNavKey) {
        BackNavigationBehavior.PopLatest
    } else {
        BackNavigationBehavior.PopUntilScaffoldValueChange
    }

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun twoPanesDirective(listPaneWidth: Dp): PaneScaffoldDirective {
    val default = PaneScaffoldDirective.Default
    return PaneScaffoldDirective(
        maxHorizontalPartitions = 2,
        horizontalPartitionSpacerSize = default.horizontalPartitionSpacerSize,
        maxVerticalPartitions = default.maxVerticalPartitions,
        verticalPartitionSpacerSize = default.verticalPartitionSpacerSize,
        defaultPanePreferredWidth = listPaneWidth,
        defaultPanePreferredHeight = default.defaultPanePreferredHeight,
        excludedBounds = default.excludedBounds,
        shouldAutoFocusCurrentDestination = false,
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun rememberFixedListPane(width: Dp): PaneExpansionState = key(width) {
    rememberPaneExpansionState(
        anchors = listOf(PaneExpansionAnchor.Offset.fromStart(width)),
        initialAnchoredIndex = 0,
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun paneMetadata(key: NavKey, destination: NavKey): Map<String, Any> = when (key) {
    FeedNavKey, LibraryNavKey, is CollectionNavKey, HistoryNavKey ->
        ListDetailSceneStrategy.listPane(sceneKey = destination) { PickADesign(Res.string.pick_a_design) }

    CreateNavKey ->
        ListDetailSceneStrategy.listPane(sceneKey = destination) { PickADesign(Res.string.your_design_appears_here) }

    is DetailNavKey, is ReelNavKey -> ListDetailSceneStrategy.detailPane(sceneKey = destination)

    else -> emptyMap()
}
