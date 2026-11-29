# Santap

[![Android CI](https://github.com/jeffrymahbuubi-dicoding/Santap-Android/actions/workflows/ci.yml/badge.svg)](https://github.com/jeffrymahbuubi-dicoding/Santap-Android/actions/workflows/ci.yml)

Santap adalah aplikasi Android untuk menjelajahi daftar restoran dari Restaurant API Dicoding
(`https://restaurant-api.dicoding.dev/`, tanpa API key). Aplikasi ditulis dengan Kotlin, dibagi ke dalam tiga modul,
dan setiap perubahan diperiksa otomatis oleh GitHub Actions.

## Fitur

- **Beranda**: daftar restoran, pencarian, dan tarik untuk menyegarkan.
- **Detail**: gambar, deskripsi, kategori, menu, ulasan pelanggan, dan tombol "Bagikan restoran".
- **Favorit**: daftar restoran favorit yang tersimpan di perangkat. Fitur ini berada di modul dinamis `favorite`
  yang dimuat saat dibutuhkan.

## Struktur modul

| Modul | Isi |
|---|---|
| `app` | Layar, ViewModel, navigasi (Navigation Component + Safe Args), tema Material 3 |
| `core` | Data (Retrofit, Room, repository), domain, injeksi Koin, keamanan data |
| `favorite` | Dynamic feature untuk layar Favorit |

Pustaka utama: Retrofit, OkHttp, Room, Koin, Glide, Navigation Component, Kotlin Coroutines dan Flow.

## Menjalankan proyek

Prasyarat: Android Studio versi terbaru yang mendukung Android Gradle Plugin 9.5.1 (JDK bawaan Android Studio
sudah cukup) dan koneksi internet untuk mengunduh dependensi serta memuat data restoran.

1. Buka folder proyek ini di Android Studio dan tunggu sinkronisasi Gradle selesai.
2. Pilih konfigurasi `app`, lalu klik Run pada emulator atau perangkat (minSdk 24). Konfigurasi `app` ikut
   memasang modul `favorite`.

Perintah Gradle yang sama dengan yang dijalankan CI:

```
./gradlew ktlintCheck
./gradlew lintDebug
./gradlew testDebugUnitTest
./gradlew createDebugUnitTestCoverageReport
./gradlew assembleDebug assembleRelease
```

Di Windows gunakan `gradlew.bat`.

## Continuous Integration

Workflow `Android CI` (`.github/workflows/ci.yml`) berjalan pada setiap push ke `main`, setiap pull request, dan
dapat dijalankan manual. Langkah-langkahnya berurutan dalam satu job:

1. **Code style (ktlint)**: `ktlintCheck` memeriksa gaya penulisan seluruh kode Kotlin.
2. **Android Lint**: `lintDebug` menghasilkan laporan lint.
3. **Performance issues gate**: gagal bila laporan lint memuat isu kategori Performance.
4. **Unit test**: `testDebugUnitTest`.
5. **Code coverage**: laporan JaCoCo; persentase line dan branch per modul ditulis ke ringkasan run.
6. **Build APK**: `assembleDebug` dan `assembleRelease`.
7. **Upload APK** dan **Upload reports**: APK debug serta laporan lint, test, dan coverage tersedia sebagai artifact run.

Workflow `CodeQL` (`.github/workflows/codeql.yml`) menjalankan analisis keamanan statis untuk Java dan Kotlin.

## Keamanan

- **Obfuscation dan shrinking**: build release memakai R8 (`isMinifyEnabled = true`) dengan aturan keep di
  `core/consumer-rules.pro`.
- **Database terenkripsi**: Room memakai SQLCipher. Passphrase dibuat acak pada peluncuran pertama dan disimpan
  terenkripsi dengan kunci di Android Keystore; tidak ada passphrase yang tertulis di kode.
- **Certificate pinning**: koneksi ke server dipasangi pin melalui `CertificatePinner` OkHttp dan
  `network_security_config.xml`; lalu lintas cleartext dilarang.
- **LeakCanary**: terpasang pada build debug untuk mendeteksi memory leak.
- **Backup**: file database dan kunci dikecualikan dari backup dan transfer perangkat.

Tidak ada rahasia (API key, keystore, atau kredensial) di dalam repositori ini.
