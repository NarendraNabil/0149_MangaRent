package com.example.mangarent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangarent.model.Genre
import com.example.mangarent.model.Manga
import com.example.mangarent.model.Volume
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.network.CreateRentalRequest
import com.example.mangarent.network.CreateWishlistRequest
import com.example.mangarent.network.MangaRequest
import com.example.mangarent.network.parseApiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MangaUiState(
    val items: List<Manga> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val selectedGenreId: Int? = null,
    val selectedMangaVolumes: List<Volume> = emptyList(),
    val isLoadingVolumes: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class MangaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MangaUiState())
    val uiState: StateFlow<MangaUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        loadMangas()
        loadGenres()
    }

    fun loadMangas(
        query: String = _uiState.value.searchQuery,
        genreId: Int? = _uiState.value.selectedGenreId
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.getMangas(
                    q = query.ifBlank { null },
                    genreId = genreId
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update {
                        it.copy(isLoading = false, items = res.body()?.data ?: emptyList())
                    }
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memuat data manga."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun loadGenres() {
        viewModelScope.launch {
            try {
                val res = ApiConfig.apiService.getGenres()
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(genres = res.body()?.data ?: emptyList()) }
                }
            } catch (_: Exception) {
                // Abaikan jika gagal memuat daftar genre tambahan
            }
        }
    }

    fun loadVolumesForManga(mangaId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingVolumes = true, selectedMangaVolumes = emptyList()) }
            try {
                val res = ApiConfig.apiService.getVolumes(mangaId = mangaId)
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update {
                        it.copy(isLoadingVolumes = false, selectedMangaVolumes = res.body()?.data ?: emptyList())
                    }
                } else {
                    _uiState.update { it.copy(isLoadingVolumes = false) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoadingVolumes = false) }
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadMangas(query = query)
    }

    fun onSelectGenre(genreId: Int?) {
        _uiState.update { it.copy(selectedGenreId = genreId) }
        loadMangas(genreId = genreId)
    }

    fun createManga(
        genreId: Int,
        judul: String,
        penulis: String,
        deskripsi: String,
        hargaSewaText: String,
        urlSampul: String
    ) {
        val harga = hargaSewaText.toDoubleOrNull()
        if (genreId <= 0 || judul.isBlank() || penulis.isBlank() || harga == null || harga < 0) {
            _uiState.update {
                it.copy(errorMessage = "Genre, judul, penulis wajib diisi dan harga sewa harus >= 0.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.createManga(
                    MangaRequest(
                        genreId = genreId,
                        judul = judul.trim(),
                        penulis = penulis.trim(),
                        deskripsi = deskripsi.trim().ifBlank { null },
                        hargaSewa = harga,
                        urlSampul = urlSampul.trim().ifBlank { null }
                    )
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Manga berhasil ditambahkan.") }
                    loadMangas()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menambahkan manga."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun updateManga(
        id: Int,
        genreId: Int,
        judul: String,
        penulis: String,
        deskripsi: String,
        hargaSewaText: String,
        urlSampul: String
    ) {
        val harga = hargaSewaText.toDoubleOrNull()
        if (genreId <= 0 || judul.isBlank() || penulis.isBlank() || harga == null || harga < 0) {
            _uiState.update {
                it.copy(errorMessage = "Genre, judul, penulis wajib diisi dan harga sewa harus >= 0.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.updateManga(
                    id = id,
                    request = MangaRequest(
                        genreId = genreId,
                        judul = judul.trim(),
                        penulis = penulis.trim(),
                        deskripsi = deskripsi.trim().ifBlank { null },
                        hargaSewa = harga,
                        urlSampul = urlSampul.trim().ifBlank { null }
                    )
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Manga berhasil diperbarui.") }
                    loadMangas()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memperbarui manga."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun deleteManga(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.deleteManga(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Manga berhasil dihapus.") }
                    loadMangas()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menghapus manga."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    // Aksi Member: menyewa volume langsung dari Katalog Manga
    fun rentVolume(mangaId: Int, volumeId: Int, durasiHari: Int) {
        if (volumeId <= 0 || durasiHari < 1) {
            _uiState.update { it.copy(errorMessage = "Pilih volume tersedia dan durasi minimal 1 hari.") }
            return
        }
        viewModelScope.launch {
            try {
                val res = ApiConfig.apiService.createRental(
                    CreateRentalRequest(volumeId = volumeId, durasiHari = durasiHari)
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update {
                        it.copy(infoMessage = "Berhasil menyewa komik! Cek menu Riwayat Sewa.")
                    }
                    loadVolumesForManga(mangaId)
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal membuat transaksi sewa."
                    _uiState.update { it.copy(errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    // Aksi Member: simpan manga ke Wishlist langsung dari Katalog Manga
    fun addToWishlist(mangaId: Int, catatan: String = "") {
        viewModelScope.launch {
            try {
                val res = ApiConfig.apiService.createWishlist(
                    CreateWishlistRequest(mangaId = mangaId, catatan = catatan.trim().ifBlank { null })
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Manga ditambahkan ke Wishlist.") }
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menambahkan ke wishlist."
                    _uiState.update { it.copy(errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}
