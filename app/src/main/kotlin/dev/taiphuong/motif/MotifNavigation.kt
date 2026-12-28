package dev.taiphuong.motif

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun MotifNavigation(
    selected: AppDestination,
    isVisible: Boolean,
    onSelect: (AppDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    val place = navigationPlace(LocalWindowInfo.current.containerDpSize)
    val suiteType = if (isVisible) place.suiteType() else NavigationSuiteType.None

    NavigationSuiteScaffold(
        navigationItems = {
            AppDestination.entries.forEach { destination ->
                NavigationSuiteItem(
                    selected = destination == selected,
                    onClick = { onSelect(destination) },
                    icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                    label = { Text(stringResource(destination.label)) },
                    navigationSuiteType = suiteType,
                )
            }
        },
        navigationSuiteType = suiteType,
        content = content,
    )
}

private fun NavigationPlace.suiteType(): NavigationSuiteType = when (this) {
    NavigationPlace.BAR -> NavigationSuiteType.ShortNavigationBarCompact
    NavigationPlace.RAIL -> NavigationSuiteType.WideNavigationRailCollapsed
}
