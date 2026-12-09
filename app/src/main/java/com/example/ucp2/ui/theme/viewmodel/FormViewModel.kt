//package com.example.ucp2.ui.viewmodel
//
//import androidx.lifecycle.SavedStateHandle
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.example.ucp2.data.model.HewanRequest
//import com.example.ucp2.data.model.StatusHewan
//import com.example.ucp2.data.repository.ApiResult
//import com.example.ucp2.data.repository.TernakRepository
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.update
//import kotlinx.coroutines.launch
//
//data class FormUiState(
//    val isEdit: Boolean = false,
//    val isLoading: Boolean = false,   // memuat data lama (mode edit)
//    val isSaving: Boolean = false,
//    val nama: String = "",
//    val jenis: String = "",
//    val tanggalLahir: String = "",    // yyyy-MM-dd, boleh kosong
//    val harga: String = "",
//    val status: String = StatusHewan.TERSEDIA,
//    val namaError: String? = null,
//    val jenisError: String? = null,
//    val hargaError: String? = null,
//    val errorMessage: String? = null,
//    val saved: Boolean = false
//)
//
//class FormViewModel(
//    savedStateHandle: SavedStateHandle,
//    private val repository: TernakRepository
//) : ViewModel() {
//
//    private val hewanId: Int = savedStateHandle.idArg()
//
//    private val _uiState = MutableStateFlow(FormUiState(isEdit = hewanId != -1))
//    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()
//
//    init {
//        if (hewanId != -1) loadExisting()
//    }
//
//    fun loadExisting() {
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
//            when (val result = repository.getHewan(hewanId)) {
//                is ApiResult.Success -> {
//                    val h = result.data
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            nama = h.nama,
//                            jenis = h.jenis,
//                            tanggalLahir = h.tanggalLahir.orEmpty(),
//                            harga = h.harga.toString(),
//                            status = h.status
//                        )
//                    }
//                }
//                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
//            }
//        }
//    }
//
//    fun onNamaChange(v: String) = _uiState.update { it.copy(nama = v, namaError = null) }
//    fun onJenisChange(v: String) = _uiState.update { it.copy(jenis = v, jenisError = null) }
//    fun onTanggalChange(v: String) = _uiState.update { it.copy(tanggalLahir = v) }
//    fun onHargaChange(v: String) = _uiState.update {
//        it.copy(harga = v.filter { c -> c.isDigit() }.take(10), hargaError = null)
//    }
//    fun onStatusChange(v: String) = _uiState.update { it.copy(status = v) }
//    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
//
//    fun save() {
//        val s = _uiState.value
//        if (s.isSaving || s.isLoading) return
//
//        val namaError = if (s.nama.isBlank()) "Nama hewan wajib diisi" else null
//        val jenisError = if (s.jenis.isBlank()) "Jenis hewan wajib diisi" else null
//        val hargaValue = s.harga.toLongOrNull()
//        val hargaError = when {
//            s.harga.isBlank() -> "Harga wajib diisi"
//            hargaValue == null || hargaValue <= 0 -> "Harga harus lebih dari 0"
//            hargaValue > Int.MAX_VALUE -> "Harga terlalu besar"
//            else -> null
//        }
//        if (namaError != null || jenisError != null || hargaError != null) {
//            _uiState.update { it.copy(namaError = namaError, jenisError = jenisError, hargaError = hargaError) }
//            return
//        }
//
//        val request = HewanRequest(
//            nama = s.nama.trim(),
//            jenis = s.jenis.trim(),
//            tanggalLahir = s.tanggalLahir.ifBlank { null },
//            harga = hargaValue!!.toInt(),
//            status = s.status
//        )
//
//        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
//        viewModelScope.launch {
//            val result = if (s.isEdit) repository.updateHewan(hewanId, request)
//            else repository.createHewan(request)
//            when (result) {
//                is ApiResult.Success -> _uiState.update { it.copy(isSaving = false, saved = true) }
//                is ApiResult.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
//            }
//        }
//    }
//}

package com.example.ucp2.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.model.StatusHewan
import com.example.ucp2.data.repository.ApiResult
import com.example.ucp2.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormUiState(
    val isEdit: Boolean = false,
    val isLoading: Boolean = false,   // memuat data lama (mode edit)
    val isSaving: Boolean = false,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",    // yyyy-MM-dd, boleh kosong
    val harga: String = "",
    val status: String = StatusHewan.TERSEDIA,
    val initialStatus: String? = null,
    val namaError: String? = null,
    val jenisError: String? = null,
    val hargaError: String? = null,
    val errorMessage: String? = null,
    val saved: Boolean = false
)

class FormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = savedStateHandle.idArg()

    private val _uiState = MutableStateFlow(FormUiState(isEdit = hewanId != -1))
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    init {
        if (hewanId != -1) loadExisting()
    }

    fun loadExisting() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getHewan(hewanId)) {
                is ApiResult.Success -> {
                    val h = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nama = h.nama,
                            jenis = h.jenis,
                            tanggalLahir = h.tanggalLahir.orEmpty(),
                            harga = h.harga.toString(),
                            status = h.status,
                            initialStatus = h.status
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onNamaChange(v: String) = _uiState.update { it.copy(nama = v, namaError = null) }
    fun onJenisChange(v: String) = _uiState.update { it.copy(jenis = v, jenisError = null) }
    fun onTanggalChange(v: String) = _uiState.update { it.copy(tanggalLahir = v) }
    fun onHargaChange(v: String) = _uiState.update {
        it.copy(harga = v.filter { c -> c.isDigit() }.take(10), hargaError = null)
    }
    fun onStatusChange(v: String) = _uiState.update { it.copy(status = v) }
    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    fun save() {
        val s = _uiState.value
        if (s.isSaving || s.isLoading) return

        val namaError = if (s.nama.isBlank()) "Nama hewan wajib diisi" else null
        val jenisError = if (s.jenis.isBlank()) "Jenis hewan wajib diisi" else null
        val hargaValue = s.harga.toLongOrNull()
        val hargaError = when {
            s.harga.isBlank() -> "Harga wajib diisi"
            hargaValue == null || hargaValue <= 0 -> "Harga harus lebih dari 0"
            hargaValue > Int.MAX_VALUE -> "Harga terlalu besar"
            else -> null
        }
        if (namaError != null || jenisError != null || hargaError != null) {
            _uiState.update { it.copy(namaError = namaError, jenisError = jenisError, hargaError = hargaError) }
            return
        }

        val request = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = s.tanggalLahir.ifBlank { null },
            harga = hargaValue!!.toInt(),
            status = s.status
        )

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val result = if (s.isEdit) repository.updateHewan(hewanId, request)
            else repository.createHewan(request)
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(isSaving = false, saved = true) }
                is ApiResult.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }
}