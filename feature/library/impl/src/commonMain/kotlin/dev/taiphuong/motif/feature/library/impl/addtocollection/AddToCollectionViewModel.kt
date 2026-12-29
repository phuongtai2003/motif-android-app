package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.usecase.CreateCollection
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class AddToCollectionViewModel(
    private val collectionRepository: CollectionRepository,
    private val createCollection: CreateCollection,
    private val key: AddToCollectionNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(AddToCollectionUiState())
    val state: StateFlow<AddToCollectionUiState> = _state.asStateFlow()
    private var creation: Job? = null

    init {
        viewModelScope.launch {
            combine(
                collectionRepository.observeCollections(),
                collectionRepository.observeCollectionsOf(key.designId),
                ::Pair,
            ).collect { (collections, collectionsOfDesign) ->
                _state.update {
                    it.copy(collections = collections, collectionsOfDesign = collectionsOfDesign, isLoading = false)
                }
            }
        }
    }

    fun onCollectionChange(id: CollectionId, holdsDesign: Boolean) {
        viewModelScope.launch {
            if (holdsDesign) {
                collectionRepository.addDesign(id, key.designId)
            } else {
                collectionRepository.removeDesign(id, key.designId)
            }
        }
    }

    fun onNewCollection() {
        _state.update { it.copy(isNamingCollection = true, lastCreateResult = null) }
    }

    fun onNamingDismiss() {
        _state.update { it.copy(isNamingCollection = false) }
    }

    fun onCreate(typedName: String) {
        if (creation?.isActive == true) return
        creation = viewModelScope.launch {
            val result = createCollection(typedName)
            _state.update {
                val needsAnotherTry = result !is CollectionWriteResult.Written
                it.copy(isNamingCollection = it.isNamingCollection && needsAnotherTry, lastCreateResult = result)
            }
        }
    }
}
