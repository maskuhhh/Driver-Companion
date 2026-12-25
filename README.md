# Driver Companion V1.0.1

Aplikasi Android pendamping untuk pencatatan order/pengeluaran dan GPS tracking yang disimpan lokal.

## Build APK tanpa Android Studio

Project ini menyertakan GitHub Actions workflow di `.github/workflows/build-apk.yml`.

1. Buat repository GitHub baru.
2. Upload seluruh isi folder `DriverCompanion` ke repository (pastikan folder `.github` ikut ter-upload).
3. Buka tab **Actions** dan izinkan workflow berjalan jika diminta.
4. Pilih workflow **Build Driver Companion APK**, lalu tekan **Run workflow**.
5. Setelah selesai, buka hasil run dan unduh artifact **Driver-Companion-debug-APK**.
6. Ekstrak ZIP artifact, lalu pasang `app-debug.apk` di HP OPPO.

Build ini menggunakan Android SDK 35 dan menghasilkan APK debug untuk pengujian. Ini belum berarti aplikasi sudah diuji pada OPPO Reno 15 / Android 17.

## Catatan fitur
- Data order dan pengeluaran dicatat manual; aplikasi tidak mengambil data dari server Shopee.
- GPS tracking memerlukan izin lokasi dan notifikasi yang sesuai.
- Peta Google Maps, heatmap lanjutan, dan floating widget belum termasuk pada versi ini.
