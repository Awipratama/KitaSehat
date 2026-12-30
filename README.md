# KitaSehat

Aplikasi pencatatan data kesehatan posyandu desa. Kader mencatat hasil pemeriksaan bulanan warga lewat aplikasi Android, dan data disimpan melalui REST API Laravel.

> Proyek kuliah Pemrograman Berorientasi Objek (IF23U1411), Universitas Primakara. Masih dalam pengembangan dan **belum untuk data warga asli**.

## Fitur

- Login dan logout dengan token (Laravel Sanctum)
- Data warga
- Jadwal kegiatan posyandu
- Pemeriksaan balita, remaja, ibu hamil, dan lansia, beserta riwayatnya
- Tindak lanjut hasil pemeriksaan
- Hak akses per peran dan per posyandu, diperiksa di server

## Teknologi

| Bagian | Teknologi |
|---|---|
| Android | Java, XML, Retrofit 2.11 (minSdk 24, targetSdk 34) |
| Build | Gradle 9.1, Android Gradle Plugin 9.0.1 |
| Backend | PHP 8.3+, Laravel 13, Sanctum 4 |
| Database | MySQL |

## Struktur

```
KitaSehat/
├── kitasehat-android/   Aplikasi Android
├── kitasehat-api/       REST API Laravel
└── documentation/       UML, ERD, dan laporan
```

## Menjalankan

### Prasyarat

PHP 8.3+, Composer, MySQL (misalnya lewat Laragon), JDK 17+, Android SDK, dan HP Android dengan USB debugging.

### 1. Backend

Buat database kosong bernama `kitasehat`, lalu:

```bash
git clone https://github.com/Awipratama/KitaSehat.git
cd KitaSehat/kitasehat-api
composer install
cp .env.example .env
php artisan key:generate
```

Ubah bagian berikut di `.env` (contoh bawaan memakai SQLite):

```env
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3306
DB_DATABASE=kitasehat
DB_USERNAME=root
DB_PASSWORD=
SESSION_DRIVER=file
```

```bash
php artisan migrate --seed
php artisan serve
```

API berjalan di `http://127.0.0.1:8000/api`.

### 2. Android (lewat USB)

```bash
adb reverse tcp:8000 tcp:8000
cd kitasehat-android
./gradlew installDebug
```

Di PowerShell gunakan `.\gradlew installDebug`.

### 3. Tanpa kabel USB (ngrok)

```bash
ngrok http 127.0.0.1:8000
```

Ganti `BASE_URL` di `kitasehat-android/app/src/main/java/com/kitasehat/app/network/ApiClient.java`, lalu pasang ulang aplikasi:

```java
public static final String BASE_URL = "https://domain-kamu.ngrok-free.app/api/";
```

Alamat harus berakhiran `/api/`.

## Akun uji

Dibuat oleh seeder, semuanya memakai kata sandi `password`.

| Email | Peran | Hak akses |
|---|---|---|
| `kader1@kitasehat.test` | Kader | Baca, tambah, koreksi (posyandu sendiri) |
| `kader2@kitasehat.test` | Kader | Sama, posyandu lain |
| `puskesmas@kitasehat.test` | Petugas puskesmas | Baca, koreksi, hapus (semua posyandu) |
| `admin@kitasehat.test` | Admin | Saat ini hanya login dan lihat profil |

> **Peringatan:** ganti semua kata sandi sebelum membuka server ke internet (termasuk lewat ngrok), dan atur `APP_DEBUG=false`.

## Keterbatasan

- Belum ada mode offline, notifikasi, laporan rekap, dan kelola akun.
- Belum ada pengujian otomatis khusus KitaSehat.
- Rentang nilai pemeriksaan belum diverifikasi dengan pedoman resmi posyandu.
- `kelamin` warga masih bisa diubah setelah ia punya pemeriksaan ibu hamil.

## Dokumentasi

- [Dokumentasi backend](kitasehat-api/README-backend.md): database, endpoint, dan aturan validasi
- [UML dan ERD](documentation/)

## Pengembang

I Made Widia Pratama (2501020008), Kelas MLM1, Informatika, Universitas Primakara.
