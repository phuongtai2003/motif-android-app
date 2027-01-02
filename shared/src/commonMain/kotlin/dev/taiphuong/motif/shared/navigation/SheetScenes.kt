package dev.taiphuong.motif.shared.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import dev.taiphuong.motif.feature.widget.api.DesignOfTheDayNavKey

private const val SHEET = "dev.taiphuong.motif.sheet"

internal class SheetSceneStrategy : SceneStrategy<NavKey> {
    override fun SceneStrategyScope<NavKey>.calculateScene(entries: List<NavEntry<NavKey>>): Scene<NavKey>? {
        val top = entries.last()
        if (SHEET !in top.metadata) return null
        return SheetScene(entry = top, overlaidEntries = entries.dropLast(1), onBack = onBack)
    }
}

internal fun sheetMetadata(key: NavKey): Map<String, Any> = if (key.isSheet()) mapOf(SHEET to true) else emptyMap()

internal fun List<NavKey>.screenBelowSheets(): NavKey = last { !it.isSheet() }

private fun NavKey.isSheet(): Boolean =
    this is AddToCollectionNavKey || this is PromptNavKey || this is AddWidgetNavKey ||
        this is DesignOfTheDayNavKey

private class SheetScene(
    private val entry: NavEntry<NavKey>,
    override val overlaidEntries: List<NavEntry<NavKey>>,
    private val onBack: () -> Unit,
) : OverlayScene<NavKey> {
    override val key: Any = entry.contentKey
    override val entries: List<NavEntry<NavKey>> = listOf(entry)
    override val previousEntries: List<NavEntry<NavKey>> = overlaidEntries
    override val content: @Composable () -> Unit = { Sheet(entry, onBack) }

    override fun equals(other: Any?): Boolean =
        other is SheetScene && entry == other.entry && overlaidEntries == other.overlaidEntries

    override fun hashCode(): Int = 31 * entry.hashCode() + overlaidEntries.hashCode()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(entry: NavEntry<NavKey>, onDismiss: () -> Unit) {
    val sceneLifecycleOwner = LocalLifecycleOwner.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        CompositionLocalProvider(LocalLifecycleOwner provides sceneLifecycleOwner) { entry.Content() }
    }
}
