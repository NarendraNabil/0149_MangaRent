package com.example.mangarent.network

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

// DTO request untuk CRUDS Genre
data class GenreRequest(
    @SerializedName("nama_genre") val namaGenre: String,
    val deskripsi: String?
)

// DTO request untuk CRUDS Manga
data class MangaRequest(
    @SerializedName("genre_id") val genreId: Int,
    val judul: String,
    val penulis: String,
    val deskripsi: String?,
    @SerializedName("harga_sewa") val hargaSewa: Double,
    @SerializedName("url_sampul") val urlSampul: String?
)

// DTO request untuk CRUDS Volume
data class VolumeRequest(
    @SerializedName("manga_id") val mangaId: Int,
    @SerializedName("nomor_volume") val nomorVolume: Int,
    val stok: Int
)

// Helper bersama untuk membaca pesan error JSON dari backend
private val sharedGson = Gson()

fun parseApiError(errorBody: String?): String? {
    if (errorBody.isNullOrBlank()) return null
    return try {
        sharedGson.fromJson(errorBody, ApiResponse::class.java)?.message
    } catch (_: Exception) {
        null
    }
}
