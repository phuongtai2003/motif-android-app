package dev.taiphuong.motif

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey

internal enum class AppDestination(val key: NavKey, @StringRes val label: Int, @DrawableRes val icon: Int) {
    FEED(FeedNavKey, R.string.destination_feed, MotifIcons.Feed),
    LIBRARY(LibraryNavKey, R.string.destination_library, MotifIcons.Library),
}
