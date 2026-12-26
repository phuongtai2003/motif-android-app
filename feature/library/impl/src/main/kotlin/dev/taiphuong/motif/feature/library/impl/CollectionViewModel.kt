package dev.taiphuong.motif.feature.library.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.CollectionRepository
import dev.taiphuong.motif.domain.design.CollectionWriteResult
import dev.taiphuong.motif.domain.design.DesignCollection
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.usecase.RenameCollection
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = CollectionViewModel.Factory::class)
internal class CollectionViewModel @AssistedInject constructor(
    private val collectionRepository: CollectionRepository,
    private val designRepository: DesignRepository,
    templateRepository: TemplateRepository,
    private val renameCollection: RenameCollection,
    @Assisted key: CollectionNavKey,
) : ViewModel() {
    private val collectionId = key.collectionId
    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()
    private var renaming: Job? = null

    init {
        viewModelScope.launch {
            val templates = templateRepository.templates().associateBy { it.id }
            combine(
                collectionRepository.observeCollection(collectionId),
                collectionRepository.observeDesigns(collectionId),
                ::Pair,
            ).collect { (collection, designs) ->
                _state.update { it.showing(collection, designs.toCells(templates)) }
            }
        }
    }

    fun onAction(action: CollectionAction) {
        when (action) {
            is CollectionAction.SetSaved -> setSaved(action.id, action.isSaved)
            is CollectionAction.RemoveDesign -> removeDesign(action.id)
            CollectionAction.StartRename -> _state.update { it.copy(isRenaming = true, lastRenameResult = null) }
            is CollectionAction.Rename -> rename(action.typedName)
            CollectionAction.DismissRename -> _state.update { it.copy(isRenaming = false) }
            CollectionAction.Delete -> delete()
            CollectionAction.DismissMessage -> _state.update { it.copy(message = null) }
        }
    }

    private fun setSaved(id: DesignId, isSaved: Boolean) {
        viewModelScope.launch {
            if (isSaved) designRepository.save(id) else designRepository.unsave(id)
        }
    }

    private fun removeDesign(id: DesignId) = launchWrite(CollectionMessage.COULD_NOT_REMOVE) {
        collectionRepository.removeDesign(collectionId, id)
    }

    private fun rename(typedName: String) {
        if (renaming?.isActive == true) return
        renaming = viewModelScope.launch {
            val result = renameCollection(collectionId, typedName)
            _state.update {
                val needsAnotherTry = result !is CollectionWriteResult.Written
                it.copy(isRenaming = it.isRenaming && needsAnotherTry, lastRenameResult = result)
            }
        }
    }

    private fun delete() = launchWrite(CollectionMessage.COULD_NOT_DELETE) {
        collectionRepository.delete(collectionId)
    }

    private fun launchWrite(messageOnFailure: CollectionMessage, write: suspend () -> CollectionWriteResult) {
        viewModelScope.launch {
            if (write() is CollectionWriteResult.Failed) _state.update { it.copy(message = messageOnFailure) }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: CollectionNavKey): CollectionViewModel
    }
}

private fun CollectionUiState.showing(collection: DesignCollection?, cells: List<DesignCell>): CollectionUiState =
    if (collection == null) {
        copy(isGone = true)
    } else {
        copy(name = collection.name, cells = cells, isLoading = false)
    }
