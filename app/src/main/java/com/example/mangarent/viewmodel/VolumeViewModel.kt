package com.example.mangarent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangarent.model.Manga
import com.example.mangarent.model.Volume
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.network.VolumeRequest
import com.example.mangarent.network.parseApiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VolumeUiState(
    val items: List<Volume> = emptyList(),
    val mangas: List<Manga> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class VolumeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VolumeUiState())
    val uiState: StateFlow<VolumeUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        loadVolumes()
        loadMangas()
    }

    fun loadVolumes(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.getVolumes(q = query.ifBlank { null })
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update {
                        it.copy(isLoading = false, items = res.body()?.data ?: emptyList())
                    }
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memuat data volume."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun loadMangas() {
        viewModelScope.launch {
            try {
                val res = ApiConfig.apiService.getMangas()
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(mangas = res.body()?.data ?: emptyList()) }
                }
            } catch (_: Exception) {
                // Abaikan jika gagal memuat daftar manga untuk pilihan
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadVolumes(query)
    }

    fun createVolume(mangaId: Int, nomorVolumeText: String, stokText: String) {
        val nomorVolume = nomorVolumeText.toIntOrNull()
        val stok = stokText.toIntOrNull()
        if (mangaId <= 0 || nomorVolume == null || nomorVolume < 1 || stok == null || stok < 0) {
            _uiState.update {
                it.copy(errorMessage = "Pilih manga, nomor volume >= 1, dan stok >= 0.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.createVolume(
                    VolumeRequest(mangaId = mangaId, nomorVolume = nomorVolume, stok = stok)
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Volume berhasil ditambahkan.") }
                    loadVolumes()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menambahkan volume."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun updateVolume(id: Int, mangaId: Int, nomorVolumeText: String, stokText: String) {
        val nomorVolume = nomorVolumeText.toIntOrNull()
        val stok = stokText.toIntOrNull()
        if (mangaId <= 0 || nomorVolume == null || nomorVolume < 1 || stok == null || stok < 0) {
            _uiState.update {
                it.copy(errorMessage = "Pilih manga, nomor volume >= 1, dan stok >= 0.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.updateVolume(
                    id = id,
                    request = VolumeRequest(mangaId = mangaId, nomorVolume = nomorVolume, stok = stok)
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Volume berhasil diperbarui.") }
                    loadVolumes()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memperbarui volume."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun deleteVolume(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.deleteVolume(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Volume berhasil dihapus.") }
                    loadVolumes()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menghapus volume."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}
