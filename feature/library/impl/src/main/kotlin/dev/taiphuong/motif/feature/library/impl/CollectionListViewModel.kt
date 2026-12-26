package dev.taiphuong.motif.feature.library.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.design.CollectionRepository
import dev.taiphuong.motif.domain.design.CollectionWriteResult
import dev.taiphuong.motif.domain.design.usecase.CreateCollection
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class CollectionListViewModel @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val createCollection: CreateCollection,
) : ViewModel() {
    private val _state = MutableStateFlow(CollectionListUiState())
    val state: StateFlow<CollectionListUiState> = _state.asStateFlow()
    private var creation: Job? = null

    init {
        viewModelScope.launch {
            collectionRepository.observeCollections().collect { collections ->
                _state.update { it.copy(collections = collections, isLoading = false) }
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
