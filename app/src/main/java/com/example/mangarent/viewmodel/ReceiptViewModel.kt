package com.example.mangarent.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.mangarent.storage.ReceiptStorage
import com.example.mangarent.storage.SavedReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ReceiptUiState(
    val items: List<SavedReceipt> = emptyList(),
    val searchQuery: String = "",
    val infoMessage: String? = null
)

class ReceiptViewModel(application: Application) : AndroidViewModel(application) {

    private var allReceipts: List<SavedReceipt> = emptyList()

    private val _uiState = MutableStateFlow(ReceiptUiState())
    val uiState: StateFlow<ReceiptUiState> = _uiState.asStateFlow()

    init {
        loadReceipts()
    }

    fun loadReceipts() {
        allReceipts = ReceiptStorage.loadAllReceipts(getApplication())
        applyFilter(_uiState.value.searchQuery)
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilter(query)
    }

    fun deleteReceipt(fileName: String) {
        val deleted = ReceiptStorage.deleteReceipt(getApplication(), fileName)
        if (deleted) {
            _uiState.update { it.copy(infoMessage = "Struk $fileName berhasil dihapus.") }
            loadReceipts()
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    private fun applyFilter(query: String) {
        val q = query.trim()
        val filtered = if (q.isEmpty()) {
            allReceipts
        } else {
            allReceipts.filter {
                it.fileName.contains(q, ignoreCase = true) ||
                    it.content.contains(q, ignoreCase = true)
            }
        }
        _uiState.update { it.copy(items = filtered) }
    }
}
