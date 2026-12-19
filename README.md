# Coding Test - Maulana Yusuf

Aplikasi Android untuk login lokal, membaca post dari JSONPlaceholder, dan menyimpan post pilihan sebagai bookmark.

## Halaman Login

- Form menerima username dan password. Login berhasil jika kedua field tidak kosong; aplikasi tidak mengautentikasi akun ke backend.
- Setelah login berhasil, aplikasi membuka Dashboard.
- Halaman menggunakan root `RelativeLayout`.
- Username disimpan dalam sesi terenkripsi; password tidak disimpan.

## Halaman Dashboard

- Mengambil daftar post dari API publik `https://jsonplaceholder.typicode.com/posts` menggunakan Retrofit.
- Setiap item menampilkan gambar dummy dari `https://picsum.photos/id/{id}/200/200`, title dan body dari response, serta tombol bookmark.
- Username yang dimasukkan saat login tampil sebagai nama profil.
- Halaman menggunakan root `ConstraintLayout`. Tarik daftar post ke bawah untuk memuat ulang.

## Halaman Bookmark

- Menampilkan post yang telah dibookmark dari Dashboard.
- Bookmark disimpan secara lokal dengan Room dan tetap tersedia setelah aplikasi ditutup. Halaman menggunakan root `LinearLayout`.

## Sesi dan navigasi

- Sesi berakhir setelah 180 detik tanpa interaksi. Aplikasi memeriksa kembali batas waktu saat Home dibuka atau dilanjutkan.
- Tombol di toolbar berpindah antara Dashboard dan Bookmark. Tombol logout menghapus sesi dan kembali ke halaman login.

## Struktur source

- `MainActivity` memilih halaman awal berdasarkan status sesi.
- `ui/login` berisi halaman login dan `LoginPresenter` untuk validasi input.
- `ui/home` berisi `HomeActivity`, `HomePresenter`, kontrak tampilan, dan state Dashboard serta Bookmark.
- `ui/dashboard` dan `ui/bookmark` berisi fragment untuk masing-masing halaman.
- `ui/posts` berisi adapter daftar post yang dipakai bersama.
- `data/remote` berisi Retrofit API JSONPlaceholder; `data/model` berisi model post.
- `data/local` berisi Room database, entity, dan operasi bookmark.
- `data/preferences` menyimpan status login, username, dan waktu interaksi terakhir dengan EncryptedSharedPreferences.

## Persyaratan

- Android Studio dan Android SDK Platform 36.
- JDK 17. Gradle Wrapper menggunakan Gradle 8.14.9.
- Emulator atau perangkat Android dengan API 24 atau lebih baru.
- Koneksi internet untuk mengunduh dependency saat build dan mengambil post serta gambar saat aplikasi berjalan.

## Build dan jalankan

Clone repositori dan masuk ke direktori proyek:

```bash
git clone https://github.com/mayudevID/coding-test-maulana-yusuf.git
cd coding-test-maulana-yusuf
```

Buka direktori proyek di Android Studio, atau buat APK debug dari terminal.

Di macOS atau Linux:

```bash
./gradlew :app:assembleDebug
```

Di Windows:

```bat
gradlew.bat :app:assembleDebug
```

## Test

Unit test JUnit mencakup validasi login, username yang dipangkas, dan pemilihan halaman awal berdasarkan status sesi. Espresso memeriksa pesan validasi untuk form kosong dan penyimpanan sesi saat login.

Jalankan unit test di komputer:

```bash
./gradlew :app:testDebugUnitTest
```

Pastikan emulator atau perangkat terhubung dan muncul dengan status `device`:

```bash
adb devices
```

Jalankan test Espresso:

```bash
./gradlew :app:connectedDebugAndroidTest
```

Untuk menjalankan kedua suite saat emulator tersambung:

```bash
./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest
```
