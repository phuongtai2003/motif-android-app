package dev.taiphuong.motif.shared.navigation

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.shared.Res
import dev.taiphuong.motif.shared.destination_create
import dev.taiphuong.motif.shared.destination_feed
import dev.taiphuong.motif.shared.destination_library
import dev.taiphuong.motif.shared.destination_practice
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

internal enum class AppDestination(val key: NavKey, val label: StringResource, val icon: DrawableResource) {
    FEED(FeedNavKey, Res.string.destination_feed, MotifIcons.Feed),
    CREATE(CreateNavKey, Res.string.destination_create, MotifIcons.Draw),
    LIBRARY(LibraryNavKey, Res.string.destination_library, MotifIcons.Library),
    PRACTICE(PracticeNavKey, Res.string.destination_practice, MotifIcons.Interests),
}
