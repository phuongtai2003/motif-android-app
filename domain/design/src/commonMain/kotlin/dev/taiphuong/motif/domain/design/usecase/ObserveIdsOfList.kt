package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ObserveIdsOfList(private val designs: DesignRepository, private val collections: CollectionRepository) {
    operator fun invoke(list: DesignList): Flow<List<DesignId>> = when (list) {
        is DesignList.Feed -> designs.observeFeedIds(list.type)
        is DesignList.Saved -> designs.observeSavedDesigns().map { saved -> saved.withTag(list.tag).ids() }
        is DesignList.InCollection -> collections.observeDesigns(list.id).map { it.ids() }
        DesignList.History -> designs.observeHistoryIds()
        DesignList.OnlyThisOne -> flowOf(emptyList())
    }.distinctUntilChanged()

    private fun List<Design>.withTag(tag: String?): List<Design> = filter { tag == null || tag in it.recipe.tags }

    private fun List<Design>.ids(): List<DesignId> = map { it.id }
}
