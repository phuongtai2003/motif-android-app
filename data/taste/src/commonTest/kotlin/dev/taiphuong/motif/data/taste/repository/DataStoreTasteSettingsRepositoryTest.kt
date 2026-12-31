package dev.taiphuong.motif.data.taste.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import okio.FileSystem

class DataStoreTasteSettingsRepositoryTest {
    private val folder = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-test-${Random.nextInt(Int.MAX_VALUE)}"
    private val file = folder / "tastes.preferences_pb"

    init {
        FileSystem.SYSTEM.createDirectories(folder, mustCreate = true)
    }

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `an empty file means Welcome and the middle and no fresh Feed`() = runTest {
        val repository = openRepository()

        assertEquals(OnboardingStep.WELCOME, repository.observeStep().first())
        assertEquals(Feel(), repository.feel())
        assertFalse(repository.wantsFreshFeed())
    }

    @Test
    fun `step and feel and wish are the same when the file is opened again`() = runTest {
        val feel = Feel(energy = 0.2f, sharpness = 0.3f, density = 0.9f)
        val firstOpening = Job()
        openRepository(firstOpening).apply {
            setStep(OnboardingStep.TONES)
            setFeel(feel)
            setWantsFreshFeed(true)
        }
        firstOpening.cancelAndJoin()

        val reopened = openRepository()

        assertEquals(OnboardingStep.TONES, reopened.observeStep().first())
        assertEquals(feel, reopened.feel())
        assertTrue(reopened.wantsFreshFeed())
    }

    @Test
    fun `the same answer in two rounds moves the slider once`() = runTest {
        val repository = openRepository()

        repository.setFeelChange(FeelChange.SHARPER_CORNERS)
        repository.setFeelChange(FeelChange.SHARPER_CORNERS)

        assertEquals(Feel(sharpness = 0.6f), repository.feel())
    }

    @Test
    fun `an answer never moves a slider above 1`() = runTest {
        val repository = openRepository()
        repository.setFeel(Feel(sharpness = 1f))

        repository.setFeelChange(FeelChange.SHARPER_CORNERS)

        assertEquals(Feel(sharpness = 1f), repository.feel())
    }

    @Test
    fun `a round without this answer takes the change back`() = runTest {
        val repository = openRepository()
        repository.setFeelChange(FeelChange.MORE_SPACE)

        repository.setFeelChange(null)

        assertEquals(Feel(), repository.feel())
    }

    @Test
    fun `a slider that is moved after an answer wins`() = runTest {
        val repository = openRepository()
        repository.setFeelChange(FeelChange.SHARPER_CORNERS)

        repository.setFeel(Feel(sharpness = 0.2f))

        assertEquals(Feel(sharpness = 0.2f), repository.feel())
    }

    @Test
    fun `a file that can't be read means Done and the middle and no fresh Feed`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)
        val repository = openRepository()

        assertEquals(OnboardingStep.DONE, repository.observeStep().first())
        assertEquals(Feel(), repository.feel())
        assertFalse(repository.wantsFreshFeed())
    }

    @Test
    fun `a step saved after a read error shows in the same flow`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)
        val repository = openRepository()
        val shownSteps = Channel<OnboardingStep>(Channel.UNLIMITED)
        backgroundScope.launch { repository.observeStep().collect(shownSteps::send) }
        assertEquals(OnboardingStep.DONE, shownSteps.receive())

        FileSystem.SYSTEM.delete(file)
        repository.setStep(OnboardingStep.TONES)

        assertEquals(OnboardingStep.TONES, shownSteps.receive())
    }

    @Test
    fun `a damaged file means Done like any file that can't be read`() = runTest {
        FileSystem.SYSTEM.write(file) { writeUtf8("this is no preferences file") }
        val repository = openRepository()

        assertEquals(OnboardingStep.DONE, repository.observeStep().first())
        assertEquals(Feel(), repository.feel())
        assertFalse(repository.wantsFreshFeed())
    }

    @Test
    fun `the watched feel follows the slider and is the middle when the file can't be read`() = runTest {
        val feel = Feel(energy = 0.2f, sharpness = 0.3f, density = 0.9f)
        val firstOpening = Job()
        val repository = openRepository(firstOpening)
        repository.setFeel(feel)
        assertEquals(feel, repository.observeFeel().first())
        firstOpening.cancelAndJoin()
        FileSystem.SYSTEM.delete(file)
        FileSystem.SYSTEM.createDirectory(file)

        assertEquals(Feel(), openRepository().observeFeel().first())
    }

    @Test
    fun `the day of the feed is the same when the file is opened again`() = runTest {
        val firstOpening = Job()
        val repository = openRepository(firstOpening)
        assertNull(repository.feedDay())
        repository.setFeedDay(LocalDate(2026, 12, 31))
        firstOpening.cancelAndJoin()

        assertEquals(LocalDate(2026, 12, 31), openRepository().feedDay())
    }

    @Test
    fun `a day of the feed that was forgotten is gone when the file is opened again`() = runTest {
        val firstOpening = Job()
        val repository = openRepository(firstOpening)
        repository.setFeedDay(LocalDate(2026, 12, 31))

        assertEquals(TasteWriteResult.Written, repository.setFeedDay(null))

        assertNull(repository.feedDay())
        firstOpening.cancelAndJoin()
        assertNull(openRepository().feedDay())
    }

    @Test
    fun `a damaged day and a file that can't be read give no day`() = runTest {
        val firstOpening = Job()
        val dataStore = openDataStore(firstOpening)
        dataStore.edit { it[stringPreferencesKey("feed_day")] = "2026-13-45" }
        assertNull(DataStoreTasteSettingsRepository(dataStore).feedDay())
        firstOpening.cancelAndJoin()
        FileSystem.SYSTEM.delete(file)
        FileSystem.SYSTEM.createDirectory(file)

        assertNull(openRepository().feedDay())
    }

    @Test
    fun `each write says whether it was stored`() = runTest {
        val writes = listOf<suspend (DataStoreTasteSettingsRepository) -> TasteWriteResult>(
            { it.setStep(OnboardingStep.DONE) },
            { it.setFeel(Feel(energy = 1f)) },
            { it.setFeelChange(FeelChange.LESS_SPACE) },
            { it.setWantsFreshFeed(true) },
            { it.setFeedDay(LocalDate(2026, 12, 31)) },
        )
        val repository = openRepository()

        assertEquals(List(5) { TasteWriteResult.Written }, writes.map { it(repository) })
        FileSystem.SYSTEM.delete(file)
        FileSystem.SYSTEM.createDirectory(file)
        assertEquals(List(5) { TasteWriteResult.Failed }, writes.map { it(repository) })
    }

    private fun TestScope.openRepository(job: Job = backgroundScope.coroutineContext.job) =
        DataStoreTasteSettingsRepository(openDataStore(job))

    private fun TestScope.openDataStore(job: Job): DataStore<Preferences> =
        PreferenceDataStoreFactory.createWithPath(
            corruptionHandler = damagedTasteFileHandler,
            scope = CoroutineScope(backgroundScope.coroutineContext + job),
            produceFile = { file },
        )
}
