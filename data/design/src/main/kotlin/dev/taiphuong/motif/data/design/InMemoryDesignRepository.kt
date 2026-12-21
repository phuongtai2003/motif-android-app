package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Sample designs kept in memory until Room arrives in Milestone 2. */
internal class InMemoryDesignRepository @Inject constructor() : DesignRepository {
    private val designs = listOf(
        "Tidal Glass",
        "Slow Harbor",
        "Paper Lantern",
        "Quiet Orchard",
        "Amber Static",
        "Velvet Signal",
    ).mapIndexed { index, title -> Design(DesignId(index + 1L), title) }

    override fun observeDesigns(): Flow<List<Design>> = flowOf(designs)

    override fun observeDesign(id: DesignId): Flow<Design?> = flowOf(designs.find { it.id == id })
}
