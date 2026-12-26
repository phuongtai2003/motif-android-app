package dev.taiphuong.motif.data.design

import android.database.SQLException
import dev.taiphuong.motif.core.database.DesignDao
import dev.taiphuong.motif.core.database.DesignEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.DesignSource
import dev.taiphuong.motif.domain.design.DesignWriteResult
import dev.taiphuong.motif.domain.design.Recipe
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomDesignRepository(
    private val designDao: DesignDao,
    private val currentTimeMillis: () -> Long,
) : DesignRepository {
    @Inject
    constructor(designDao: DesignDao) : this(designDao, System::currentTimeMillis)

    override fun observeDesigns(): Flow<List<Design>> =
        designDao.observeFeed().map { rows -> rows.mapNotNull { it.toDesign() } }

    override fun observeDesign(id: DesignId): Flow<Design?> =
        designDao.observeDesign(id.value).map { it?.toDesign() }

    override fun observeSavedDesigns(): Flow<List<Design>> =
        designDao.observeSaved().map { rows -> rows.mapNotNull { it.toDesign() } }

    override suspend fun save(id: DesignId): DesignWriteResult = setBookmarkedAt(id, currentTimeMillis())

    override suspend fun unsave(id: DesignId): DesignWriteResult = setBookmarkedAt(id, null)

    override suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult = failedOnSqlException {
        val parentRow = designDao.design(parent.value) ?: return DesignWriteResult.Failed
        val copyId = designDao.insert(copyRow(parentRow, recipe))
        DesignWriteResult.Written(DesignId(copyId))
    }

    private suspend fun setBookmarkedAt(id: DesignId, bookmarkedAt: Long?): DesignWriteResult = failedOnSqlException {
        designDao.setBookmarkedAt(id.value, bookmarkedAt)
        DesignWriteResult.Written(id)
    }

    private fun copyRow(parentRow: DesignEntity, recipe: Recipe): DesignEntity {
        val now = currentTimeMillis()
        return recipe.toRow(ComponentType.valueOf(parentRow.componentType), DesignSource.EDIT, createdAt = now)
            .copy(title = parentRow.title, parentId = parentRow.id, bookmarkedAt = now)
    }

    private inline fun failedOnSqlException(write: () -> DesignWriteResult): DesignWriteResult = try {
        write()
    } catch (_: SQLException) {
        DesignWriteResult.Failed
    }
}
