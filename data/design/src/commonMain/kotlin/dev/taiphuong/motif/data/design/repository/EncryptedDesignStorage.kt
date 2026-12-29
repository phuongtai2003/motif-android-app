package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.core.database.dao.DesignDao
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.gate.DatabaseOpenResult
import dev.taiphuong.motif.data.design.mapper.toRow
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import kotlin.time.Clock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val FIRST_FEED_ID = 1L

internal class EncryptedDesignStorage(
    private val gate: DatabaseGate,
    private val designDao: DesignDao,
    private val templateRepository: TemplateRepository,
    private val currentTimeMillis: () -> Long,
) : DesignStorage {
    constructor(gate: DatabaseGate, designDao: DesignDao, templateRepository: TemplateRepository) :
        this(gate, designDao, templateRepository, { Clock.System.now().toEpochMilliseconds() })

    private val mutex = Mutex()
    private var wasOpened = false

    override suspend fun open(): DesignStorageState = mutex.withLock { openGate() }

    override suspend fun startFresh(): DesignStorageState = mutex.withLock {
        if (wasOpened) {
            DesignStorageState.Ready
        } else {
            gate.startFresh()
            openGate()
        }
    }

    private suspend fun openGate(): DesignStorageState = when (gate.open()) {
        DatabaseOpenResult.Ready -> {
            wasOpened = true
            addSamplesToEmptyTable()
            DesignStorageState.Ready
        }

        DatabaseOpenResult.Unreadable -> DesignStorageState.Unreadable
    }

    private suspend fun addSamplesToEmptyTable() {
        if (designDao.count() == 0) designDao.insertAll(sampleRows())
    }

    private suspend fun sampleRows(): List<DesignEntity> {
        val types = templateRepository.templates().associate { it.id to it.type }
        val now = currentTimeMillis()
        return sampleRecipes.mapIndexed { index, recipe ->
            recipe.toRow(types.getValue(recipe.template), DesignSource.SAMPLE, createdAt = now)
                .copy(feedId = FIRST_FEED_ID, position = index.toLong())
        }
    }
}
