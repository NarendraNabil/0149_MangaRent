package com.example.mangarent.model

import com.google.gson.annotations.SerializedName

// 1. Entitas User (Login / Register / Role)
data class User(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = "member" // "admin" atau "member"
)

// 2. Entitas Genre (Pendukung)
data class Genre(
    val id: Int = 0,
    @SerializedName("nama_genre") val namaGenre: String = "",
    val deskripsi: String? = null
)

// 3. Entitas Manga (Inti)
data class Manga(
    val id: Int = 0,
    @SerializedName("genre_id") val genreId: Int = 0,
    val judul: String = "",
    val penulis: String = "",
    val deskripsi: String? = null,
    @SerializedName("harga_sewa") val hargaSewa: Double = 0.0,
    @SerializedName("url_sampul") val urlSampul: String? = null,
    @SerializedName("nama_genre") val namaGenre: String? = null
)

// 4. Entitas Volume (Inti - stok komik fisik)
data class Volume(
    val id: Int = 0,
    @SerializedName("manga_id") val mangaId: Int = 0,
    @SerializedName("nomor_volume") val nomorVolume: Int = 1,
    val stok: Int = 0,
    @SerializedName("judul_manga") val judulManga: String? = null
)

// 5. Entitas Rental / Transaksi Sewa (Inti)
data class Rental(
    val id: Int = 0,
    @SerializedName("user_id") val userId: Int = 0,
    @SerializedName("volume_id") val volumeId: Int = 0,
    @SerializedName("durasi_hari") val durasiHari: Int = 1,
    @SerializedName("total_harga") val totalHarga: Double = 0.0,
    val status: String = "Dipinjam", // "Dipinjam" atau "Dikembalikan"
    @SerializedName("tanggal_sewa") val tanggalSewa: String = "",
    @SerializedName("nama_user") val namaUser: String? = null,
    @SerializedName("judul_manga") val judulManga: String? = null,
    @SerializedName("nomor_volume") val nomorVolume: Int? = null
)

// 6. Entitas Wishlist (Pendukung)
data class Wishlist(
    val id: Int = 0,
    @SerializedName("user_id") val userId: Int = 0,
    @SerializedName("manga_id") val mangaId: Int = 0,
    val catatan: String? = null,
    @SerializedName("judul_manga") val judulManga: String? = null,
    val penulis: String? = null,
    @SerializedName("harga_sewa") val hargaSewa: Double? = null,
    @SerializedName("url_sampul") val urlSampul: String? = null
)
