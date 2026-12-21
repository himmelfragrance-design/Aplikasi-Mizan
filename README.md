# Mizan — Aplikasi Android Native (Kotlin + Jetpack Compose)

Aplikasi Android native yang mengganti **Lock Screen**, **Wallpaper Utama**, **Widget 4×3**, dan **AMOLED Desk Screen Saver** secara otomatis di latar belakang berdasarkan 500 kutipan shahih (Al-Qur'an, Hadits Shahih Bukhari/Muslim, dan Sirah Shahih) mengikuti ritme waktu sholat — tanpa perlu memilih konten manual atau konfirmasi tiap kali berganti.

## Cara Menghasilkan File `.apk` Siap Pasang di HP

### Opsi A — Tanpa Install Android Studio (Otomatis via GitHub Actions, ~3 Menit)
1. Buat repository baru di [GitHub](https://github.com/new) (boleh **Private**).
2. Ekstrak file `.zip` ini, lalu unggah seluruh isi foldernya ke repository tersebut.
3. Buka tab **Actions** → pilih workflow **Build Mizan Android APK** → klik **Run workflow** (atau otomatis jalan saat push ke `main`).
4. Setelah selesai (~3 menit), unduh artefak **Mizan-debug-apk** (`app-debug.apk`), pindahkan ke HP Android Anda, lalu ketuk untuk menginstal.

### Opsi B — Lewat Android Studio (Lokal di PC/Laptop)
1. Ekstrak folder ini dan buka di **Android Studio (Jellyfish / Ladybug atau lebih baru)**.
2. Tunggu Gradle Sync selesai.
3. Klik menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. File `.apk` siap pasang berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Cara Menggunakan Setelah Terinstal di HP
- **Lock Screen & Wallpaper Otomatis:** Aktifkan sakelar di beranda Mizan; `WorkManager` akan memperbarui wallpaper & lock screen otomatis di latar belakang setiap 3 jam mengikuti jadwal sholat tanpa popup konfirmasi.
- **Widget 4×3:** Tekan lama layar utama Android → **Widget** → pilih **Mizan (4×3)**.
- **AMOLED Desk Screen Saver:** Ketuk tombol **Aktifkan Screen Saver AMOLED** di dalam aplikasi → pilih **Mizan AMOLED Screen Saver** di setelan Penghemat Layar Android.
