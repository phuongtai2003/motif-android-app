package dev.taiphuong.motif.feature.library.impl.saved.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.library_tag_all
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TagChips(
    tags: List<String>,
    selectedTag: String?,
    onTagSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            TagChip(stringResource(Res.string.library_tag_all), selectedTag == null, onClick = { onTagSelect(null) })
        }
        items(tags) { tag ->
            TagChip(tag, tag == selectedTag, onClick = { onTagSelect(tag) })
        }
    }
}

@Composable
private fun TagChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        modifier = Modifier.semantics { role = Role.RadioButton },
        leadingIcon = if (isSelected) {
            { CheckIcon() }
        } else {
            null
        },
    )
}

@Composable
private fun CheckIcon() {
    Icon(
        painter = painterResource(MotifIcons.Check),
        contentDescription = null,
        modifier = Modifier.size(FilterChipDefaults.IconSize),
    )
}
