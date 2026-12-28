package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState

internal val noModelInstalled = AiModelsUiState(
    isLoading = false,
    models = listOf(
        ModelItem(smallModel, ModelState.NotInstalled(), isPicked = false, isRecommended = true),
        ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
    ),
)

internal fun ComposeContentTestRule.showChooseModel(
    models: AiModelsUiState = noModelInstalled,
    isAnswered: Boolean = false,
    darkTheme: Boolean = false,
    onLeave: () -> Unit = {},
) = setContent {
    MotifTheme(darkTheme = darkTheme) {
        ChooseModelScreen(models = models, isAnswered = isAnswered, onAction = {}, onLeave = onLeave)
    }
}
