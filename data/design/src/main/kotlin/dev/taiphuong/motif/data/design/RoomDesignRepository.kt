package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.database.DesignDao
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomDesignRepository @Inject constructor(private val designDao: DesignDao) : DesignRepository {
    override fun observeDesigns(): Flow<List<Design>> =
        designDao.observeFeed().map { rows -> rows.mapNotNull { it.toDesign() } }

    override fun observeDesign(id: DesignId): Flow<Design?> =
        designDao.observeDesign(id.value).map { it?.toDesign() }
}
