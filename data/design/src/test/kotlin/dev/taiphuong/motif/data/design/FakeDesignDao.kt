package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.database.DesignDao
import dev.taiphuong.motif.core.database.DesignEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.yield

internal class FakeDesignDao(rows: List<DesignEntity> = emptyList()) : DesignDao {
    private val table = MutableStateFlow(rows)
    val rows: List<DesignEntity> get() = table.value
    var insertCalls = 0
        private set

    override fun observeFeed(): Flow<List<DesignEntity>> = table

    override fun observeDesign(id: Long): Flow<DesignEntity?> = table.map { rows -> rows.find { it.id == id } }

    override suspend fun count(): Int {
        val size = rows.size
        yield()
        return size
    }

    override suspend fun insertAll(designs: List<DesignEntity>) {
        insertCalls++
        table.update { it + designs.mapIndexed { index, design -> design.copy(id = it.size + index + 1L) } }
    }
}
