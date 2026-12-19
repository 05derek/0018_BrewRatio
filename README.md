# 0018_BrewRatio — Aplikasi Kalkulator & Logbook Presisi Seduh Kopi V60

Aplikasi mobile Android (Frontend) berbasis **100% Jetpack Compose** dengan arsitektur **MVVM** dan **Navigation Compose**, dikembangkan untuk memenuhi **Pedoman Project Akhir Pemrograman Aplikasi Mobile (PAM) 2026** dan **SRS BrewRatio v1.0**.

- **Author**: Derek Dzakir Cadudasa (NIM: 20240140018)
- **Repositori Backend Terpisah**: [`0018_API_BrewRatio`](https://github.com/05derek/0018_API_BrewRatio) (Node.js + Express.js + Sequelize ORM + PostgreSQL)

---

## Arsitektur & Teknologi

- **UI Framework**: 100% Jetpack Compose (Material 3 dengan tema Specialty Coffee Glassmorphism)
- **Navigasi**: Navigation Compose (`BrewRatioNavGraph`)
- **State Management**: MVVM (`AuthViewModel`, `BrewViewModel`, `StateFlow`)
- **Networking**: Retrofit + Moshi + OkHttp (`AuthInterceptor` & `TokenAuthenticator` otomatis untuk JWT Access Token 15 menit & Refresh Token 7 hari)
- **Penyimpanan Lokal**: Jetpack DataStore Preferences (token sesi & konfigurasi Server URL) + Internal File Storage (`filesDir/brew_exports/*.txt`) — **tanpa Room Database**

## 5 Fitur Utama (CRUDS Penuh)

1. **Autentikasi, Otorisasi (`ROLE_USER` vs `Guest`) & Profil (`Users`)**: Register (+ auto-seed 3 metode V60 di backend), Login JWT, Read/Update profil (termasuk pengosongan kolom opsional), Delete Account permanen, validasi input (Email, Password huruf+angka, Konfirmasi Password, Nomor Telepon, URL Server).
2. **Katalog Biji Kopi (`CoffeeBeans`)**: Create, Read, Update, Delete, Search berdasarkan nama biji/origin + filter roast level.
3. **Teknik & Metode Seduh V60 (`BrewMethods`)**: Create, Read, Update, Delete (dengan dialog konfirmasi keamanan), Search berdasarkan nama metode.
4. **Kalkulator Presisi & Logbook Seduh (`BrewLogs`)**: Kalkulasi volume air otomatis & *real-time* (`<100ms`, mendukung mode luring/offline), Create logbook, Read riwayat, Update rating & flavor notes, Delete logbook, Search berdasarkan biji kopi/tanggal.
5. **Penyimpanan Berkas Lokal (`.txt`)**: Ekspor ringkasan logbook & hasil kalkulator ke `.txt`, baca isi dokumen, sunting/tambah catatan, hapus berkas, serta pencarian nama/isi berkas secara luring.

## Status Fitur

| Fitur | Entitas | Status |
|---|---|---|
| Autentikasi, Otorisasi & Profil | `Users` | Selesai |
| Katalog Biji Kopi | `CoffeeBeans` | Selesai |
| Teknik & Metode Seduh V60 | `BrewMethods` | Selesai |
| Kalkulator Presisi & Logbook | `BrewLogs` | Selesai |
| Penyimpanan Berkas Lokal (`.txt`) | Internal storage | Selesai |

## Konfigurasi Menjalankan Aplikasi

0. Build dari terminal (Gradle wrapper sudah disertakan):
   ```bash
   ./gradlew assembleDebug
   ```
   APK dihasilkan di `app/build/outputs/apk/debug/app-debug.apk`.
1. Jalankan server backend [`0018_API_BrewRatio`](https://github.com/05derek/0018_API_BrewRatio) (Node.js/Express.js di port `3000`) dan PostgreSQL (port `5432`).
2. Jalankan aplikasi Android ini melalui Android Studio (Emulator atau perangkat fisik).
3. Pada layar **Login** atau **Profil**, gunakan tombol **Server API** untuk memastikan URL backend sesuai:
   - Emulator Android: `http://10.0.2.2:3000/` (default)
   - Perangkat Fisik (HP): `http://<IP_LAN_KOMPUTER>:3000/`

## Log Progress Mingguan (GitHub)

> Catat setiap pembaruan progres mingguan di sini sebelum melakukan commit bertahap (minimal 30 commit pada repositori `0018_BrewRatio`).

- [x] **Minggu 1**: Setup proyek Android Jetpack Compose, tema kopi glassmorphism, tipografi & ikon adaptif
- [x] **Minggu 2**: Integrasi Retrofit, Moshi, DataStore, AuthInterceptor & Refresh Token Authenticator
- [x] **Minggu 3**: Implementasi layar Welcome, Login, Register, Profil & Validasi Form
- [x] **Minggu 4**: Implementasi CRUDS Katalog Biji Kopi, Metode Seduh V60, Kalkulator Real-Time, Logbook & Ekspor Lokal `.txt`
- [x] **Minggu 5**: Audit kesesuaian terhadap SRS v1.0, penyesuaian `minSdk` ke API 26, perapian dependensi, dan penambahan Gradle wrapper agar proyek dapat di-build setelah `git clone`
- [x] **Minggu 6 (13 Des)**: Penyelesaian konfigurasi build (Gradle wrapper, `minSdk` 26), resource aplikasi (manifest, ikon launcher adaptif, aset gambar UI), lapisan tema (warna, tipografi, Material 3), dan lapisan data (model API, service Retrofit, NetworkModule + interceptor JWT, DataStore token, file storage, `AuthRepository`) — 19 commit
- [x] **Minggu 7 (20 Des)**: Lapisan MVVM (`AuthViewModel`, `BrewViewModel`), seluruh layar UI (Welcome, Login/Register, Home, Kalkulator V60, Katalog Biji Kopi, Metode Seduh, Logbook, Berkas Lokal, Profil), navigasi + entry point, unit/instrumented test (7 test lolos), font kustom, dan perbaikan validasi nama — 17 commit; seluruh 34 irisan selesai
