package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class InMemoryDesignRepository @Inject constructor() : DesignRepository {
    private val designs = sampleRecipes.mapIndexed { index, recipe -> Design(DesignId(index + 1L), recipe) }

    override fun observeDesigns(): Flow<List<Design>> = flowOf(designs)

    override fun observeDesign(id: DesignId): Flow<Design?> = flowOf(designs.find { it.id == id })
}
