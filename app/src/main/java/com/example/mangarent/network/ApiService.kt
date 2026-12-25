package com.example.mangarent.network

import com.example.mangarent.model.User
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Format respons umum dari backend
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

interface ApiService {
    @GET("api/health")
    suspend fun checkHealth(): Response<ApiResponse<Any>>

    // --- AUTH (JWT) ---
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    // Panggilan sinkron khusus untuk OkHttp Authenticator saat Access Token kedaluwarsa
    @POST("api/auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshData>>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshRequest): Response<ApiResponse<Any>>
}
