package com.example.mangarent.network

import retrofit2.Response
import retrofit2.http.GET

// Format respons umum dari backend
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

interface ApiService {
    @GET("api/health")
    suspend fun checkHealth(): Response<ApiResponse<Any>>
}
