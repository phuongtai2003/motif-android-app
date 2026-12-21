package dev.taiphuong.motif.feature.detail.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Gets its [DetailNavKey] by assisted injection. The key is passed whole, because Dagger can't read a
 * factory method whose parameter is a value class such as DesignId (its JVM name is mangled).
 */
@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
internal class DetailViewModel @AssistedInject constructor(
    repository: DesignRepository,
    @Assisted key: DetailNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeDesign(key.designId).collect { design ->
                _state.update { it.copy(design = design, isLoading = false) }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: DetailNavKey): DetailViewModel
    }
}
