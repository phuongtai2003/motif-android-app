package dev.taiphuong.motif.data.design.repository

import androidx.sqlite.throwSQLiteException
import dev.taiphuong.motif.core.database.dao.DesignDao
import dev.taiphuong.motif.core.database.entity.DesignEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.yield

private const val SQLITE_FULL = 13

internal class FakeDesignDao(rows: List<DesignEntity> = emptyList()) : DesignDao {
    private val table = MutableStateFlow(rows)
    val rows: List<DesignEntity> get() = table.value
    var insertCalls = 0
        private set
    var failsWrites = false

    override fun observeFeed(): Flow<List<DesignEntity>> =
        table.map { rows -> rows.filter { it.feedId != null } }

    override fun observeDesign(id: Long): Flow<DesignEntity?> = table.map { rows -> rows.find { it.id == id } }

    override suspend fun count(): Int {
        val size = rows.size
        yield()
        return size
    }

    override suspend fun insertAll(designs: List<DesignEntity>) {
        insertCalls++
        table.update { it + designs.mapIndexed { index, design -> design.copy(id = nextId(it) + index) } }
    }

    override fun observeSaved(): Flow<List<DesignEntity>> = table.map { rows ->
        rows.filter { it.bookmarkedAt != null }.sortedByDescending { it.bookmarkedAt }
    }

    override suspend fun design(id: Long): DesignEntity? = rows.find { it.id == id }

    override suspend fun setBookmarkedAt(id: Long, bookmarkedAt: Long?) {
        checkWritable()
        table.update { rows -> rows.map { if (it.id == id) it.copy(bookmarkedAt = bookmarkedAt) else it } }
    }

    override suspend fun insert(design: DesignEntity): Long {
        checkWritable()
        val id = nextId(rows)
        table.update { it + design.copy(id = id) }
        return id
    }

    fun checkWritable() {
        if (failsWrites) throwSQLiteException(SQLITE_FULL, "the disk is full")
    }

    private fun nextId(rows: List<DesignEntity>): Long = (rows.maxOfOrNull { it.id } ?: 0) + 1
}
