package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.minus
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.core.ui.rememberGridStateAtLastScroll
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.component.CollectionNameDialog
import dev.taiphuong.motif.feature.library.impl.component.EmptyState
import dev.taiphuong.motif.feature.library.impl.component.LibraryScaffold
import dev.taiphuong.motif.feature.library.impl.component.LibraryView
import dev.taiphuong.motif.feature.library.impl.component.LibraryViewSwitch
import dev.taiphuong.motif.feature.library.impl.library_collections_empty
import dev.taiphuong.motif.feature.library.impl.library_collections_empty_hint
import dev.taiphuong.motif.feature.library.impl.library_design_count
import dev.taiphuong.motif.feature.library.impl.library_name_create
import dev.taiphuong.motif.feature.library.impl.library_new_collection
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val SWITCH = "switch"

private val RoomForFloatingButton = 88.dp
private val CardMinWidth = 300.dp
private val CardSpacing = 12.dp

@Composable
internal fun CollectionListScreen(
    viewModel: CollectionListViewModel,
    onNavigate: (NavKey) -> Unit,
    onShowView: (NavKey) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is CollectionListEffect.Navigate -> onNavigate(effect.key)
            is CollectionListEffect.ShowView -> onShowView(effect.key)
        }
    }
    CollectionListContent(state, onIntent = viewModel::onIntent)
}

@Composable
internal fun CollectionListContent(
    state: CollectionListUiState,
    onIntent: (CollectionListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onShowView = { key: NavKey -> onIntent(CollectionListIntent.ShowView(key)) }
    LibraryScaffold(
        modifier = modifier,
        floatingActionButton = { NewCollectionButton { onIntent(CollectionListIntent.StartNaming) } },
    ) { barPadding ->
        if (state.collections.isEmpty() && !state.isLoading) {
            Column(Modifier.padding(barPadding)) {
                LibraryViewSwitch(LibraryView.COLLECTIONS, onShowView, Modifier.padding(16.dp))
                EmptyState(
                    title = stringResource(Res.string.library_collections_empty),
                    hint = stringResource(Res.string.library_collections_empty_hint),
                    modifier = Modifier.padding(bottom = RoomForFloatingButton),
                )
            }
        } else {
            CollectionCards(
                collections = state.collections,
                onShowView = onShowView,
                onCollectionClick = { onIntent(CollectionListIntent.OpenCollection(it)) },
                barPadding = barPadding,
            )
        }
    }
    if (state.isNamingCollection) {
        CollectionNameDialog(
            title = stringResource(Res.string.library_new_collection),
            confirmLabel = stringResource(Res.string.library_name_create),
            lastResult = state.lastCreateResult,
            onConfirm = { onIntent(CollectionListIntent.Create(it)) },
            onDismiss = { onIntent(CollectionListIntent.DismissNaming) },
        )
    }
}

@Composable
private fun NewCollectionButton(onClick: () -> Unit) {
    val label = stringResource(Res.string.library_new_collection)
    ExtendedFloatingActionButton(
        text = { Text(label) },
        icon = { Icon(painterResource(MotifIcons.Add), contentDescription = label) },
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
    )
}

@Composable
private fun CollectionCards(
    collections: List<DesignCollection>,
    onShowView: (NavKey) -> Unit,
    onCollectionClick: (CollectionId) -> Unit,
    barPadding: PaddingValues,
) {
    val belowBar = PaddingValues(top = barPadding.calculateTopPadding())
    LazyVerticalGrid(
        columns = AtLeastColumns(minCellSize = CardMinWidth, minColumns = 1),
        modifier = Modifier.fillMaxSize().padding(belowBar),
        state = rememberGridStateAtLastScroll(listOf(SWITCH) + collections.map { it.id.value }),
        contentPadding = barPadding - belowBar +
            PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = RoomForFloatingButton),
        verticalArrangement = Arrangement.spacedBy(CardSpacing),
        horizontalArrangement = Arrangement.spacedBy(CardSpacing),
    ) {
        item(key = SWITCH, span = { GridItemSpan(maxLineSpan) }, contentType = SWITCH) {
            LibraryViewSwitch(LibraryView.COLLECTIONS, onShowView)
        }
        items(collections, key = { it.id.value }, contentType = { "card" }) { collection ->
            CollectionCard(collection, onClick = { onCollectionClick(collection.id) })
        }
    }
}

@Composable
private fun CollectionCard(collection: DesignCollection, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.Button },
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Sticker(StickerShape.CLOVER, MaterialTheme.colorScheme.secondaryContainer, Modifier.size(40.dp))
            NameAndCount(collection)
        }
    }
}

@Composable
private fun NameAndCount(collection: DesignCollection) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = collection.name, style = MaterialTheme.typography.titleMediumEmphasized)
        Text(
            text = pluralStringResource(
                Res.plurals.library_design_count,
                collection.designCount,
                collection.designCount.withPhoneDigits(),
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
