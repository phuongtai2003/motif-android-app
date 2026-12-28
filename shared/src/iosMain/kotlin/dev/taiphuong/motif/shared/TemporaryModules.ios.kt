package dev.taiphuong.motif.shared

import dev.taiphuong.motif.data.design.designDataModule
import dev.taiphuong.motif.data.generation.generationDataModule
import dev.taiphuong.motif.data.settings.settingsDataModule
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.DesignStorageState
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.core.Koin
import org.koin.dsl.koinApplication

internal fun readModels(): List<ModelItem> = readWithKoin { it.get<ModelRepository>().models.first() }

internal fun countDesigns(): Int? = readWithKoin { koin ->
    when (koin.get<DesignStorage>().open()) {
        DesignStorageState.Ready -> koin.get<DesignRepository>().observeDesigns().first().size
        DesignStorageState.Unreadable -> null
    }
}

private fun <Result> readWithKoin(read: suspend (Koin) -> Result): Result {
    val application = koinApplication {
        allowOverride(false)
        modules(designDataModule, generationDataModule, settingsDataModule)
    }
    try {
        return runBlocking { read(application.koin) }
    } finally {
        application.close()
    }
}
