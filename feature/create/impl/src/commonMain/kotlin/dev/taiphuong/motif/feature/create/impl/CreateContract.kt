package dev.taiphuong.motif.feature.create.impl

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.generation.engine.FailureReason

internal data class CreateUiState(
    val text: String = "",
    val hasModel: Boolean? = null,
    val request: CreateRequest? = null,
    val openTile: Wish? = null,
    val canArrange: Boolean = false,
) {
    val shownRequest: CreateRequest? get() = request?.takeIf { it.text == text }
    val needsModel: Boolean get() = hasModel == false || shownRequest?.missedModel == true
    val hasRoomForExamples: Boolean get() = text.isEmpty() && !needsModel
    val isRunning: Boolean get() = request is CreateRequest.Reading || request is CreateRequest.Making
    val canMake: Boolean get() = text.isNotBlank() && hasModel == true && !isRunning
    val canChangeTiles: Boolean get() = shownRequest?.found != null && hasModel == true && !needsModel && !isRunning
    val chooser: Wish? get() = openTile.takeIf { canChangeTiles }
    val doneRequest: CreateRequest.Done? get() = (shownRequest as? CreateRequest.Done).takeUnless { needsModel }
    val bannerMakesAgain: Boolean
        get() = chooser == null && doneRequest?.run { !isDismissed && hasSameTiles } == true

    fun textBoxMakes(isKeyboardOpen: Boolean): Boolean = hasModel == false || when (shownRequest) {
        null, is CreateRequest.Canceled -> true
        is CreateRequest.Reading, is CreateRequest.Making -> false
        is CreateRequest.Failed -> isKeyboardOpen || chooser != null
        is CreateRequest.Done -> isKeyboardOpen || !bannerMakesAgain
    }
}

internal sealed interface CreateRequest {
    val text: String
    val found: FoundWishes?

    data class Reading(override val text: String) : CreateRequest {
        override val found: FoundWishes? get() = null
    }

    data class Making(override val found: FoundWishes) : CreateRequest {
        override val text: String get() = found.text
    }

    data class Canceled(override val found: FoundWishes) : CreateRequest {
        override val text: String get() = found.text
    }

    data class Done(
        override val found: FoundWishes,
        val design: DesignCell,
        val madeFrom: DesignWishes,
        val isDismissed: Boolean = false,
    ) : CreateRequest {
        val hasSameTiles: Boolean get() = found.wishes == madeFrom
        override val text: String get() = found.text
    }

    data class Failed(
        override val text: String,
        override val found: FoundWishes?,
        val problem: CreateProblem,
    ) : CreateRequest
}

internal val CreateRequest.missedModel: Boolean
    get() = this is CreateRequest.Failed && problem == CreateProblem.Model(FailureReason.MODEL_MISSING)

internal val CreateRequest.missedTemplate: Boolean
    get() = this is CreateRequest.Failed && problem is CreateProblem.NoTemplate

internal val CreateRequest.missedWidgetKind: Boolean
    get() = this is CreateRequest.Failed && problem == CreateProblem.NoWidgetKind

internal sealed interface CreateProblem {
    data class Model(val reason: FailureReason) : CreateProblem
    data class NoTemplate(val component: ComponentType) : CreateProblem
    data object NoWidgetKind : CreateProblem
    data object NotStored : CreateProblem
}

internal sealed interface CreateIntent {
    data class ChangeText(val text: String) : CreateIntent
    data class OpenChooser(val wish: Wish) : CreateIntent
    data object CloseChooser : CreateIntent
    data class Pick(val choice: Choice) : CreateIntent
    data object Make : CreateIntent
    data class MakeAs(val type: ComponentType) : CreateIntent
    data object Cancel : CreateIntent
    data object OpenDesign : CreateIntent
    data object DismissBanner : CreateIntent
    data object OpenModels : CreateIntent
}

internal sealed interface CreateEffect {
    data class ShowDetail(val id: DesignId) : CreateEffect
    data class Navigate(val key: NavKey) : CreateEffect
}
