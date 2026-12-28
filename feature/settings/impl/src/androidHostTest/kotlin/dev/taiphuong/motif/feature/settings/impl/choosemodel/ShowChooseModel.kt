package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState

internal fun ComposeContentTestRule.showChooseModel(
    models: AiModelsUiState = noModelInstalled,
    isAnswered: Boolean = false,
    darkTheme: Boolean = false,
    onLeave: () -> Unit = {},
) = setContent { ChooseModelPicture(models, isAnswered, darkTheme, onLeave) }
