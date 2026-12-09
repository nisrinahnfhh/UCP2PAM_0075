package com.example.ucp2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.repository.ApiResult
import com.example.ucp2.data.repository.TernakRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val statusFilter: String? = null, // null = semua
    val errorMessage: String? = null,
    val username: String = ""
) {
    /** Search juga difilter di sisi app sebagai pengaman bila backend mengabaikan ?search. */
    val visibleItems: List<Hewan>
        get() = items.filter { h ->
            val q = query.trim()
            (q.isEmpty() || h.nama.contains(q, true) || h.jenis.contains(q, true)) &&
                    (statusFilter == null || h.status == statusFilter)
        }
}

class HomeViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(username = repository.username()))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val s = _uiState.value
            when (val result = repository.getHewanList(s.query, s.statusFilter)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, items = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // debounce supaya tidak request tiap huruf
            load()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _uiState.update { it.copy(statusFilter = status) }
        load()
    }

    fun logout() = repository.logout()
}