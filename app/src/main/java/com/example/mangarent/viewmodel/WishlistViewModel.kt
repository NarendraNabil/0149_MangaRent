package com.example.mangarent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangarent.model.Manga
import com.example.mangarent.model.Wishlist
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.network.CreateWishlistRequest
import com.example.mangarent.network.UpdateWishlistRequest
import com.example.mangarent.network.parseApiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WishlistUiState(
    val items: List<Wishlist> = emptyList(),
    val mangas: List<Manga> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class WishlistViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        loadWishlists()
        loadMangas()
    }

    fun loadWishlists(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.getWishlists(q = query.ifBlank { null })
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update {
                        it.copy(isLoading = false, items = res.body()?.data ?: emptyList())
                    }
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memuat wishlist."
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
                // Abaikan jika gagal memuat daftar manga tambahan
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadWishlists(query)
    }

    fun createWishlist(mangaId: Int, catatan: String) {
        if (mangaId <= 0) {
            _uiState.update { it.copy(errorMessage = "Pilih manga terlebih dahulu.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.createWishlist(
                    CreateWishlistRequest(mangaId = mangaId, catatan = catatan.trim().ifBlank { null })
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Manga ditambahkan ke wishlist.") }
                    loadWishlists()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menambahkan wishlist."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun updateWishlist(id: Int, catatan: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.updateWishlist(
                    id = id,
                    request = UpdateWishlistRequest(catatan = catatan.trim().ifBlank { null })
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Catatan wishlist diperbarui.") }
                    loadWishlists()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memperbarui wishlist."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun deleteWishlist(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.deleteWishlist(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Item dihapus dari wishlist.") }
                    loadWishlists()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menghapus wishlist."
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
