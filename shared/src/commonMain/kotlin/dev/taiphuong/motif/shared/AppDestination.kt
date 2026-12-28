package dev.taiphuong.motif.shared

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

internal enum class AppDestination(val key: NavKey, val label: StringResource, val icon: DrawableResource) {
    FEED(FeedNavKey, Res.string.destination_feed, MotifIcons.Feed),
    LIBRARY(LibraryNavKey, Res.string.destination_library, MotifIcons.Library),
}
