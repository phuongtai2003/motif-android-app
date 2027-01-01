package dev.taiphuong.motif.data.design.repository

import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import androidx.paging.cachedIn
import androidx.paging.testing.asSnapshot
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.data.design.mapper.toRow
import dev.taiphuong.motif.data.design.readManifests
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.VersionKind
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

private const val NOW = 1_800_000_000_000
private const val THIRTY_DAYS = 2_592_000_000

class RoomDesignRepositoryTest {
    private val firstRow = row(id = 4, title = "Tidal Glass")
    private val secondRow = row(id = 2, title = "Lemon Press")
    private val unreadableRow = row(id = 3, title = "Broken").copy(tokensJson = "{")
    private val longFeed = List(200) { row(id = it + 1L, title = "Design $it") }
    private val designDao = FakeDesignDao(listOf(firstRow, unreadableRow, secondRow))
    private val collectionDao = FakeCollectionDao(designDao)
    private var now = NOW
    private val templates = FakeTemplateRepository(readManifests())
    private val repository = RoomDesignRepository(designDao, collectionDao, templates, currentTimeMillis = { now })
    private val changedRecipe = sampleRecipes.first().copy(
        title = "Another title",
        tokens = mapOf("radius" to TokenValue.Number(8)),
    )
    private val createdRecipe = changedRecipe.copy(template = "sampler_01")

    @Test
    fun `the feed reads 40 designs first and no more without a scroll`() = runTest {
        val designDao = FakeDesignDao(longFeed)

        val designs = repositoryOf(designDao).feed(type = null).asSnapshot()

        assertEquals(longFeed.take(40).map { it.title }, designs.map { it.title })
        assertEquals(listOf(40), designDao.feedReads.map { it.size })
    }

    @Test
    fun `a scroll to the end reads each design once and in order with 20 in each step and keeps 120`() = runTest {
        val designDao = FakeDesignDao(longFeed)

        val designs = repositoryOf(designDao).feed(type = null).asSnapshot { scrollTo(longFeed.lastIndex) }

        assertEquals(listOf(40) + List(8) { 20 }, designDao.feedReads.map { it.size })
        assertEquals(longFeed.map { it.id }, designDao.feedReads.flatten())
        assertEquals(longFeed.takeLast(120).map { it.title }, designs.map { it.title })
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `a save while the grid is away after a fast scroll leaves the feed at its place`() = runTest {
        val designDao = FakeDesignDao(longFeed)
        val repository = repositoryOf(designDao)
        val feed = repository.feed(type = null).cachedIn(this)
        val grid = Grid()
        val gridOnTheScreen = launch { feed.collectLatest(grid::collectFrom) }
        advanceUntilIdle()
        grid[99]
        gridOnTheScreen.cancel()
        advanceUntilIdle()
        assertEquals(listOf(40, 20, 20, 20, 20), designDao.feedReads.map { it.size })

        repository.save(DesignId(100))
        advanceUntilIdle()
        val gridAfterTheSave = Grid()
        launch { feed.collectLatest(gridAfterTheSave::collectFrom) }
        advanceUntilIdle()

        assertEquals(true, gridAfterTheSave.peek(99)?.isSaved)
        coroutineContext.cancelChildren()
    }

    @Test
    fun `the feed leaves out only the row that can't be read and tells the number of collections`() = runTest {
        addToCollections(design = 4, collections = listOf(1, 2))

        val designs = repository.feed(type = null).asSnapshot()

        assertEquals(listOf("Tidal Glass" to 2, "Lemon Press" to 0), designs.map { it.title to it.collectionCount })
    }

    @Test
    fun `the feed of a type and its first design are only of that type`() = runTest {
        val card = row(id = 5, title = "Slow Harbor").copy(componentType = ComponentType.CARD.name)
        val repository = repositoryOf(FakeDesignDao(listOf(firstRow, card, secondRow)))

        assertEquals(listOf("Slow Harbor"), repository.feed(ComponentType.CARD).asSnapshot().map { it.title })
        assertEquals(DesignId(5), repository.observeFirstOfFeed(ComponentType.CARD).first())
        assertEquals(DesignId(4), repository.observeFirstOfFeed(type = null).first())
        assertNull(repository.observeFirstOfFeed(ComponentType.BUTTON).first())
    }

    @Test
    fun `the first design of the feed is known also when its row can't be read`() = runTest {
        val repository = repositoryOf(FakeDesignDao(listOf(unreadableRow, secondRow)))

        assertEquals(DesignId(3), repository.observeFirstOfFeed(type = null).first())
    }

    @Test
    fun `a new page comes after the ten samples with its source and the types of its templates`() = runTest {
        val samples = sampleRecipes.mapIndexed { index, recipe ->
            row(id = index + 1L, title = recipe.title).copy(position = index.toLong())
        }
        val designDao = FakeDesignDao(samples)
        val card = changedRecipe.copy(template = "music_card_03")
        val button = changedRecipe.copy(template = "cta_button_01")

        val result = repositoryOf(designDao).addToFeed(listOf(card, button), DesignSource.SHUFFLE)

        assertEquals(FeedWriteResult.Written, result)
        assertEquals(
            samples + listOf(
                card.toRow(ComponentType.CARD, DesignSource.SHUFFLE, NOW).copy(id = 11, feedId = 1, position = 10),
                button.toRow(ComponentType.BUTTON, DesignSource.SHUFFLE, NOW).copy(id = 12, feedId = 1, position = 11),
            ),
            designDao.rows,
        )
    }

    @Test
    fun `a design of the model comes at the end of the feed with its source`() = runTest {
        val designDao = FakeDesignDao(listOf(firstRow))
        val card = changedRecipe.copy(template = "music_card_03")

        repositoryOf(designDao).addToFeed(listOf(card), DesignSource.FEED)

        assertEquals(
            listOf(
                firstRow,
                card.toRow(ComponentType.CARD, DesignSource.FEED, NOW).copy(id = 5, feedId = 1, position = 1),
            ),
            designDao.rows,
        )
    }

    @Test
    fun `a new page fails and adds no row when the disk is full`() = runTest {
        designDao.failsWrites = true

        val result = repository.addToFeed(List(20) { changedRecipe }, DesignSource.SHUFFLE)

        assertEquals(FeedWriteResult.Failed, result)
        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows)
    }

