package com.example.mangarent.network

import com.example.mangarent.model.Genre
import com.example.mangarent.model.Manga
import com.example.mangarent.model.Rental
import com.example.mangarent.model.User
import com.example.mangarent.model.Volume
import com.example.mangarent.model.Wishlist
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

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

    // --- GENRES (CRUDS) ---
    @GET("api/genres")
    suspend fun getGenres(@Query("q") q: String? = null): Response<ApiResponse<List<Genre>>>

    @POST("api/genres")
    suspend fun createGenre(@Body request: GenreRequest): Response<ApiResponse<Genre>>

    @PUT("api/genres/{id}")
    suspend fun updateGenre(@Path("id") id: Int, @Body request: GenreRequest): Response<ApiResponse<Genre>>

    @DELETE("api/genres/{id}")
    suspend fun deleteGenre(@Path("id") id: Int): Response<ApiResponse<Any>>

    // --- MANGAS (CRUDS) ---
    @GET("api/mangas")
    suspend fun getMangas(
        @Query("q") q: String? = null,
        @Query("genre_id") genreId: Int? = null
    ): Response<ApiResponse<List<Manga>>>

    @POST("api/mangas")
    suspend fun createManga(@Body request: MangaRequest): Response<ApiResponse<Manga>>

    @PUT("api/mangas/{id}")
    suspend fun updateManga(@Path("id") id: Int, @Body request: MangaRequest): Response<ApiResponse<Manga>>

    @DELETE("api/mangas/{id}")
    suspend fun deleteManga(@Path("id") id: Int): Response<ApiResponse<Any>>

    // --- VOLUMES (CRUDS) ---
    @GET("api/volumes")
    suspend fun getVolumes(
        @Query("q") q: String? = null,
        @Query("manga_id") mangaId: Int? = null
    ): Response<ApiResponse<List<Volume>>>

    @POST("api/volumes")
    suspend fun createVolume(@Body request: VolumeRequest): Response<ApiResponse<Volume>>

    @PUT("api/volumes/{id}")
    suspend fun updateVolume(@Path("id") id: Int, @Body request: VolumeRequest): Response<ApiResponse<Volume>>

    @DELETE("api/volumes/{id}")
    suspend fun deleteVolume(@Path("id") id: Int): Response<ApiResponse<Any>>

    // --- RENTALS / SEWA (CRUDS) ---
    @GET("api/rentals")
    suspend fun getRentals(@Query("q") q: String? = null): Response<ApiResponse<List<Rental>>>

    @POST("api/rentals")
    suspend fun createRental(@Body request: CreateRentalRequest): Response<ApiResponse<Rental>>

    @PUT("api/rentals/{id}")
    suspend fun updateRentalStatus(
        @Path("id") id: Int,
        @Body request: UpdateRentalStatusRequest
    ): Response<ApiResponse<Rental>>

    @DELETE("api/rentals/{id}")
    suspend fun deleteRental(@Path("id") id: Int): Response<ApiResponse<Any>>

    // --- WISHLISTS (CRUDS) ---
    @GET("api/wishlists")
    suspend fun getWishlists(@Query("q") q: String? = null): Response<ApiResponse<List<Wishlist>>>

    @POST("api/wishlists")
    suspend fun createWishlist(@Body request: CreateWishlistRequest): Response<ApiResponse<Wishlist>>

    @PUT("api/wishlists/{id}")
    suspend fun updateWishlist(
        @Path("id") id: Int,
        @Body request: UpdateWishlistRequest
    ): Response<ApiResponse<Wishlist>>

    @DELETE("api/wishlists/{id}")
    suspend fun deleteWishlist(@Path("id") id: Int): Response<ApiResponse<Any>>
}
