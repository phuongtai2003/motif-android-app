package dev.taiphuong.motif.feature.library.impl.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.usecase.RenameCollection
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class CollectionViewModel(
    private val collectionRepository: CollectionRepository,
    templateRepository: TemplateRepository,
    private val renameCollection: RenameCollection,
    private val rateDesign: RateDesign,
    key: CollectionNavKey,
) : ViewModel() {
    private val collectionId = key.collectionId
    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()
    private val _effects = Channel<CollectionEffect>(Channel.BUFFERED)
    val effects: Flow<CollectionEffect> = _effects.receiveAsFlow()
    private var renaming: Job? = null

    init {
        viewModelScope.launch {
            val templates = templateRepository.templates().associateBy { it.id }
            combine(
                collectionRepository.observeCollection(collectionId),
                collectionRepository.observeDesigns(collectionId),
            ) { collection, designs -> collection?.let { it.name to designs } }
                .takeWhile { it != null }
                .filterNotNull()
                .collect { (name, designs) ->
                    _state.update { it.copy(name = name, cells = designs.toCells(templates), isLoading = false) }
                }
            send(CollectionEffect.GoBack)
        }
    }

    fun onIntent(intent: CollectionIntent) {
        when (intent) {
            is CollectionIntent.SetSaved -> setSaved(intent.id, intent.isSaved)

            is CollectionIntent.RemoveDesign -> removeDesign(intent.id)

            CollectionIntent.StartRename -> _state.update { it.copy(isRenaming = true, lastRenameResult = null) }

            is CollectionIntent.Rename -> rename(intent.typedName)

            CollectionIntent.DismissRename -> _state.update { it.copy(isRenaming = false) }

            CollectionIntent.Delete -> delete()

            is CollectionIntent.OpenDesign -> send(CollectionEffect.ShowDetail(intent.id))

            is CollectionIntent.AddToCollection ->
                send(CollectionEffect.Navigate(AddToCollectionNavKey(intent.id)))

            CollectionIntent.GoBack -> send(CollectionEffect.GoBack)
        }
    }

    private fun send(effect: CollectionEffect) {
        _effects.trySend(effect)
    }

    private fun setSaved(id: DesignId, isSaved: Boolean) {
        viewModelScope.launch {
            rateDesign(if (isSaved) DesignRating.Save(id) else DesignRating.Unsave(id))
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
            if (write() is CollectionWriteResult.Failed) send(CollectionEffect.ShowMessage(messageOnFailure))
        }
    }
}
