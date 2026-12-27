package dev.taiphuong.motif.shared

import dev.taiphuong.motif.data.generation.generationDataModule
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.dsl.koinApplication

internal fun readModels(): List<ModelItem> {
    val application = koinApplication { modules(generationDataModule) }
    try {
        return runBlocking { application.koin.get<ModelRepository>().models.first() }
    } finally {
        application.close()
    }
}
