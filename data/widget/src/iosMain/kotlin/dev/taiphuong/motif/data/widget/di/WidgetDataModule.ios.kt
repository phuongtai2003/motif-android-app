package dev.taiphuong.motif.data.widget.di

import dev.taiphuong.motif.core.datastore.applicationSupportFolder
import dev.taiphuong.motif.data.widget.repository.FileHomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

private const val WIDGETS_FOLDER = "widgets"

actual val widgetDataModule: Module = module {
    single {
        FileHomeWidgetRepository(folder = { applicationSupportFolder() / WIDGETS_FOLDER })
    } bind HomeWidgetRepository::class
}
