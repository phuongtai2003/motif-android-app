package dev.taiphuong.motif.feature.library.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.library.impl.addtocollection.AddToCollectionPreview
import dev.taiphuong.motif.feature.library.impl.collection.CollectionPreview
import dev.taiphuong.motif.feature.library.impl.collectionlist.CollectionListPreview
import dev.taiphuong.motif.feature.library.impl.history.HistoryPreview
import dev.taiphuong.motif.feature.library.impl.saved.LibraryPreview
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class PreviewsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the preview of Saved shows its designs without Koin`() {
        composeRule.setContent { LibraryPreview() }

        composeRule.onNodeWithText("Tidal Glass").assertIsDisplayed()
    }

    @Test
    fun `the preview of the collections shows them without Koin`() {
        composeRule.setContent { CollectionListPreview() }

        composeRule.onNodeWithText("Travel").assertIsDisplayed()
    }

    @Test
    fun `the preview of History shows its designs without Koin`() {
        composeRule.setContent { HistoryPreview() }

        composeRule.onNodeWithText("Tidal Glass").assertIsDisplayed()
    }

    @Test
    fun `the preview of a collection shows its name without Koin`() {
        composeRule.setContent { CollectionPreview() }

        composeRule.onNodeWithText("Music app").assertIsDisplayed()
    }

    @Test
    fun `the preview of Add to collection shows the collections without Koin`() {
        composeRule.setContent { AddToCollectionPreview() }

        composeRule.onNodeWithText("Calm moods").assertIsDisplayed()
    }
}
