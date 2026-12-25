package com.example.mangarent.navigation

// Daftar alamat (route) seluruh halaman di aplikasi MangaRent
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Dashboard sesuai role
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val MEMBER_DASHBOARD = "member_dashboard"

    // Halaman fitur utama
    const val GENRE_LIST = "genre_list"
    const val MANGA_LIST = "manga_list"
    const val VOLUME_LIST = "volume_list"
    const val RENTAL_LIST = "rental_list"
    const val WISHLIST_LIST = "wishlist_list"
    const val RECEIPT_LIST = "receipt_list"
}
