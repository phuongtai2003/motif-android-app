package dev.taiphuong.motif.feature.library.impl.collection.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.BackButton
import dev.taiphuong.motif.core.designsystem.component.FittingTitle
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.library_delete
import dev.taiphuong.motif.feature.library.impl.library_more_options
import dev.taiphuong.motif.feature.library.impl.library_rename
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CollectionTopBar(name: String, onBack: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    val height = maxOf(TopAppBarDefaults.TopAppBarExpandedHeight, twoTitleLines())
    TopAppBar(
        title = { FittingTitle(name, Modifier.semantics { heading() }, maxHeight = height) },
        navigationIcon = { BackButton(onClick = onBack) },
        actions = { MoreOptions(onRename, onDelete) },
        expandedHeight = height,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
    )
}

@Composable
private fun twoTitleLines(): Dp {
    val style = MaterialTheme.typography.titleLargeEmphasized
    val fontSize = with(LocalDensity.current) { style.fontSize.toDp() }
    return fontSize * (style.lineHeight.value / style.fontSize.value) * 2
}

@Composable
private fun MoreOptions(onRename: () -> Unit, onDelete: () -> Unit) {
    var isMenuOpen by remember { mutableStateOf(false) }
    val closeAnd = { pick: () -> Unit ->
        isMenuOpen = false
        pick()
    }
    Box {
        IconButton(onClick = { isMenuOpen = true }) {
            Icon(
                painter = painterResource(MotifIcons.More),
                contentDescription = stringResource(Res.string.library_more_options),
            )
        }
        DropdownMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.library_rename)) },
                onClick = { closeAnd(onRename) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.library_delete)) },
                onClick = { closeAnd(onDelete) },
            )
        }
    }
}
