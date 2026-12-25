package com.example.mangarent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangarent.model.User
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.network.ApiResponse
import com.example.mangarent.network.LoginRequest
import com.example.mangarent.network.RefreshRequest
import com.example.mangarent.network.RegisterRequest
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val gson = Gson()

    init {
        // Pulihkan sesi jika user sebelumnya belum logout
        if (ApiConfig.tokenManager.isLoggedIn()) {
            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    currentUser = ApiConfig.tokenManager.getUser()
                )
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Email dan kata sandi wajib diisi.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val response = ApiConfig.apiService.login(
                    LoginRequest(email = email.trim(), password = password)
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    val data = body.data
                    ApiConfig.tokenManager.saveSession(
                        accessToken = data.accessToken,
                        refreshToken = data.refreshToken,
                        user = data.user
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            currentUser = data.user,
                            errorMessage = null
                        )
                    }
                } else {
                    val errorMsg = parseErrorMessage(response.errorBody()?.string())
                        ?: body?.message
                        ?: "Login gagal. Periksa kembali email dan kata sandi."
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Error jaringan"}"
                    )
                }
            }
        }
    }

    fun register(nama: String, email: String, password: String, role: String) {
        if (nama.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Semua kolom wajib diisi.")
            }
            return
        }
        if (password.length < 6) {
            _uiState.update {
                it.copy(errorMessage = "Kata sandi minimal 6 karakter.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val response = ApiConfig.apiService.register(
                    RegisterRequest(
                        nama = nama.trim(),
                        email = email.trim(),
                        password = password,
                        role = role
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = body.message.ifBlank { "Registrasi berhasil! Silakan login." },
                            errorMessage = null
                        )
                    }
                } else {
                    val errorMsg = parseErrorMessage(response.errorBody()?.string())
                        ?: body?.message
                        ?: "Registrasi gagal."
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Error jaringan"}"
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            val refreshToken = ApiConfig.tokenManager.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                try {
                    ApiConfig.apiService.logout(RefreshRequest(refreshToken))
                } catch (_: Exception) {
                    // Tetap hapus sesi lokal meskipun server sedang tidak terjangkau
                }
            }
            ApiConfig.tokenManager.clearSession()
            _uiState.update {
                AuthUiState(isLoggedIn = false, currentUser = null)
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            gson.fromJson(errorBody, ApiResponse::class.java)?.message
        } catch (_: Exception) {
            null
        }
    }
}
