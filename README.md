# KK Score — Android starter

Starter project Android native dengan Kotlin + Jetpack Compose.

## Status saat ini
- UI Android dark mode.
- Contoh jadwal dummy untuk beberapa kompetisi.
- Estimasi dasar skor, 1X2, Over 2.5, BTTS, dan total corner dari angka contoh.
- Belum terhubung ke API pertandingan; angka yang tampil adalah DEMO, bukan prediksi pertandingan nyata.
- Belum ada prediksi babak pertama dan Over/Under corner di mesin demo ini; akan ditambahkan setelah data provider dipilih.

## Cara build APK tanpa PC (melalui HP)
1. Buat akun GitHub dan repository baru bernama `KKScore`.
2. Upload seluruh isi folder ZIP ini ke repository (bukan folder pembungkusnya).
3. Buka tab **Actions** dan jalankan workflow **Build Android APK**.
4. Setelah selesai, buka hasil run dan unduh artifact `Football-AI-Predictor-debug`.
5. Ekstrak ZIP artifact, lalu instal `app-debug.apk` di Android. Izinkan instalasi dari sumber tersebut bila Android meminta.

Untuk build lokal, buka project di Android Studio lalu jalankan `gradle assembleDebug`. APK debug berada di `app/build/outputs/apk/debug/`.

## Rencana integrasi data
Gunakan backend (misalnya service kecil di server) untuk menyimpan API key dan mengambil fixtures/statistik. Jangan menaruh API key rahasia langsung di APK. Setiap kompetisi perlu dicek cakupan statistik corner dan data historisnya sebelum diaktifkan.

## Peringatan
Aplikasi ini untuk analisis olahraga. Semua persentase adalah estimasi statistik, bukan jaminan hasil pertandingan atau keuntungan taruhan.
