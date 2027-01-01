package dev.taiphuong.motif.core.database.dao

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.testing.TestPager
import androidx.room3.Room
import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import androidx.sqlite.SQLiteException
import app.cash.turbine.test
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.entity.FeedRow
import dev.taiphuong.motif.core.database.testDriver
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private const val CARD = "CARD"
private const val BUTTON = "BUTTON"
private const val LIMIT = 1_000L

class DesignDaoTest {
    private val database = Room.inMemoryDatabaseBuilder<MotifDatabase>()
        .setDriver(testDriver())
        .build()
    private val dao = database.designDao()

    @AfterTest
    fun closeDatabase() = database.close()

    @Test
    fun `the feed holds the rows of a feed that are not hidden by feed and position`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Feed 2, position 0", feedId = 2, position = 0),
                designRow(title = "Feed 1, position 1", feedId = 1, position = 1),
                designRow(title = "Hidden", feedId = 1, position = 2, hiddenAt = 5),
                designRow(title = "Not in a feed", feedId = null, position = null),
                designRow(title = "Feed 1, position 0", feedId = 1, position = 0),
            ),
        )

        val titles = feedPages(componentType = null).flatten().map { it.design.title }

        assertEquals(listOf("Feed 1, position 0", "Feed 1, position 1", "Feed 2, position 0"), titles)
    }

    @Test
    fun `the pages of the feed hold all rows in order with 40 in the first and 20 in each other one`() = runTest {
        val titles = List(200) { "Design $it" }
        dao.insertAll(titles.mapIndexed { index, title -> designRow(title, position = index.toLong()) }.reversed())

        val pages = feedPages(componentType = null)

        assertEquals(listOf(40) + List(8) { 20 }, pages.map { it.size })
        assertEquals(titles, pages.flatten().map { it.design.title })
    }

    @Test
    fun `the feed of a type holds its rows that are not hidden each with its number of collections`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "In one collection", position = 0).ofType(CARD),
                designRow(title = "Another type", position = 1).ofType(BUTTON),
                designRow(title = "In no collection", position = 2).ofType(CARD),
                designRow(title = "Hidden", position = 3, hiddenAt = 5).ofType(CARD),
                designRow(title = "Not in a feed", feedId = null, position = null).ofType(CARD),
                designRow(title = "In two collections", position = 4).ofType(CARD),
            ),
        )
        addToNewCollections("In one collection", collectionNames = listOf("Music app"))
        addToNewCollections("In two collections", collectionNames = listOf("Travel app", "Shop"))

        val cards = feedPages(CARD).flatten().map { it.design.title to it.collectionCount }

        assertEquals(listOf("In one collection" to 1, "In no collection" to 0, "In two collections" to 2), cards)
    }

    @Test
    fun `the first of the feed is the id of its first row that is not hidden or nothing`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Second card", position = 3).ofType(CARD),
                designRow(title = "Not in a feed", feedId = null, position = null).ofType(CARD),
                designRow(title = "Hidden", position = 0, hiddenAt = 5).ofType(CARD),
                designRow(title = "First button", position = 1).ofType(BUTTON),
                designRow(title = "First card", position = 2).ofType(CARD),
            ),
        )

        val firstTitles = listOf(null, CARD, BUTTON).map { type ->
            dao.observeFirstOfFeed(type, oldestCreatedAt = 0).first()?.let { dao.design(it) }?.title
        }

        assertEquals(listOf("First button", "First card", "First button"), firstTitles)
        assertNull(dao.observeFirstOfFeed(componentType = "LIST", oldestCreatedAt = 0).first())
    }

    @Test
    fun `a new row ends the pages of the feed and is in the next ones`() = runTest {
        val pagesBefore = dao.feedPages(componentType = null, oldestCreatedAt = 0)
        val end = CompletableDeferred<Unit>()
        pagesBefore.registerInvalidatedCallback { end.complete(Unit) }
        assertEquals(emptyList(), allPagesOf(pagesBefore).flatten())

        dao.insertAll(listOf(designRow(title = "New")))
        end.await()

        assertEquals(listOf("New"), feedPages(componentType = null).flatten().map { it.design.title })
    }

    @Test
    fun `a feed that starts again holds only the new page and no old row is deleted`() = runTest {
        val oldRows = listOf(
            designRow(title = "Old", feedId = 1, position = 0),
            designRow(title = "Old, saved", feedId = 1, position = 1, bookmarkedAt = 5),
            designRow(title = "Old, hidden", feedId = 2, position = 0, hiddenAt = 5),
            designRow(title = "Copy", feedId = null, position = null, bookmarkedAt = 6),
        )
        dao.insertAll(oldRows)

        dao.startFeedAgain(pageOf("New 1", "New 2"))

        assertEquals(listOf("New 1", "New 2"), feedPages(componentType = null).flatten().map { it.design.title })
        assertEquals(
            oldRows.map { it.copy(id = 0, feedId = null, position = null) },
            (1L..4L).map { dao.design(it)!!.copy(id = 0) },
        )
    }

    @Test
    fun `an old saved design stays out of the feed when the new page is deleted`() = runTest {
        dao.insertAll(listOf(designRow(title = "Old, saved", bookmarkedAt = 5)))
        dao.startFeedAgain(pageOf("New 1", "New 2"))

        database.useWriterConnection { it.executeSQL("DELETE FROM designs WHERE title LIKE 'New%'") }

        assertEquals(emptyList(), feedPages(componentType = null).flatten())
        assertEquals(listOf("Old, saved"), dao.observeSaved().first().map { it.title })
    }

    @Test
    fun `a new page that can't be written leaves the old feed as it is`() = runTest {
        dao.insertAll(listOf(designRow(title = "Old 1", position = 0), designRow(title = "Old 2", position = 1)))
        val pageWithAUsedId = pageOf("New 1", "New 2").map { it.copy(id = 1) }

        assertFailsWith<SQLiteException> { dao.startFeedAgain(pageWithAUsedId) }

        assertEquals(listOf(Triple("Old 1", 1L, 0L), Triple("Old 2", 1L, 1L)), placesInFeed())
    }

    @Test
    fun `a page gets the next positions of the highest feed after its hidden rows too`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Feed 1", feedId = 1, position = 9),
                designRow(title = "Feed 2", feedId = 2, position = 3),
                designRow(title = "Feed 2, hidden", feedId = 2, position = 4, hiddenAt = 5),
                designRow(title = "Not in a feed", feedId = null, position = null),
            ),
        )

        dao.insertAtEndOfFeed(pageOf("New 1", "New 2"))

        assertEquals(
            listOf(
                Triple("Feed 1", 1L, 9L),
                Triple("Feed 2", 2L, 3L),
                Triple("New 1", 2L, 5L),
                Triple("New 2", 2L, 6L),
            ),
            placesInFeed(),
        )
    }

    @Test
    fun `a page in an empty feed is in feed 1 from position 0`() = runTest {
        dao.insertAll(listOf(designRow(title = "Not in a feed", feedId = null, position = null)))

        dao.insertAtEndOfFeed(pageOf("New 1", "New 2"))

        assertEquals(
            listOf(Triple("New 1", 1L, 0L), Triple("New 2", 1L, 1L)),
            placesInFeed(),
        )
    }

    @Test
    fun `a page with one row that can't be stored throws and stores none of its rows`() = runTest {
        dao.insertAll(listOf(designRow(title = "Stored")))
        val rowWithUsedId = designRow(title = "New 3").copy(id = rowOf("Stored").id)

        assertFailsWith<SQLiteException> { dao.insertAtEndOfFeed(pageOf("New 1", "New 2") + rowWithUsedId) }

        assertEquals(listOf(Triple("Stored", 1L, 0L)), placesInFeed())
        assertEquals("Stored", dao.design(rowWithUsedId.id)?.title)
    }

    @Test
    fun `the newest rows are those of the feed and the seen ones that left it with the last made first`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Oldest", position = 9),
                designRow(title = "Seen, left the feed", feedId = null, position = null, seenAt = 5),
                designRow(title = "Never in a feed", feedId = null, position = null, bookmarkedAt = 5),
                designRow(title = "Hidden", position = 1, hiddenAt = 5),
                designRow(title = "Newest", position = 0),
            ),
        )

        val titles = dao.newestOfFeed(count = 3).map { it.title }

        assertEquals(listOf("Newest", "Hidden", "Seen, left the feed"), titles)
        assertEquals(listOf("Newest", "Seen, left the feed"), dao.newestNotHidden(count = 2).map { it.title })
        assertEquals(
            listOf("Newest", "Seen, left the feed", "Oldest"),
            dao.newestNotHidden(count = 9).map { it.title },
        )
    }

    @Test
    fun `a new day takes the seen rows out and puts those of the night before the others and new ones last`() =
        runTest {
            val oldRows = listOf(
                designRow(title = "Seen", feedId = 3, position = 0, seenAt = 5),
                designRow(title = "Unseen", feedId = 3, position = 1),
                designRow(title = "Seen, saved", feedId = 3, position = 2, seenAt = 5, bookmarkedAt = 6),
                designRow(title = "Saved", feedId = 3, position = 3, bookmarkedAt = 6),
                designRow(title = "Seen, hidden", feedId = 3, position = 4, seenAt = 5, hiddenAt = 6),
                designRow(title = "Hidden", feedId = 3, position = 5, hiddenAt = 6),
                designRow(title = "Night 1", feedId = 3, position = 6).copy(source = "DAILY"),
                designRow(title = "Seen night", feedId = 3, position = 7, seenAt = 5).copy(source = "DAILY"),
                designRow(title = "Night 2", feedId = 3, position = 8).copy(source = "DAILY"),
                designRow(title = "Not in a feed", feedId = null, position = null, bookmarkedAt = 6),
            )
            dao.insertAll(oldRows)

            dao.startNewDay(pageOf("New 1", "New 2"))

            assertEquals(listOf("Night 1", "Night 2", "Unseen", "Saved", "New 1", "New 2"), titlesInFeed())
            assertEquals(List(6) { 4L }, placesInFeed().map { it.second })
            assertEquals(4, dao.observeFeedNumber().first())
            val rowsAfter = oldRows.indices.map { dao.design(it + 1L)!! }
            assertEquals(
                listOf("Seen", "Seen, saved", "Seen, hidden", "Seen night", "Not in a feed"),
                rowsAfter.filter { it.feedId == null && it.position == null }.map { it.title },
            )
            assertEquals(oldRows.map { it.withoutPlace() }, rowsAfter.map { it.withoutPlace() })
        }

    @Test
    fun `the rows of a night stay first and in their order on the day after`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Unseen", position = 0),
                designRow(title = "Night 1", position = 1).copy(source = "DAILY"),
                designRow(title = "Night 2", position = 2).copy(source = "DAILY"),
            ),
        )

        dao.startNewDay(emptyList())
        dao.startNewDay(pageOf("New"))

        assertEquals(listOf("Night 1", "Night 2", "Unseen", "New"), titlesInFeed())
    }

    @Test
    fun `a new day that can't be written changes nothing`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Seen", position = 0, seenAt = 5),
                designRow(title = "Unseen", position = 1),
                designRow(title = "Night", position = 2).copy(source = "DAILY"),
            ),
        )
        val rowsBefore = (1L..3L).map { dao.design(it) }

        assertFailsWith<SQLiteException> { dao.startNewDay(pageOf("New 1", "New 2").map { it.copy(id = 1) }) }

        assertEquals(rowsBefore, (1L..3L).map { dao.design(it) })
    }

    @Test
    fun `the feed gets the next number on a new day and after changed tastes also when all of it was seen`() = runTest {
        assertNull(dao.observeFeedNumber().first())
        dao.insertAtEndOfFeed(pageOf("First"))
        dao.setSeenAt(setOf(1), seenAt = 5)

        dao.startNewDay(pageOf("Second"))
        assertEquals(listOf(Triple("Second", 2L, 0L)), placesInFeed())

        dao.setSeenAt(setOf(2), seenAt = 6)
        dao.startFeedAgain(pageOf("Third"))
        assertEquals(listOf(Triple("Third", 3L, 0L)), placesInFeed())

        dao.insertAtEndOfFeed(pageOf("Fourth"))
        assertEquals(listOf(Triple("Third", 3L, 0L), Triple("Fourth", 3L, 1L)), placesInFeed())
    }

    @Test
    fun `the history holds the young seen rows that left the feed with the last seen first`() = runTest {
        dao.insertAll(
            listOf(
                historyRow("Seen first").copy(seenAt = 10),
                historyRow("Seen last, further up", bookmarkedAt = 5).copy(seenAt = 20),
                historyRow("Seen last, further down").copy(seenAt = 20),
                historyRow("Exactly at the limit").copy(seenAt = 5, createdAt = LIMIT),
                historyRow("Old, saved", bookmarkedAt = 5).copy(createdAt = LIMIT - 1),
                historyRow("Hidden").copy(hiddenAt = 5),
                historyRow("Not seen").copy(seenAt = null),
                historyRow("Still in the feed").copy(feedId = 1, position = 0),
            ),
        )
        val collectionId = database.collectionDao().insert(CollectionEntity(name = "Music app", createdAt = 0))
        database.collectionDao().addAndSaveDesign(CollectionDesignEntity(collectionId, designId = 2, addedAt = 0))

        val history = allPagesOf(dao.historyPages(oldestCreatedAt = LIMIT)).flatten()

        assertEquals(
            listOf(
                "Seen last, further down" to 0,
                "Seen last, further up" to 1,
                "Seen first" to 0,
                "Exactly at the limit" to 0,
            ),
            history.map { it.design.title to it.collectionCount },
        )
    }

    @Test
    fun `only rows of the feed count as unseen that are not seen or hidden or too old`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Unseen", position = 0).copy(createdAt = LIMIT),
                designRow(title = "Unseen, old and saved", position = 1, bookmarkedAt = 5),
                designRow(title = "Seen", position = 2, seenAt = 5).copy(createdAt = LIMIT),
                designRow(title = "Hidden", position = 3, hiddenAt = 5).copy(createdAt = LIMIT),
                designRow(title = "Old", position = 4).copy(createdAt = LIMIT - 1),
                designRow(title = "Not in a feed", feedId = null, position = null).copy(createdAt = LIMIT),
            ),
        )

        assertEquals(2, dao.unseenInFeed(oldestCreatedAt = LIMIT))
    }

    @Test
    fun `the unseen night designs are the rows of the night in the feed that are not seen or hidden or too old`() =
        runTest {
            val night = designRow(title = "Unseen night").copy(createdAt = LIMIT, source = "DAILY")
            dao.insertAll(
                listOf(
                    night.copy(position = 0),
                    night.copy(title = "Unseen night, old and saved", position = 1, createdAt = 0, bookmarkedAt = 5),
                    night.copy(title = "Seen night", position = 2, seenAt = 5),
                    night.copy(title = "Hidden night", position = 3, hiddenAt = 5),
                    night.copy(title = "Old night", position = 4, createdAt = LIMIT - 1),
                    night.copy(title = "Night out of the feed", feedId = null, position = null),
                    night.copy(title = "Unseen from Load more", position = 5, source = "FEED"),
                    night.copy(title = "Unseen mix", position = 6, source = "SHUFFLE"),
                ),
            )

            assertEquals(2, dao.unseenNightlyDesigns(oldestCreatedAt = LIMIT))
        }

    @Test
    fun `a design is found by its id`() = runTest {
        dao.insertAll(listOf(designRow(title = "First"), designRow(title = "Second")))
        val second = rowOf("Second")

        assertEquals(second, dao.observeDesign(second.id).first())
    }

    @Test
    fun `an unknown id gives no design`() = runTest {
        dao.insertAll(listOf(designRow(title = "First")))

        assertNull(dao.observeDesign(id = 99).first())
    }

    @Test
    fun `a row is saved from the time it gets until the time is taken away`() = runTest {
        dao.insertAll(listOf(designRow(title = "Saved"), designRow(title = "Not saved")))
        val id = rowOf("Saved").id

        dao.observeSaved().test {
            assertEquals(emptyList(), awaitItem())

            dao.setBookmarkedAt(id, bookmarkedAt = 5)
            assertEquals(listOf("Saved" to 5L), awaitItem().map { it.title to it.bookmarkedAt })

            dao.setBookmarkedAt(id, bookmarkedAt = null)
            assertEquals(emptyList(), awaitItem())
        }
    }

    @Test
    fun `a hidden row leaves the feed and is at its place again when its time is taken away`() = runTest {
        dao.insertAll(List(3) { designRow(title = "Design $it", position = it.toLong()) })
        val placesBefore = placesInFeed()
        val row = rowOf("Design 1")

        dao.setHiddenAt(row.id, hiddenAt = 5)
        assertEquals(row.copy(hiddenAt = 5), dao.design(row.id))
        assertEquals(listOf("Design 0", "Design 2"), feedPages(componentType = null).flatten().map { it.design.title })

        dao.setHiddenAt(row.id, hiddenAt = null)
        assertEquals(placesBefore, placesInFeed())
        assertEquals(3, feedPages(componentType = null).flatten().size)
    }

    @Test
    fun `the last saved row comes first and the newer row when two were saved at the same time`() = runTest {
        dao.insertAll(
            listOf(
                designRow(title = "Saved second", bookmarkedAt = 20),
                designRow(title = "Saved last", bookmarkedAt = 30),
                designRow(title = "Saved first", bookmarkedAt = 10),
                designRow(title = "Saved second, newer row", bookmarkedAt = 20),
            ),
        )

        val titles = dao.observeSaved().first().map { it.title }

        assertEquals(listOf("Saved last", "Saved second, newer row", "Saved second", "Saved first"), titles)
    }

    @Test
    fun `an insert answers the id of the new row`() = runTest {
        dao.insertAll(listOf(designRow(title = "First")))

        val id = dao.insert(designRow(title = "New"))

        assertEquals("New", dao.observeDesign(id).first()?.title)
    }

    @Test
    fun `each version of a design answers the first one and its remixes in the order of their ids`() = runTest {
        dao.insertAll(listOf(designRow(title = "First"), designRow(title = "Other")))
        val newIds = dao.insertAll(
            listOf(
                copyRow(id = 0, parentId = 1, bookmarkedAt = null).copy(source = "REMIX"),
                copyRow(id = 0, parentId = 1, bookmarkedAt = 5),
                copyRow(id = 0, parentId = 1, bookmarkedAt = null).copy(source = "REMIX", userPrompt = "calmer"),
                copyRow(id = 0, parentId = 4, bookmarkedAt = null).copy(source = "REMIX", userPrompt = "bolder"),
            ),
        )

        assertEquals(listOf<Long>(3, 4, 5, 6), newIds)
        listOf<Long>(1, 3, 5).forEach { id -> assertEquals(listOf<Long>(1, 3, 5), versionIdsOf(id)) }
        listOf<Long>(4, 6).forEach { id -> assertEquals(listOf<Long>(4, 6), versionIdsOf(id)) }
        assertEquals(listOf<Long>(2), versionIdsOf(2))
    }

    @Test
    fun `a created row keeps its text and is saved and not in the feed`() = runTest {
        val created = designRow(title = "Cat Nap", feedId = null, position = null, bookmarkedAt = 5)
            .copy(source = "PROMPT", userPrompt = " A card about my \"cat\"\nand her toys ")

        val id = dao.insert(created)

        assertEquals(created.copy(id = id), dao.design(id))
        assertEquals(listOf(created.copy(id = id)), dao.observeSaved().first())
        assertEquals(emptyList(), feedPages(componentType = null).flatten())
    }

    @Test
    fun `a row is read once by its id and an unknown id gives nothing`() = runTest {
        dao.insertAll(listOf(designRow(title = "First")))
        val first = rowOf("First")

        assertEquals(first, dao.design(first.id))
        assertNull(dao.design(id = 99))
    }

    @Test
    fun `only old rows go that are not saved and not the parent of a saved row`() = runTest {
        insertRowsOfEveryKind()
        val collectionId = database.collectionDao().insert(CollectionEntity(name = "Music app", createdAt = 0))
        listOf(6L, 7L).forEach {
            database.collectionDao().addAndSaveDesign(CollectionDesignEntity(collectionId, it, addedAt = it))
        }

        dao.deleteOld(LIMIT)

        val idsLeft = (1L..13L).filter { dao.design(it) != null }
        assertEquals(listOf<Long>(1, 2, 6, 7, 8, 11, 12), idsLeft)
        assertEquals(listOf<Long>(7, 6), database.collectionDao().observeDesigns(collectionId).first().map { it.id })
    }

    @Test
    fun `the feed leaves out the rows that go before they are deleted`() = runTest {
        insertRowsOfEveryKind()
        val pages = feedPages(componentType = null, oldestCreatedAt = LIMIT).flatten().map { it.design.id }
        val first = dao.observeFirstOfFeed(componentType = null, oldestCreatedAt = LIMIT).first()

        dao.deleteOld(LIMIT)

        assertEquals(listOf<Long>(1, 2, 6, 8), pages)
        assertEquals(1, first)
        assertEquals(pages, feedPages(componentType = null).flatten().map { it.design.id })
    }

    @Test
    fun `the ids of the feed are those of its pages for all types and for one`() = runTest {
        insertRowsOfEveryKind()
        dao.insertAll(
            listOf(
                designRow(title = "Button in feed 2", feedId = 2, position = 0).ofType(BUTTON),
                designRow(title = "Card further down", position = 11).ofType(CARD),
                designRow(title = "Card further up", position = 10).ofType(CARD),
                designRow(title = "Hidden card", position = 9, hiddenAt = 5).ofType(CARD),
            ).map { it.copy(createdAt = LIMIT) },
        )

        val ids = listOf(null, CARD, BUTTON).map { dao.observeFeedIds(it, oldestCreatedAt = LIMIT).first() }

        val idsInPages = listOf(null, CARD, BUTTON).map { type ->
            feedPages(type, oldestCreatedAt = LIMIT).flatten().map { it.design.id }
        }
        assertEquals(idsInPages, ids)
        assertEquals(listOf<Long>(16, 15), ids[1])
    }

    @Test
    fun `the ids of the history are those of its pages`() = runTest {
        dao.insertAll(
            listOf(
                historyRow("Seen first").copy(seenAt = 10),
                historyRow("Seen last, further up").copy(seenAt = 20),
                historyRow("Seen last, further down").copy(seenAt = 20),
                historyRow("Old, saved", bookmarkedAt = 5).copy(createdAt = LIMIT - 1),
                historyRow("Hidden").copy(hiddenAt = 5),
                historyRow("Not seen").copy(seenAt = null),
                historyRow("Still in the feed").copy(feedId = 1, position = 0),
            ),
        )

        val ids = dao.observeHistoryIds(oldestCreatedAt = LIMIT).first()

        assertEquals(listOf<Long>(3, 2, 1), ids)
        assertEquals(allPagesOf(dao.historyPages(oldestCreatedAt = LIMIT)).flatten().map { it.design.id }, ids)
    }

    private suspend fun versionIdsOf(id: Long): List<Long> = dao.observeVersions(id).first().map { it.id }

    private suspend fun insertRowsOfEveryKind() = dao.insertAll(
        listOf(
            designRow(title = "Old, not saved", position = 0).copy(id = 3, createdAt = LIMIT - 1, source = "SHUFFLE"),
            designRow(title = "Young", position = 1).copy(id = 1, createdAt = LIMIT + 1),
            designRow(title = "Exactly at the limit", position = 2).copy(id = 2, createdAt = LIMIT),
            designRow(title = "Old, hidden", position = 3, hiddenAt = 5).copy(id = 4),
            designRow(title = "Old sample", position = 4).copy(id = 5, source = "SAMPLE"),
            designRow(title = "Old, saved", position = 5, bookmarkedAt = 5).copy(id = 6),
            copyRow(id = 7, parentId = 8, bookmarkedAt = 5),
            designRow(title = "Old, parent of a saved copy", position = 6).copy(id = 8),
            copyRow(id = 9, parentId = 10, bookmarkedAt = null),
            designRow(title = "Old, parent of a copy that is not saved", position = 7).copy(id = 10),
            designRow(title = "Old, hidden parent of a saved copy", position = 8, hiddenAt = 5).copy(id = 11),
            copyRow(id = 12, parentId = 11, bookmarkedAt = 5).copy(createdAt = LIMIT + 1),
            designRow(title = "Old, in no feed", feedId = null, position = null).copy(id = 13),
        ),
    )

    private fun copyRow(id: Long, parentId: Long, bookmarkedAt: Long?): DesignEntity =
        designRow(title = "Old copy", feedId = null, position = null, bookmarkedAt = bookmarkedAt)
            .copy(id = id, parentId = parentId, source = "EDIT")

    private suspend fun placesInFeed(): List<Triple<String, Long?, Long?>> =
        feedPages(componentType = null).flatten().map { it.design }.map { Triple(it.title, it.feedId, it.position) }

    private suspend fun titlesInFeed(): List<String> = placesInFeed().map { it.first }

    private fun DesignEntity.withoutPlace() = copy(id = 0, feedId = null, position = null)

    private fun historyRow(title: String, bookmarkedAt: Long? = null): DesignEntity =
        designRow(title, feedId = null, position = null, bookmarkedAt = bookmarkedAt, seenAt = 30)
            .copy(createdAt = LIMIT + 1)

    private fun pageOf(vararg titles: String) = titles.map { designRow(it, feedId = null, position = null) }

    private suspend fun rowOf(title: String): DesignEntity =
        feedPages(componentType = null).flatten().map { it.design }.single { it.title == title }

    private suspend fun feedPages(componentType: String?, oldestCreatedAt: Long = 0): List<List<FeedRow>> =
        allPagesOf(dao.feedPages(componentType, oldestCreatedAt))

    private suspend fun allPagesOf(source: PagingSource<Int, FeedRow>): List<List<FeedRow>> {
        val pager = TestPager(PagingConfig(pageSize = 20, initialLoadSize = 40), source)
        pager.refresh()
        do {
            val nextPage = pager.append()
        } while (nextPage != null)
        return pager.getPages().map { it.data }
    }

    private suspend fun addToNewCollections(title: String, collectionNames: List<String>) {
        val designId = rowOf(title).id
        collectionNames.forEach { name ->
            val collectionId = database.collectionDao().insert(CollectionEntity(name = name, createdAt = 0))
            database.collectionDao().addAndSaveDesign(CollectionDesignEntity(collectionId, designId, addedAt = 0))
        }
    }

    private fun DesignEntity.ofType(componentType: String) = copy(componentType = componentType)
}