    @Test
    fun `a feed that starts again holds only its new page in order and keeps every old row`() = runTest {
        val card = changedRecipe.copy(template = "music_card_03")
        val button = changedRecipe.copy(template = "cta_button_01")

        val result = repository.startFeedAgain(listOf(button, card))

        assertEquals(FeedWriteResult.Written, result)
        assertEquals(
            listOf(firstRow, unreadableRow, secondRow).map { it.copy(feedId = null, position = null) } + listOf(
                button.toRow(ComponentType.BUTTON, DesignSource.SHUFFLE, NOW).copy(id = 5, feedId = 2, position = 0),
                card.toRow(ComponentType.CARD, DesignSource.SHUFFLE, NOW).copy(id = 6, feedId = 2, position = 1),
            ),
            designDao.rows,
        )
    }

    @Test
    fun `a feed that can't start again keeps its old designs`() = runTest {
        designDao.failsWrites = true

        val result = repository.startFeedAgain(List(20) { changedRecipe })

        assertEquals(FeedWriteResult.Failed, result)
        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows)
    }

    @Test
    fun `a new day keeps the unseen designs and mixes the new ones after them`() = runTest {
        val card = changedRecipe.copy(template = "music_card_03")
        repository.markSeen(setOf(DesignId(4), DesignId(3)))

        val result = repository.startNewDay(listOf(card))

        assertEquals(FeedWriteResult.Written, result)
        assertEquals(
            listOf(
                firstRow.copy(feedId = null, position = null, seenAt = NOW),
                unreadableRow.copy(feedId = null, position = null, seenAt = NOW),
                secondRow.copy(feedId = 2),
                card.toRow(ComponentType.CARD, DesignSource.SHUFFLE, NOW).copy(id = 5, feedId = 2, position = 1),
            ),
            designDao.rows,
        )
        assertEquals(2, repository.observeFeedNumber().first())
    }

    @Test
    fun `a new day and a seen mark that the database refuses change nothing`() = runTest {
        designDao.failsWrites = true

        repository.markSeen(setOf(DesignId(4)))
        val result = repository.startNewDay(listOf(changedRecipe))

        assertEquals(FeedWriteResult.Failed, result)
        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows)
    }

    @Test
    fun `the history holds readable seen designs up to 30 days old also when the app stays open`() = runTest {
        val day = THIRTY_DAYS / 30
        val rows = listOf(
            row(id = 1, title = "29 days old").copy(createdAt = NOW - 29 * day),
            row(id = 2, title = "31 days old, saved").copy(createdAt = NOW - 31 * day, bookmarkedAt = 5),
            row(id = 3, title = "Seen last"),
            unreadableRow.copy(id = 4),
        ).map { it.copy(feedId = null, position = null, seenAt = it.id) }
        val designDao = FakeDesignDao(rows + row(id = 5, title = "Still in Feed").copy(seenAt = 9))
        val collectionDao = FakeCollectionDao(designDao)
        collectionDao.addAndSaveDesign(CollectionDesignEntity(collectionId = 1, designId = 3, addedAt = NOW))
        val repository = RoomDesignRepository(designDao, collectionDao, templates, currentTimeMillis = { now })
        repository.deleteOldDesigns()

        val history = repository.history().asSnapshot()
        assertEquals(listOf("Seen last" to 1, "29 days old" to 0), history.map { it.title to it.collectionCount })

        now += 2 * day
        assertEquals(listOf("Seen last"), repository.history().asSnapshot().map { it.title })
    }

    @Test
    fun `the unseen designs of the feed are counted without the old ones or not known`() = runTest {
        val old = row(id = 1, title = "Old").copy(createdAt = NOW - THIRTY_DAYS - 1)
        val designDao = FakeDesignDao(listOf(old, firstRow, secondRow))
        val repository = repositoryOf(designDao)
        repository.markSeen(setOf(DesignId(2)))

        assertEquals(1, repository.unseenInFeed())

        designDao.failsReads = true
        assertNull(repository.unseenInFeed())
    }

    @Test
    fun `the unseen night designs are counted up to 30 days or nothing when they can't be read`() = runTest {
        val night = firstRow.copy(source = DesignSource.DAILY.name)
        val rows = listOf(
            night,
            night.copy(id = 5, createdAt = NOW - THIRTY_DAYS - 1),
            night.copy(id = 6, seenAt = NOW),
            secondRow,
        )
        val designDao = FakeDesignDao(rows)
        val repository = repositoryOf(designDao)

        assertEquals(1, repository.unseenNightlyDesigns())

        designDao.failsReads = true
        assertNull(repository.unseenNightlyDesigns())
    }

    @Test
    fun `the newest designs are the last made of Feed and History without unreadable ones`() = runTest {
        val seenRow = secondRow.copy(id = 5, feedId = null, position = null, seenAt = NOW)
        val hiddenRow = row(id = 6, title = "Slow Harbor").copy(hiddenAt = NOW)
        val designDao =
            FakeDesignDao(listOf(hiddenRow, unreadableRow, seenRow, firstRow, row(id = 1, title = "Oldest")))

        val titles = repositoryOf(designDao).newestOfFeed(count = 4)?.map { it.title }

        assertEquals(listOf("Slow Harbor", "Lemon Press", "Tidal Glass"), titles)
    }

    @Test
    fun `the newest designs that are not hidden are those that Feed had without unreadable ones`() = runTest {
        val seenRow = secondRow.copy(id = 5, feedId = null, position = null, seenAt = NOW)
        val hiddenRow = row(id = 6, title = "Slow Harbor").copy(hiddenAt = NOW)
        val neverInFeed = row(id = 7, title = "Saved copy").copy(feedId = null, position = null, bookmarkedAt = NOW)
        val oldest = row(id = 1, title = "Oldest")
        val designDao = FakeDesignDao(listOf(neverInFeed, hiddenRow, unreadableRow, seenRow, firstRow, oldest))
        val repository = repositoryOf(designDao)

        assertEquals(listOf("Lemon Press", "Tidal Glass"), repository.newestNotHidden(count = 3)?.map { it.title })

        designDao.failsReads = true
        assertNull(repository.newestNotHidden(count = 3))
    }

    @Test
    fun `a quick mix fails and writes nothing when the newest designs can't be read`() = runTest {
        designDao.failsReads = true
        val readTastes = ReadTastes(FakeTasteRepository(), FakeTasteSettingsRepository())

        val result = AddQuickMix(repository, PlanFeedPage(repository, templates, readTastes))(type = null)

        assertEquals(FeedWriteResult.Failed, result)
        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows)
    }

    @Test
    fun `a design is found by its id`() = runTest {
        assertEquals("Lemon Press", repository.observeDesign(DesignId(2)).first()?.title)
    }

    @Test
    fun `an unknown id gives no design`() = runTest {
        assertNull(repository.observeDesign(DesignId(99)).first())
    }

    @Test
    fun `a row that can't be read gives no design`() = runTest {
        assertNull(repository.observeDesign(DesignId(3)).first())
    }

    @Test
    fun `one read gives the design with its save mark`() = runTest {
        repository.save(DesignId(4))

        assertEquals(listOf(true, false), listOf(4L, 2L).map { repository.design(DesignId(it))?.isSaved })
        assertEquals("Lemon Press", repository.design(DesignId(2))?.title)
    }

    @Test
    fun `one read gives no design for an unknown id and a damaged row and a failed read`() = runTest {
        assertNull(repository.design(DesignId(99)))
        assertNull(repository.design(DesignId(3)))

        designDao.failsReads = true

        assertNull(repository.design(DesignId(4)))
    }

    @Test
    fun `a saved design has the time of the save in its row and reads as saved`() = runTest {
        val result = repository.save(DesignId(4))

        assertEquals(DesignWriteResult.Written(DesignId(4)), result)
        assertEquals(listOf(firstRow.copy(bookmarkedAt = NOW), unreadableRow, secondRow), designDao.rows)
        assertEquals(true, repository.observeDesign(DesignId(4)).first()?.isSaved)
    }

    @Test
    fun `a design that is no longer saved has no time in its row and reads as not saved`() = runTest {
        designDao.setBookmarkedAt(id = 4, bookmarkedAt = NOW)

        val result = repository.unsave(DesignId(4))

        assertEquals(DesignWriteResult.Written(DesignId(4)), result)
        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows)
        assertEquals(false, repository.observeDesign(DesignId(4)).first()?.isSaved)
    }

    @Test
    fun `a hidden design leaves the feed and comes back with the same feed and position`() = runTest {
        val hidden = repository.hide(DesignId(4))

        assertEquals(DesignWriteResult.Written(DesignId(4)), hidden)
        assertEquals(listOf(firstRow.copy(hiddenAt = NOW), unreadableRow, secondRow), designDao.rows)
        assertEquals(listOf("Lemon Press"), repository.feed(type = null).asSnapshot().map { it.title })

        val shown = repository.show(DesignId(4))

        assertEquals(DesignWriteResult.Written(DesignId(4)), shown)
        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows)
        assertEquals(listOf("Tidal Glass", "Lemon Press"), repository.feed(type = null).asSnapshot().map { it.title })
    }

    @Test
    fun `every list and the design itself answer in how many collections the design is`() = runTest {
        addToCollections(design = 4, collections = listOf(1, 2))
        assertEquals(listOf(2, 2, 2), collectionCountsOf(DesignId(4)))

        collectionDao.removeDesign(collectionId = 1, designId = 4)

        assertEquals(listOf(1, 1, 1), collectionCountsOf(DesignId(4)))
        assertEquals(0, repository.observeDesign(DesignId(2)).first()?.collectionCount)
    }

    @Test
    fun `a design that is no longer saved is in no collection`() = runTest {
        addToCollections(design = 4, collections = listOf(1, 2))

        repository.unsave(DesignId(4))

        val design = repository.observeDesign(DesignId(4)).first()
        assertEquals(false, design?.isSaved)
        assertEquals(0, design?.collectionCount)
    }

    @Test
    fun `a design stays saved and in its collections when the database refuses the write`() = runTest {
        addToCollections(design = 4, collections = listOf(1, 2))
        designDao.failsWrites = true

        val result = repository.unsave(DesignId(4))

        val design = repository.observeDesign(DesignId(4)).first()
        assertEquals(DesignWriteResult.Failed, result)
        assertEquals(true, design?.isSaved)
        assertEquals(2, design?.collectionCount)
    }

    @Test
    fun `the readable saved designs come back with the last saved first`() = runTest {
        listOf(4L, 3L, 2L).forEach {
            now++
            repository.save(DesignId(it))
        }

        val titles = repository.observeSavedDesigns().first().map { it.title }

        assertEquals(listOf("Lemon Press", "Tidal Glass"), titles)
    }

    @Test
    fun `a copy is a new saved row with the given recipe and the title and the type of its parent`() = runTest {
        val result = repository.saveCopy(DesignId(4), changedRecipe)

        val copy = changedRecipe.copy(title = "Tidal Glass")
            .toRow(ComponentType.LIST, DesignSource.EDIT, createdAt = NOW)
            .copy(id = 5, parentId = 4, bookmarkedAt = NOW)
        assertEquals(DesignWriteResult.Written(DesignId(5)), result)
        assertEquals(copy, designDao.rows.last())
    }

    @Test
    fun `a copy leaves the row of its parent as it was and is not in the feed`() = runTest {
        repository.saveCopy(DesignId(4), changedRecipe)

        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows.dropLast(1))
        assertEquals(
            listOf(DesignId(4), DesignId(2)),
            repository.feed(type = null).asSnapshot().map { it.id },
        )
        assertEquals(listOf(DesignId(5)), repository.observeSavedDesigns().first().map { it.id })
    }

    @Test
    fun `a created design is a new saved row with its recipe and its text and is not in the feed`() = runTest {
        val userPrompt = " A card about my \"cat\"\nand her toys "

        val result = repository.saveCreated(createdRecipe, userPrompt)

        val created = createdRecipe.toRow(ComponentType.CARD, DesignSource.PROMPT, createdAt = NOW)
            .copy(id = 5, userPrompt = userPrompt, bookmarkedAt = NOW)
        assertEquals(DesignWriteResult.Written(DesignId(5)), result)
        assertEquals(listOf(firstRow, unreadableRow, secondRow, created), designDao.rows)
        assertEquals(listOf(DesignId(5)), repository.observeSavedDesigns().first().map { it.id })
        assertEquals(listOf(DesignId(4), DesignId(2)), repository.feed(type = null).asSnapshot().map { it.id })
    }

    @Test
    fun `arranged designs come back equal and broken blocks are left out`() = runTest {
        val designDao = FakeDesignDao(emptyList())
        val repository = repositoryOf(designDao)
        val recipes = sampleBlocks.map { it.recipe }
        repository.addToFeed(recipes, DesignSource.FEED)
        designDao.rows.first().let { row ->
            designDao.insert(row.copy(id = 0, blocksJson = "{"))
            designDao.insert(row.copy(id = 0, blocksJson = row.blocksJson?.replace("KEYS", "HOLOGRAM")))
        }

        val stored = repository.feed(type = null).asSnapshot { scrollTo(recipes.lastIndex) }

        assertEquals(recipes, stored.map { it.recipe })
        assertEquals(recipes.size + 2, designDao.rows.size)
        assertEquals(sampleBlocks.map { it.type.name }, designDao.rows.take(recipes.size).map { it.componentType })
    }

    @Test
    fun `an arranged design is stored with a readable text but a copy keeps the picked colors`() = runTest {
        val white = TokenValue.Color("#FFFFFF")
        val sample = sampleBlocks.first().recipe
        val unreadable = sample.copy(
            tokens = sample.tokens + mapOf("bg" to white, "surface" to white, "text" to white),
        )
        val designDao = FakeDesignDao(emptyList())
        val repository = repositoryOf(designDao)

        repository.addToFeed(listOf(unreadable), DesignSource.FEED)
        repository.saveCreated(unreadable, "drums")
        repository.saveCopy(DesignId(1), unreadable)

        val texts = (1L..3L).map { id -> repository.design(DesignId(id))?.recipe?.tokens?.get("text") }
        assertEquals(listOf(TokenValue.Color("#111111"), TokenValue.Color("#111111"), white), texts)
    }

    @Test
    fun `an arranged design without a text color is readable with the default one`() = runTest {
        val black = TokenValue.Color("#111111")
        val sample = sampleBlocks.first().recipe
        val designDao = FakeDesignDao(emptyList())
        val repository = repositoryOf(designDao)

        repository.saveCreated(sample.copy(tokens = mapOf("bg" to black, "surface" to black)), "drums")

        val recipe = checkNotNull(repository.design(DesignId(1))).recipe
        val shown = recipe.resolved(checkNotNull(templates.manifestOf(recipe))).tokens
        val contrast = contrastRatio((shown.getValue("text") as TokenValue.Color).hex, black.hex)
        assertTrue(contrast >= 4.5, "$contrast with $shown")
    }

    @Test
    fun `a write that the database refuses fails and changes nothing`() = runTest {
        designDao.failsWrites = true

        val results = listOf(
            repository.save(DesignId(4)),
            repository.unsave(DesignId(4)),
            repository.saveCopy(DesignId(4), changedRecipe),
            repository.saveCreated(createdRecipe, "a card about my cat"),
            repository.hide(DesignId(4)),
            repository.show(DesignId(4)),
        )

        assertEquals(List(6) { DesignWriteResult.Failed }, results)
        assertEquals(listOf(firstRow, unreadableRow, secondRow), designDao.rows)
    }

    @Test
    fun `a copy of an unknown design fails and writes nothing`() = runTest {
        assertEquals(DesignWriteResult.Failed, repository.saveCopy(DesignId(99), changedRecipe))
        assertEquals(3, designDao.rows.size)
    }

    @Test
    fun `a copy of a design with an unknown component type fails and writes nothing`() = runTest {
        val unknownTypeRow = firstRow.copy(componentType = "HOLOGRAM")
        val designDao = FakeDesignDao(listOf(unknownTypeRow))
        val repository = repositoryOf(designDao)

        val result = repository.saveCopy(DesignId(4), changedRecipe)

        assertEquals(DesignWriteResult.Failed, result)
        assertEquals(listOf(unknownTypeRow), designDao.rows)
    }

    @Test
    fun `a copy keeps the template and the tags of its recipe and the title of its parent`() = runTest {
        val shuffledRecipe = changedRecipe.copy(template = "sampler_01", tags = listOf("brutalist", "neon"))

        repository.saveCopy(DesignId(4), shuffledRecipe)

        val copy = designDao.rows.last()
        assertEquals("sampler_01", copy.templateId)
        assertEquals("""["brutalist","neon"]""", copy.tagsJson)
        assertEquals(4, copy.parentId)
        assertEquals("Tidal Glass", copy.title)
    }

    @Test
    fun `an old design is in no page and not the first design before it is deleted`() = runTest {
        val old = row(id = 1, title = "Old")
            .copy(createdAt = NOW - THIRTY_DAYS - 1, componentType = ComponentType.CARD.name)
        val limit = row(id = 5, title = "Exactly 30 days old").copy(createdAt = NOW - THIRTY_DAYS)
        val designDao = FakeDesignDao(listOf(old, limit, secondRow))
        val repository = repositoryOf(designDao)

        assertEquals(listOf(DesignId(5), DesignId(2)), repository.feed(type = null).asSnapshot().map { it.id })
        assertEquals(DesignId(5), repository.observeFirstOfFeed(type = null).first())
        assertNull(repository.observeFirstOfFeed(ComponentType.CARD).first())
        assertEquals(listOf(old, limit, secondRow), designDao.rows)

        repository.deleteOldDesigns()

        assertEquals(listOf(limit, secondRow), designDao.rows)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `an old design that is no longer saved stays in the feed until the next start`() = runTest {
        val oldAndSaved = row(id = 1, title = "Old").copy(createdAt = NOW - THIRTY_DAYS - 1, bookmarkedAt = 5)
        val designDao = FakeDesignDao(listOf(oldAndSaved, secondRow))
        val repository = repositoryOf(designDao)
        val grid = Grid()
        val firstDesigns = mutableListOf<DesignId?>()
        launch { repository.feed(type = null).collectLatest(grid::collectFrom) }
        launch { repository.observeFirstOfFeed(type = null).collect(firstDesigns::add) }
        advanceUntilIdle()

        repository.deleteOldDesigns()
        repository.unsave(DesignId(1))
        advanceUntilIdle()
        repository.deleteOldDesigns()
        advanceUntilIdle()

        assertEquals(listOf(DesignId(1), DesignId(2)), grid.snapshot().items.map { it.id })
        assertEquals(setOf<DesignId?>(DesignId(1)), firstDesigns.toSet())
        val repositoryOfNextStart = repositoryOf(designDao)
        assertEquals(listOf(DesignId(2)), repositoryOfNextStart.feed(type = null).asSnapshot().map { it.id })
        assertEquals(DesignId(2), repositoryOfNextStart.observeFirstOfFeed(type = null).first())
        coroutineContext.cancelChildren()
    }

    @Test
    fun `a delete that the database refuses deletes nothing and the feed still leaves old designs out`() = runTest {
        val old = row(id = 1, title = "Old").copy(createdAt = NOW - THIRTY_DAYS - 1)
        val designDao = FakeDesignDao(listOf(old, secondRow))
        val repository = repositoryOf(designDao)
        designDao.failsWrites = true

        repository.deleteOldDesigns()

        assertEquals(listOf(old, secondRow), designDao.rows)
        assertEquals(listOf(DesignId(2)), repository.feed(type = null).asSnapshot().map { it.id })
        assertEquals(DesignId(2), repository.observeFirstOfFeed(type = null).first())
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `the ids of Feed and History follow their pages and change only when an id does`() = runTest {
        val day = THIRTY_DAYS / 30
        val card = row(id = 5, title = "Slow Harbor").copy(componentType = ComponentType.CARD.name)
        val old = row(id = 6, title = "Old").copy(createdAt = NOW - 31 * day)
        val seen = row(id = 7, title = "Seen").copy(feedId = null, position = null, seenAt = 1)
        val seenAndOld = seen.copy(id = 8, createdAt = NOW - 31 * day, bookmarkedAt = 5)
        val repository = repositoryOf(FakeDesignDao(listOf(firstRow, card, old, secondRow, seen, seenAndOld)))
        val feedIds = mutableListOf<List<Long>>()
        val historyIds = mutableListOf<List<Long>>()
        assertEquals(listOf(DesignId(5)), repository.observeFeedIds(ComponentType.CARD).first())
        launch { repository.observeFeedIds(type = null).collect { ids -> feedIds += ids.map { it.value } } }
        advanceUntilIdle()
        assertEquals(repository.feed(type = null).asSnapshot().map { it.id.value }, feedIds.single())

        repository.deleteOldDesigns()
        launch { repository.observeHistoryIds().collect { ids -> historyIds += ids.map { it.value } } }
        advanceUntilIdle()
        assertEquals(repository.history().asSnapshot().map { it.id.value }, historyIds.single())
        repository.save(DesignId(4))
        advanceUntilIdle()
        repository.hide(DesignId(5))
        advanceUntilIdle()

        assertEquals(listOf(listOf<Long>(4, 5, 2), listOf<Long>(4, 2)), feedIds)
        assertEquals(listOf(listOf<Long>(7)), historyIds)
        coroutineContext.cancelChildren()
    }

    @Test
    fun `a remix and a remix of it are versions of the same first design also in a new repository`() = runTest {
        val remix = addRemix(of = DesignId(4), wish = "calmer")
        val second = addRemix(of = remix, wish = "like the sea")
        val expected = listOf(
            DesignId(4) to VersionKind.First,
            remix to VersionKind.Remix("calmer"),
            second to VersionKind.Remix("like the sea"),
        )

        assertEquals(listOf<Long?>(4, 4), designDao.rows.takeLast(2).map { it.parentId })
        listOf(repository, repositoryOf(designDao)).forEach { repository ->
            listOf(DesignId(4), remix, second).forEach { id ->
                assertEquals(expected, repository.observeVersions(id).first().map { it.design.id to it.kind })
            }
        }
        assertEquals(listOf(DesignId(2)), repository.observeVersions(DesignId(2)).first().map { it.design.id })
    }

    @Test
    fun `a remix keeps its recipe and the title of its parent and a copy of it starts its own row`() = runTest {
        val remix = addRemix(of = DesignId(4), wish = "calmer")
        val copy = assertIs<DesignWriteResult.Written>(repository.saveCopy(remix, changedRecipe)).id

        assertEquals(changedRecipe.copy(title = "Tidal Glass"), repository.design(remix)?.recipe)
        assertEquals(listOf(copy to VersionKind.First), versionsOf(copy))
        assertEquals(listOf(DesignId(4), remix), versionsOf(remix).map { it.first })
    }

    @Test
    fun `a remix is in no list until it is saved and then only in Library`() = runTest {
        val feedBefore = repository.feed(type = null).asSnapshot()
        val remix = addRemix(of = DesignId(4), wish = "calmer", changedByHand = changedRecipe)

        assertEquals(emptyList(), repository.observeSavedDesigns().first())
        repository.save(remix)

        assertEquals(listOf(remix), repository.observeSavedDesigns().first().map { it.id })
        assertEquals(feedBefore, repository.feed(type = null).asSnapshot())
        assertEquals(emptyList(), repository.history().asSnapshot())
        assertEquals(emptyList(), repository.observeHistoryIds().first())
    }

    @Test
    fun `changes by hand are stored before the remix or both are not when the database refuses`() = runTest {
        val byHand = changedRecipe.copy(tokens = mapOf("radius" to TokenValue.Number(30)))
        val remix = addRemix(of = DesignId(4), wish = "calmer", changedByHand = byHand)
        val rowsBefore = designDao.rows
        designDao.failsWrites = true

        val refused = repository.addRemix(remix, changedRecipe, "bolder", byHand)

        assertEquals(DesignWriteResult.Failed, refused)
        assertEquals(rowsBefore, designDao.rows)
        val versions = repository.observeVersions(remix).first()
        assertEquals(
            listOf(VersionKind.First, VersionKind.ByHand, VersionKind.Remix("calmer")),
            versions.map { it.kind },
        )
        assertEquals(byHand.tokens, versions[1].design.recipe.tokens)
        assertEquals(remix, versions.last().design.id)
    }

    @Test
    fun `after 30 days an unsaved remix is gone and a saved one stays with its first version`() = runTest {
        val unsaved = addRemix(of = DesignId(4), wish = "calmer")
        val saved = addRemix(of = unsaved, wish = "bolder")
        repository.save(saved)
        now = NOW + THIRTY_DAYS + 1

        RoomDesignRepository(designDao, collectionDao, templates, currentTimeMillis = { now }).deleteOldDesigns()

        assertEquals(listOf(DesignId(4), saved), versionsOf(saved).map { it.first })
        assertNull(repository.design(unsaved))
    }

    private suspend fun addRemix(of: DesignId, wish: String, changedByHand: Recipe? = null): DesignId =
        assertIs<DesignWriteResult.Written>(repository.addRemix(of, changedRecipe, wish, changedByHand)).id

    private suspend fun versionsOf(id: DesignId): List<Pair<DesignId, VersionKind>> =
        repository.observeVersions(id).first().map { it.design.id to it.kind }

    private suspend fun addToCollections(design: Long, collections: List<Long>) = collections.forEach {
        collectionDao.addAndSaveDesign(CollectionDesignEntity(collectionId = it, designId = design, addedAt = NOW))
    }

    private suspend fun collectionCountsOf(id: DesignId): List<Int> = listOf(
        repository.feed(type = null).asSnapshot().first { it.id == id }.collectionCount,
        repository.observeSavedDesigns().first().first { it.id == id }.collectionCount,
        checkNotNull(repository.observeDesign(id).first()).collectionCount,
    )

    private fun repositoryOf(designDao: FakeDesignDao) =
        RoomDesignRepository(designDao, FakeCollectionDao(designDao), templates, currentTimeMillis = { NOW })

    private fun row(id: Long, title: String): DesignEntity = sampleRecipes.first().copy(title = title)
        .toRow(ComponentType.LIST, DesignSource.SAMPLE, createdAt = NOW)
        .copy(id = id, feedId = 1, position = 0)
}

private class Grid : PagingDataPresenter<Design>(mainContext = EmptyCoroutineContext) {
    override suspend fun presentPagingDataEvent(event: PagingDataEvent<Design>) = Unit
}
