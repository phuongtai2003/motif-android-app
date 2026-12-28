package dev.taiphuong.motif

import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import org.jetbrains.compose.resources.DrawableResource

internal enum class AppDestination(val key: NavKey, @StringRes val label: Int, val icon: DrawableResource) {
    FEED(FeedNavKey, R.string.destination_feed, MotifIcons.Feed),
    LIBRARY(LibraryNavKey, R.string.destination_library, MotifIcons.Library),
}
