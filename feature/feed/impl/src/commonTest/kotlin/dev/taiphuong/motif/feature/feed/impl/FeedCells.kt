package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
internal fun List<DesignCell>.asLoadedPages(): LazyPagingItems<DesignCell> {
    val pages = remember(this) { MutableStateFlow(PagingData.from(this)) }
    return pages.collectAsLazyPagingItems()
}

internal fun cardCell(id: Long, title: String): DesignCell {
    val slots = mapOf("title" to "After Midnight", "subtitle" to "Velvet Room Sessions")
    val recipe = sampleDesign(id, title).recipe.copy(slots = slots).resolved(musicCard03)
    return DesignCell(DesignId(id), title, ComponentType.CARD, recipe, isSaved = false, collectionCount = 0)
}

internal fun DesignCell.withoutBlur(): DesignCell =
    copy(recipe = recipe.copy(tokens = recipe.tokens + ("blur" to TokenValue.Number(0))))

internal fun buttonCell(id: Long, title: String): DesignCell {
    val card = cardCell(id, title)
    val recipe = card.recipe.copy(
        template = "cta_button_01",
        slots = mapOf("label" to "Squeeze the day", "secondary" to "Not thirsty"),
        tokens = card.recipe.tokens + mapOf(
            "bg" to TokenValue.Color("#FFFBE0"),
            "surface" to TokenValue.Color("#FFF3A3"),
            "surfaceAlpha" to TokenValue.Number(100),
            "primary" to TokenValue.Color("#FFD60A"),
            "text" to TokenValue.Color("#2A2500"),
        ),
    )
    return card.copy(type = ComponentType.BUTTON, recipe = recipe)
}
