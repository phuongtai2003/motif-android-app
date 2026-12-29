package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.component.CollectionNameDialog
import dev.taiphuong.motif.feature.library.impl.library_add_to_collection
import dev.taiphuong.motif.feature.library.impl.library_collections_empty
import dev.taiphuong.motif.feature.library.impl.library_design_count
import dev.taiphuong.motif.feature.library.impl.library_name_create
import dev.taiphuong.motif.feature.library.impl.library_new_collection
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val SidePadding = 24.dp
private val RowHeight = 56.dp
private val LeadingSize = 24.dp

@Composable
internal fun AddToCollectionScreen(viewModel: AddToCollectionViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AddToCollectionContent(state, onIntent = viewModel::onIntent)
}

@Composable
internal fun AddToCollectionContent(
    state: AddToCollectionUiState,
    onIntent: (AddToCollectionIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = stringResource(Res.string.library_add_to_collection),
            modifier = Modifier.padding(horizontal = SidePadding, vertical = 8.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            item { NewCollectionRow { onIntent(AddToCollectionIntent.StartNaming) } }
            if (state.collections.isEmpty() && !state.isLoading) item { NoCollections() }
            items(state.collections, key = { it.id.value }) { collection ->
                CollectionRow(
                    collection = collection,
                    holdsDesign = collection.id in state.collectionsOfDesign,
                    onChange = { onIntent(AddToCollectionIntent.SetInCollection(collection.id, it)) },
                )
            }
        }
    }
    if (state.isNamingCollection) {
        CollectionNameDialog(
            title = stringResource(Res.string.library_new_collection),
            confirmLabel = stringResource(Res.string.library_name_create),
            lastResult = state.lastCreateResult,
            onConfirm = { onIntent(AddToCollectionIntent.Create(it)) },
            onDismiss = { onIntent(AddToCollectionIntent.DismissNaming) },
        )
    }
}

@Composable
private fun NewCollectionRow(onClick: () -> Unit) {
    SheetRow(Modifier.clickable(role = Role.Button, onClick = onClick)) {
        Icon(painterResource(MotifIcons.Add), contentDescription = null, modifier = Modifier.size(LeadingSize))
        Text(stringResource(Res.string.library_new_collection))
    }
}

@Composable
private fun CollectionRow(collection: DesignCollection, holdsDesign: Boolean, onChange: (Boolean) -> Unit) {
    val designCount = pluralStringResource(
        Res.plurals.library_design_count,
        collection.designCount,
        collection.designCount.withPhoneDigits(),
    )
    SheetRow(Modifier.toggleable(value = holdsDesign, role = Role.Checkbox, onValueChange = onChange)) {
        Checkbox(checked = holdsDesign, onCheckedChange = null, modifier = Modifier.size(LeadingSize))
        Text(text = collection.name, modifier = Modifier.weight(1f))
        Text(
            text = collection.designCount.toString(),
            modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(designCount) },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SheetRow(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowHeight)
            .padding(horizontal = SidePadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun NoCollections() {
    Text(
        text = stringResource(Res.string.library_collections_empty),
        modifier = Modifier.padding(horizontal = SidePadding, vertical = 16.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}
