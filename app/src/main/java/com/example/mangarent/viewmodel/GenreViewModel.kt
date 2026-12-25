package com.example.mangarent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangarent.model.Genre
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.network.GenreRequest
import com.example.mangarent.network.parseApiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GenreUiState(
    val items: List<Genre> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class GenreViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GenreUiState())
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()

    init {
        loadGenres()
    }

    fun loadGenres(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.getGenres(q = query.ifBlank { null })
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update {
                        it.copy(isLoading = false, items = res.body()?.data ?: emptyList())
                    }
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memuat data genre."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadGenres(query)
    }

    fun createGenre(namaGenre: String, deskripsi: String) {
        if (namaGenre.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama genre wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.createGenre(
                    GenreRequest(namaGenre = namaGenre.trim(), deskripsi = deskripsi.trim().ifBlank { null })
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Genre berhasil ditambahkan.") }
                    loadGenres()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menambahkan genre."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun updateGenre(id: Int, namaGenre: String, deskripsi: String) {
        if (namaGenre.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama genre wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.updateGenre(
                    id = id,
                    request = GenreRequest(namaGenre = namaGenre.trim(), deskripsi = deskripsi.trim().ifBlank { null })
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Genre berhasil diperbarui.") }
                    loadGenres()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memperbarui genre."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun deleteGenre(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.deleteGenre(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Genre berhasil dihapus.") }
                    loadGenres()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menghapus genre."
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
