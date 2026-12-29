package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.domain.generation.repository.ModelItem

internal const val FIVE_CARDS_IN_VIEW = "w412dp-h1400dp-xhdpi"

internal fun ComposeContentTestRule.showAiModels(
    state: AiModelsUiState,
    darkTheme: Boolean = false,
    onIntent: (AiModelsIntent) -> Unit = {},
) = setContent { AiModelsPicture(state, darkTheme, onIntent) }

internal fun ComposeContentTestRule.showModelCards(items: List<ModelItem>, darkTheme: Boolean) =
    setContent { ModelCardsPicture(items, darkTheme) }
