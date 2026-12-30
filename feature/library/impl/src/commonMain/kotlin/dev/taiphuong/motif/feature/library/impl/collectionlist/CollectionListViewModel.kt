package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.usecase.CreateCollection
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class CollectionListViewModel(
    private val collectionRepository: CollectionRepository,
    private val createCollection: CreateCollection,
) : ViewModel() {
    private val _state = MutableStateFlow(CollectionListUiState())
    val state: StateFlow<CollectionListUiState> = _state.asStateFlow()
    private val _effects = Channel<CollectionListEffect>(Channel.BUFFERED)
    val effects: Flow<CollectionListEffect> = _effects.receiveAsFlow()
    private var creation: Job? = null

    init {
        viewModelScope.launch {
            collectionRepository.observeCollections().collect { collections ->
                _state.update { it.copy(collections = collections, isLoading = false) }
            }
        }
    }

    fun onIntent(intent: CollectionListIntent) {
        when (intent) {
            is CollectionListIntent.OpenCollection ->
                send(CollectionListEffect.Navigate(CollectionNavKey(intent.id)))

            is CollectionListIntent.ShowView -> send(CollectionListEffect.ShowView(intent.key))

            CollectionListIntent.StartNaming ->
                _state.update { it.copy(isNamingCollection = true, lastCreateResult = null) }

            is CollectionListIntent.Create -> create(intent.typedName)

            CollectionListIntent.DismissNaming -> _state.update { it.copy(isNamingCollection = false) }
        }
    }

    private fun send(effect: CollectionListEffect) {
        _effects.trySend(effect)
    }

    private fun create(typedName: String) {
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
