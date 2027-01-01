package dev.taiphuong.motif.feature.feed.impl.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceChips
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesInFeed
import dev.taiphuong.motif.feature.feed.impl.Res
import dev.taiphuong.motif.feature.feed.impl.feed_type_all
import dev.taiphuong.motif.feature.feed.impl.feed_type_button
import dev.taiphuong.motif.feature.feed.impl.feed_type_card
import dev.taiphuong.motif.feature.feed.impl.feed_type_chart
import dev.taiphuong.motif.feature.feed.impl.feed_type_date_picker
import dev.taiphuong.motif.feature.feed.impl.feed_type_empty_state
import dev.taiphuong.motif.feature.feed.impl.feed_type_input
import dev.taiphuong.motif.feature.feed.impl.feed_type_list
import dev.taiphuong.motif.feature.feed.impl.feed_type_loader
import dev.taiphuong.motif.feature.feed.impl.feed_type_navigation
import dev.taiphuong.motif.feature.feed.impl.feed_type_screen
import dev.taiphuong.motif.feature.feed.impl.feed_type_toggle
import dev.taiphuong.motif.feature.feed.impl.feed_type_widget
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TypeBar(
    selectedType: ComponentType?,
    onTypeSelect: (ComponentType?) -> Unit,
    modifier: Modifier = Modifier,
) {
    ChoiceChips(
        choices = listOf(null) + typesInFeed,
        selectedChoice = selectedType,
        onSelect = onTypeSelect,
        label = { type -> stringResource(type.labelResource()) },
        modifier = modifier
            .windowInsetsPadding(TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal))
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
    )
}

private fun ComponentType?.labelResource(): StringResource = when (this) {
    null -> Res.string.feed_type_all
    ComponentType.SCREEN -> Res.string.feed_type_screen
    ComponentType.WIDGET -> Res.string.feed_type_widget
    ComponentType.CARD -> Res.string.feed_type_card
    ComponentType.BUTTON -> Res.string.feed_type_button
    ComponentType.INPUT -> Res.string.feed_type_input
    ComponentType.TOGGLE -> Res.string.feed_type_toggle
    ComponentType.NAVIGATION -> Res.string.feed_type_navigation
    ComponentType.LIST -> Res.string.feed_type_list
    ComponentType.CHART -> Res.string.feed_type_chart
    ComponentType.LOADER -> Res.string.feed_type_loader
    ComponentType.DATE_PICKER -> Res.string.feed_type_date_picker
    ComponentType.EMPTY_STATE -> Res.string.feed_type_empty_state
}
