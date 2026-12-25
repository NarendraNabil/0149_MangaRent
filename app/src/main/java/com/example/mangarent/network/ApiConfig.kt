package com.example.mangarent.network

import android.content.Context
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiConfig {
    // 10.0.2.2 adalah alamat localhost komputer dari Android Emulator
    const val BASE_URL = "http://10.0.2.2:3000/"

    lateinit var tokenManager: TokenManager
        private set

    fun init(context: Context) {
        if (!::tokenManager.isInitialized) {
            tokenManager = TokenManager(context.applicationContext)
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Client terpisah tanpa Authenticator agar proses refresh token tidak berulang (infinite loop)
    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val refreshService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Menyisipkan header Authorization: Bearer <accessToken> di setiap request
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val token = if (::tokenManager.isInitialized) tokenManager.getAccessToken() else null
        val request = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }
        chain.proceed(request)
    }

    // Memperbarui Access Token otomatis jika server mengembalikan 401
    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            if (!::tokenManager.isInitialized) return null

            val path = response.request.url.encodedPath
            if (path.startsWith("/api/auth/")) return null
            if (responseCount(response) >= 2) return null

            val refreshToken = tokenManager.getRefreshToken() ?: return null

            val refreshResponse = try {
                refreshService.refreshTokenSync(RefreshRequest(refreshToken)).execute()
            } catch (e: Exception) {
                return null
            }

            val newToken = refreshResponse.body()?.data?.accessToken
            return if (refreshResponse.isSuccessful && !newToken.isNullOrBlank()) {
                tokenManager.updateAccessToken(newToken)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newToken")
                    .build()
            } else {
                tokenManager.clearSession()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
