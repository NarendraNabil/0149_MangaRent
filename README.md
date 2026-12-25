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

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **MangaRent** yang direkonstruksi secara riil berdasarkan riwayat git commit (Pertemuan 9 – Pertemuan 16):

📅 **Minggu 1 — Pertemuan 9 & 10 (25 November 2026 – 1 Desember 2026)**
- **Inisialisasi Proyek & Setup Dependency** (`5abb31b`, `eaa49d1`, `69b81e5`, `57cea61`, `5b1bef3`, `1e5c902`): Initial commit proyek Android Jetpack Compose, penambahan dependency Navigation Compose, ViewModel (MVVM), Material Icons Extended, Retrofit/Gson, dan Coil.
- **Model Data & Dokumentasi Awal** (`51e2444`, `caade53`, `3781bd8`): Penambahan metadata aplikasi pada `strings.xml`, definisi 6 data model sesuai ERD (`User`, `Genre`, `Manga`, `Volume`, `Rental`, `Wishlist`), serta pembuatan `README.md` proyek.
- **Konfigurasi Jaringan & REST API** (`075a34c`, `72d1d71`, `1c22060`, `aaeaae0`): Penambahan izin `INTERNET` dan `usesCleartextTraffic` di `AndroidManifest.xml`, konfigurasi `ApiConfig` (Retrofit + OkHttpClient ke `http://10.0.2.2:3000/`), serta `ApiService` dengan endpoint health check.

📅 **Minggu 2 — Pertemuan 11 (2 Desember 2026 – 8 Desember 2026)**
- **Sistem Autentikasi JWT & Session Manager** (`8f44d93`, `9e96f15`, `6dd7ee1`, `b6babf5`, `28c06d0`): Implementasi `TokenManager` (`SharedPreferences`), model DTO autentikasi, endpoint Register/Login/Refresh/Logout, interceptor `Bearer` token beserta auto-refresh OkHttp `Authenticator`, dan `AuthViewModel`.
- **Antarmuka Login, Register & Navigasi Awal** (`b88dc46`, `352cb18`, `94aba13`, `ed08256`, `04ad7a2`): Pembuatan `LoginScreen`, `RegisterScreen` dengan pemilihan role (`Admin`/`Member`), inisialisasi `TokenManager` di `MainActivity`, dan routing dasar di `AppNavigation`.

📅 **Minggu 3 — Pertemuan 12 & 13 (9 Desember 2026 – 15 Desember 2026)**
- **Navigasi Multi-Halaman & Dashboard Role-Based** (`349c8bc`, `4b30883`, `4607426`, `a18885d`, `275a9de`): Pembuatan konstanta `Routes`, komponen UI reusable (`DashboardMenuCard`, `SimpleSearchBar`), serta pemisahan tampilan `AdminDashboardScreen` dan `MemberDashboardScreen`.
- **CRUDS Genre, Manga & Volume** (`4c6cf04`, `bcd47bc`, `328b6ba`, `ab7d6e5`, `9b37749`, `0b9cf1e`, `12b7e4a`, `a7d0e96`, `b550ebf`): Penambahan endpoint & DTO CRUDS di `ApiService`, pembuatan `GenreScreen`/`GenreViewModel`, `MangaScreen`/`MangaViewModel` (kelola Admin & katalog Member dengan sampul Coil), serta `VolumeScreen`/`VolumeViewModel`.
- **Optimasi Kelola Volume & Stok** (`1bd1287`, `0651052`): Penambahan filter chip per komik, tombol tambah volume berikutnya 1-klik, dan kontrol stepper stok (`-`/`+`) langsung pada kartu volume.

📅 **Minggu 4 — Pertemuan 14 (16 Desember 2026 – 21 Desember 2026)**
- **CRUDS Transaksi Sewa (Rental)** (`f61283f`, `639fdd7`, `cede7d9`, `a8e3ae2`, `5ac35cb`): Penambahan endpoint & DTO penyewaan, aksi sewa langsung dari dialog detail Katalog Manga Member, `RentalViewModel`, dan `RentalScreen` (riwayat sewa Member serta kelola status `Dipinjam`/`Dikembalikan` oleh Admin).
- **CRUDS Wishlist Pribadi** (`5785949`, `25f73b1`, `2088a0e`, `9796a80`): Pembuatan `WishlistScreen` dan `WishlistViewModel` untuk menambah, mencari, memperbarui catatan pribadi, dan menghapus item wishlist Member.

📅 **Minggu 5 — Pertemuan 15 & 16 (22 Desember 2026 – 25 Desember 2026)**
- **Filter Chip Genre Katalog** (`a29cff3`, `7c0c00e`, `77a7367`): Penambahan query parameter `genre_id` pada `ApiService` serta barisan `FilterChip` genre pada `MangaScreen` untuk penyaringan komik.
- **Local File Storage Struk Digital (`.txt`) & Batas Kembali** (`4fea3b6`, `9ac7b3b`, `f3621b7`, `f601480`, `948157c`, `94aac51`, `53ea10e`): Implementasi `ReceiptStorage` untuk menulis, membaca, dan menghapus file struk `.txt` secara luring di internal storage perangkat, `ReceiptViewModel`, `ReceiptScreen`, tombol `Simpan Struk` pada `RentalScreen`, serta tampilan otomatis tanggal batas kembali.
- **Finalisasi UI, Validasi & Perapihan Kode** (`14f73c4`, `0c8ce05`, `83f0166`, `17e8622`, `58086c5`, `d6c59ae`, `07e0065`, `172925b`, `9736862`, `5949aac`): Penambahan dialog konfirmasi logout, perapihan `strings.xml`, penyatuan utilitas `formatRupiah` & `MangaCoverBox` rasio 9:16 (dengan fallback offline), validasi format email, pembersihan error navigasi, dan tombol Refresh di seluruh layar CRUDS.
