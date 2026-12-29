package dev.taiphuong.motif.domain.generation.repository

import dev.taiphuong.motif.domain.generation.model.BenchmarkReport

interface BenchmarkRepository {
    suspend fun save(report: BenchmarkReport): SaveResult
}

sealed interface SaveResult {
    data class Saved(val path: String) : SaveResult

    data class Failed(val detail: String) : SaveResult
}
