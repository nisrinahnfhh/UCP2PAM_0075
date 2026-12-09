package com.example.ucp2.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.repository.ApiResult
import com.example.ucp2.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = true,
    val hewan: Hewan? = null,
    val errorMessage: String? = null,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    val hewanId: Int = savedStateHandle.idArg()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getHewan(hewanId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, hewan = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun delete() {
        if (_uiState.value.isDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            when (val result = repository.deleteHewan(hewanId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isDeleting = false, deleted = true) }
                is ApiResult.Error -> _uiState.update { it.copy(isDeleting = false, errorMessage = result.message) }
            }
        }
    }
}