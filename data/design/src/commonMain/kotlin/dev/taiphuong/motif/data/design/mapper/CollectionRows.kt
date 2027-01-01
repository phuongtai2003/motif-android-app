package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.core.database.entity.CollectionRow
import dev.taiphuong.motif.core.database.entity.DesignCollectionCount
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.VersionKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

internal fun CollectionRow.toCollection() = DesignCollection(CollectionId(id), name, designCount)

internal fun Flow<List<DesignEntity>>.toDesigns(counts: Flow<List<DesignCollectionCount>>): Flow<List<Design>> =
    map { rows -> rows.mapNotNull { it.toDesign() } }
        .combine(counts) { designs, countRows -> designs.withCollectionCounts(countRows) }

internal fun Flow<List<DesignEntity>>.toVersions(counts: Flow<List<DesignCollectionCount>>): Flow<List<DesignVersion>> =
    combine(counts) { rows, countRows ->
        val kinds = rows.associate { it.id to it.versionKind }
        rows.mapNotNull { it.toDesign() }
            .withCollectionCounts(countRows)
            .map { DesignVersion(it, kinds.getValue(it.id.value)) }
    }

private val DesignEntity.versionKind: VersionKind
    get() = if (source == DesignSource.REMIX.name) {
        userPrompt?.let(VersionKind::Remix) ?: VersionKind.ByHand
    } else {
        VersionKind.First
    }

private fun List<Design>.withCollectionCounts(countRows: List<DesignCollectionCount>): List<Design> {
    val counts = countRows.associate { it.designId to it.collectionCount }
    return map { it.copy(collectionCount = counts[it.id.value] ?: 0) }
}
