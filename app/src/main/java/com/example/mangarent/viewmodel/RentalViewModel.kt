package com.example.mangarent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangarent.model.Rental
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.network.UpdateRentalStatusRequest
import com.example.mangarent.network.parseApiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RentalUiState(
    val items: List<Rental> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class RentalViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RentalUiState())
    val uiState: StateFlow<RentalUiState> = _uiState.asStateFlow()

    init {
        loadRentals()
    }

    fun loadRentals(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.getRentals(q = query.ifBlank { null })
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update {
                        it.copy(isLoading = false, items = res.body()?.data ?: emptyList())
                    }
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memuat transaksi sewa."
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
        loadRentals(query)
    }

    // Ubah status Dipinjam <-> Dikembalikan (khusus Admin; backend otomatis menyesuaikan stok)
    fun toggleRentalStatus(rental: Rental) {
        val nextStatus = if (rental.status == "Dipinjam") "Dikembalikan" else "Dipinjam"
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.updateRentalStatus(
                    id = rental.id,
                    request = UpdateRentalStatusRequest(status = nextStatus)
                )
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Status diubah menjadi $nextStatus.") }
                    loadRentals()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal memperbarui status sewa."
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi gagal: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun deleteRental(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = ApiConfig.apiService.deleteRental(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _uiState.update { it.copy(infoMessage = "Transaksi sewa berhasil dihapus.") }
                    loadRentals()
                } else {
                    val msg = parseApiError(res.errorBody()?.string()) ?: "Gagal menghapus transaksi sewa."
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
