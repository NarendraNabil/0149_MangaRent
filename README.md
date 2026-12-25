# 0149_MangaRent

**MangaRent: Aplikasi Rental Komik Manga Berbasis Android Menggunakan Jetpack Compose**

- **Nama:** Narendra Nabil Putra Wardana
- **NIM:** 20240140149
- **Tema:** Bisnis
- **Repository Mobile:** https://github.com/NarendraNabil/0149_MangaRent.git
- **Repository API:** https://github.com/NarendraNabil/0149_API_MangaRent.git

---

## Deskripsi Singkat
MangaRent adalah aplikasi mobile berbasis Android yang dibangun menggunakan **Jetpack Compose** dan arsitektur **MVVM** untuk membantu pengelolaan operasional rental komik manga fisik. Aplikasi terintegrasi dengan **REST API** (Node.js/Express) dan database **MySQL (XAMPP)** tanpa menggunakan Room Database.

---

## Daftar Fitur (Sesuai SRS)
- [x] Autentikasi JWT (Register, Login, Access Token & Refresh Token)
- [x] Role-Based Access (`admin` & `member`)
- [x] Navigation Compose (Multi-page routing)
- [x] CRUDS Data Manga
- [x] CRUDS Data Volume & Stok
- [x] CRUDS Data Genre
- [x] CRUDS Transaksi Sewa (Rental)
- [x] CRUDS Wishlist
- [x] File Storage Lokal (Simpan & Baca Struk Digital `.txt`)

---

## Tech Stack
- **Frontend Android:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel (MVVM)
- **Networking & Image:** Retrofit 2, Gson, OkHttp Logging Interceptor, Coil
- **Backend API:** Node.js, Express.js, JWT (`0149_API_MangaRent`)
- **Database:** MySQL (XAMPP)

---

## Struktur Folder MVVM
```text
com.example.mangarent/
├── model/          # Data class sesuai entitas database (User, Genre, Manga, Volume, Rental, Wishlist)
├── network/        # Konfigurasi Retrofit, ApiService, DTO, & TokenManager (JWT)
├── storage/        # Local File Storage internal untuk simpan, baca, & hapus struk (.txt)
├── viewmodel/      # State management & logika pemanggilan API/Storage
├── navigation/     # Routing antar halaman (Navigation Compose)
└── ui/             # Tampilan layar Jetpack Compose (Auth, Dashboard, Genre, Manga, Volume, Rental, Wishlist, Receipt)
```

---

## Cara Menjalankan Aplikasi
1. **Konfigurasi Database MySQL (XAMPP):**
   - Jalankan **Apache** dan **MySQL** di XAMPP Control Panel.
   - Buka `http://localhost/phpmyadmin`, lalu import file `database/mangarent_schema.sql` dari repository `0149_API_MangaRent`.
2. **Instalasi & Menjalankan Backend API (`0149_API_MangaRent`):**
   - Salin `.env.example` menjadi `.env` (sesuaikan kredensial MySQL bila perlu).
   - Jalankan `npm install` lalu `npm start` hingga muncul status server berjalan di `http://localhost:3000` dan MySQL terhubung.
3. **Menjalankan Aplikasi Android (`0149_MangaRent`):**
   - Buka folder `0149_MangaRent` di Android Studio dan pastikan Gradle Sync berhasil.
   - Jalankan aplikasi pada Android Emulator (terhubung otomatis ke backend melalui `http://10.0.2.2:3000/`).
   - Daftar akun `Admin` dan `Member` dari layar Register untuk menguji seluruh fitur.

---

## Progress Report (Pertemuan 9 - 16)

| Pertemuan | Target Progress | Status | Catatan |
| :---: | :--- | :---: | :--- |
| **9** | Setup project Android (`0149_MangaRent`), finalisasi SRS, penambahan dependency Gradle, README, & pembuatan `Models.kt` sesuai ERD | Selesai | Project berhasil sync Gradle; 6 data model (`User`, `Genre`, `Manga`, `Volume`, `Rental`, `Wishlist`) siap digunakan |
| **10** | Setup backend API (`0149_API_MangaRent`), import database MySQL di XAMPP, & konfigurasi Retrofit di Android | Selesai | Tambah izin `INTERNET` + `usesCleartextTraffic`, serta `ApiConfig.kt` & `ApiService.kt` untuk koneksi ke `http://10.0.2.2:3000/` |
| **11** | Implementasi Autentikasi JWT (Register, Login, Access Token, Refresh Token) & Session Manager | Selesai | `TokenManager`, `AuthModels`, interceptor Bearer & auto-refresh OkHttp `Authenticator`, `AuthViewModel`, layar `LoginScreen` & `RegisterScreen`, dan navigasi dasar |
| **12** | Implementasi Navigation Compose & UI Role-Based (`admin` & `member`) | Selesai | `Routes.kt`, `CommonComponents.kt`, `AdminDashboardScreen`, `MemberDashboardScreen`, & routing multi-halaman di `AppNavigation.kt` |
| **13** | Implementasi CRUDS Manga, Genre, dan Volume | Selesai | `CrudModels`, endpoint CRUDS di `ApiService`, `GenreViewModel`/`GenreScreen`, `MangaViewModel`/`MangaScreen` (cover Coil & detail volume Member), `VolumeViewModel`/`VolumeScreen` |
| **14** | Implementasi CRUDS Transaksi Sewa (Rental) & Wishlist | Selesai | Endpoint & DTO Sewa + Wishlist, `RentalViewModel`/`RentalScreen` (ubah status & stok otomatis), `WishlistViewModel`/`WishlistScreen`, serta tombol Sewa & Wishlist langsung dari Katalog Manga |
| **15** | Implementasi Local File Storage (Simpan & Baca Struk Digital `.txt`) | Selesai | `ReceiptStorage.kt` (tulis/baca/hapus `.txt` di internal storage), `ReceiptViewModel`, `ReceiptScreen`, tombol `Simpan Struk` di `RentalScreen`, & filter chip Genre di `MangaScreen` |
| **16** | Testing, bug fixing, perapihan UI, & persiapan presentasi/wawancara | Selesai | Pembersihan kode placeholder, konfirmasi dialog Logout, perapihan `strings.xml`, kelengkapan panduan instalasi di `README.md`, & verifikasi akhir seluruh fitur SRS |
