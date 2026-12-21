package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Holds designs in memory. Call [setDesigns] to change what observers see. */
class FakeDesignRepository(designs: List<Design> = emptyList()) : DesignRepository {
    private val designs = MutableStateFlow(designs)

    fun setDesigns(designs: List<Design>) {
        this.designs.value = designs
    }

    override fun observeDesigns(): Flow<List<Design>> = designs

    override fun observeDesign(id: DesignId): Flow<Design?> =
        designs.map { list -> list.find { it.id == id } }
}
