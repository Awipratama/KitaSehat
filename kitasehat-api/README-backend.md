# KitaSehat — Dokumentasi Backend

Backend REST API untuk **KitaSehat**, aplikasi pencatatan data kesehatan posyandu desa yang dipakai kader untuk mencatat hasil pemeriksaan bulanan warga. Backend ini melayani aplikasi Android (Java, XML) dan dibangun dengan Laravel.

> Cakupan saat ini: **fitur untuk petugas** (kader, petugas puskesmas, admin). Warga tidak memiliki akun; mereka hanya menjadi **objek data** yang dicatat oleh kader.

## Daftar Isi

1. [Teknologi](#1-teknologi)
2. [Struktur Repository](#2-struktur-repository)
3. [Instalasi dan Menjalankan](#3-instalasi-dan-menjalankan)
4. [Database](#4-database)
5. [Peran dan Hak Akses](#5-peran-dan-hak-akses)
6. [Autentikasi](#6-autentikasi)
7. [Referensi Endpoint](#7-referensi-endpoint)
8. [Aturan Validasi dan Bisnis](#8-aturan-validasi-dan-bisnis)
9. [Format Respons dan Error](#9-format-respons-dan-error)
10. [Akun dan Data Uji](#10-akun-dan-data-uji)
11. [Panduan Pengujian Manual](#11-panduan-pengujian-manual)
12. [Keputusan Desain](#12-keputusan-desain)
13. [Keterbatasan dan Rencana Pengembangan](#13-keterbatasan-dan-rencana-pengembangan)
14. [Pemecahan Masalah](#14-pemecahan-masalah)
15. [Catatan Keamanan](#15-catatan-keamanan)

---

## 1. Teknologi

| Komponen    | Keterangan                                                                                  |
| ----------- | ------------------------------------------------------------------------------------------- |
| Framework   | Laravel (dibuat dengan `composer create-project laravel/laravel`, versi 11 atau lebih baru) |
| Bahasa      | PHP 8.2 atau lebih baru                                                                     |
| Database    | MySQL (lewat Laragon), database `kitasehat`                                                 |
| Autentikasi | Laravel Sanctum (token Bearer)                                                              |
| Klien       | Aplikasi Android (Java, XML)                                                                |

## 2. Struktur Repository

Backend dan Android berada dalam satu repository (monorepo):

```
kitasehat/
├── kitasehat-api/        <- proyek Laravel (dokumen ini)
├── kitasehat-android/    <- proyek Android
├── .gitattributes
└── README.md
```

File penting di dalam `kitasehat-api`:

```
app/
├── Http/
│   ├── Controllers/
│   │   ├── Api/
│   │   │   ├── AuthController.php
│   │   │   ├── WargaController.php
│   │   │   ├── KegiatanController.php
│   │   │   ├── PemeriksaanController.php
│   │   │   └── TindakLanjutController.php
│   │   └── Concerns/ScopesToPosyandu.php   <- pembatasan akses per posyandu
│   └── Middleware/
│       ├── EnsureRole.php                  <- alias `peran`
│       └── EnsureAktif.php                 <- alias `aktif`
└── Models/                                 <- 10 model (lihat bagian 4)
bootstrap/app.php                           <- alias middleware dan error JSON
database/
├── migrations/                             <- 10 migration + migration Sanctum
└── seeders/                                <- Posyandu, User, ContohData
routes/api.php                              <- seluruh rute API
```

## 3. Instalasi dan Menjalankan

### Prasyarat

PHP 8.2+, Composer, MySQL (Laragon sudah menyediakan ketiganya), dan database kosong bernama `kitasehat`.

### Langkah

1. **Buat proyek Laravel**
    ```bash
    cd C:\laragon\www\kitasehat
    composer create-project laravel/laravel kitasehat-api
    cd kitasehat-api
    ```
2. **Pasang API dan Sanctum**
    ```bash
    php artisan install:api
    ```
3. **Hapus migration `users` bawaan Laravel**
    ```
    database/migrations/0001_01_01_000000_create_users_table.php
    ```
    Tabel `users` proyek ini punya kolom berbeda (`id_users`, `nama`, `peran`, dst.), sehingga bentrok bila file bawaan dibiarkan. Hapus juga `database/factories/UserFactory.php`.
4. **Salin kode proyek** (migration, model, controller, middleware, seeder, `routes/api.php`, `bootstrap/app.php`) ke folder yang bersesuaian.
5. **Atur `.env`**

    ```env
    DB_CONNECTION=mysql
    DB_HOST=127.0.0.1
    DB_PORT=3306
    DB_DATABASE=kitasehat
    DB_USERNAME=root
    DB_PASSWORD=

    SESSION_DRIVER=file
    ```

    `DB_CONNECTION=mysql` wajib: bawaan Laravel baru adalah `sqlite`. `SESSION_DRIVER=file` diperlukan karena tabel `sessions` tidak dibuat.

6. **Migrasi dan isi data awal**
    ```bash
    php artisan config:clear
    php artisan migrate:fresh --seed
    ```
    > `migrate:fresh` **menghapus semua tabel** di database tujuan. Jangan dijalankan pada database yang berisi data nyata.
7. **Jalankan server**
    ```bash
    php artisan serve
    ```
    API tersedia di `http://127.0.0.1:8000/api`.

### Menghubungkan aplikasi Android

Untuk HP fisik lewat USB:

```bash
adb reverse tcp:8000 tcp:8000
```

Lalu pakai `http://127.0.0.1:8000/api/` sebagai base URL di Retrofit. Karena memakai `http` (bukan `https`), aplikasi Android perlu mengizinkan cleartext traffic selama pengembangan.

### Memeriksa instalasi

```bash
php artisan db:show                  # harus menampilkan MySQL dan database kitasehat
php artisan migrate:status           # semua migration berstatus Ran
php artisan route:list --path=api    # harus ada 23 rute, tanpa /register
```

## 4. Database

### Diagram relasi

```mermaid
erDiagram
    POSYANDU |o--o{ USERS : "petugas"
    POSYANDU ||--o{ WARGA : "memiliki"
    POSYANDU ||--o{ KEGIATAN : "menyelenggarakan"
    KEGIATAN ||--o{ PEMERIKSAAN : "berisi"
    WARGA ||--o{ PEMERIKSAAN : "diperiksa"
    USERS ||--o{ PEMERIKSAAN : "mencatat"
    PEMERIKSAAN ||--o| PEMERIKSAAN_BALITA : "detail"
    PEMERIKSAAN ||--o| PEMERIKSAAN_REMAJA : "detail"
    PEMERIKSAAN ||--o| PEMERIKSAAN_IBU_HAMIL : "detail"
    PEMERIKSAAN ||--o| PEMERIKSAAN_LANSIA : "detail"
    PEMERIKSAAN ||--o{ TINDAK_LANJUT : "memiliki"
```

### Tabel

Nama kolom mengikuti ERD (`id_users`, `nama`, dst.). Karena kunci utamanya bukan `id`, setiap model mendeklarasikan `$primaryKey` dan relasi dengan nama kolom yang eksplisit.

**`posyandu`**

| Kolom       | Tipe             | Keterangan |
| ----------- | ---------------- | ---------- |
| id_posyandu | PK               |            |
| nama        | string           |            |
| desa        | string           |            |
| alamat      | string, nullable |            |

**`users`** (akun petugas)

| Kolom       | Tipe         | Keterangan                                                   |
| ----------- | ------------ | ------------------------------------------------------------ |
| id_users    | PK           |                                                              |
| nama        | string       |                                                              |
| email       | string, unik |                                                              |
| password    | string       | di-hash                                                      |
| peran       | enum         | `admin`, `petugas_puskesmas`, `kader`                        |
| id_posyandu | FK, nullable | `null` untuk admin dan petugas puskesmas. `restrictOnDelete` |
| aktif       | boolean      | default `true`; akun nonaktif ditolak                        |

**`kegiatan`**

| Kolom       | Tipe             | Keterangan                                |
| ----------- | ---------------- | ----------------------------------------- |
| id_kegiatan | PK               |                                           |
| id_posyandu | FK               |                                           |
| tanggal     | date             |                                           |
| jenis       | enum             | `balita`, `remaja`, `ibu_hamil`, `lansia` |
| keterangan  | string, nullable |                                           |

**`warga`**

| Kolom       | Tipe                       | Keterangan                                    |
| ----------- | -------------------------- | --------------------------------------------- |
| id_warga    | PK                         |                                               |
| id_posyandu | FK                         |                                               |
| nik         | string(16), nullable, unik | nullable karena balita sering belum punya NIK |
| nama        | string                     |                                               |
| tgl_lahir   | date                       |                                               |
| kelamin     | enum                       | `laki_laki`, `perempuan`                      |
| alamat      | string, nullable           |                                               |

**`pemeriksaan`**

| Kolom          | Tipe           | Keterangan                                                |
| -------------- | -------------- | --------------------------------------------------------- |
| id_pemeriksaan | PK             |                                                           |
| id_kegiatan    | FK             |                                                           |
| id_warga       | FK             |                                                           |
| id_users       | FK             | petugas pencatat; tidak bisa dihapus selama punya catatan |
| kategori       | enum           | sama dengan `jenis` kegiatan                              |
| berat_badan    | decimal(5,2)   | kg                                                        |
| tinggi_badan   | decimal(5,1)   | cm                                                        |
| catatan        | text, nullable |                                                           |

Batasan unik gabungan: `(id_kegiatan, id_warga)`, satu warga hanya diperiksa sekali per kegiatan.

**Tabel detail** (relasi 1:1 dengan `pemeriksaan`, `id_pemeriksaan` unik, ikut terhapus saat pemeriksaan dihapus)

| Tabel                   | Kolom                                                                                        |
| ----------------------- | -------------------------------------------------------------------------------------------- |
| `pemeriksaan_balita`    | lingkar_kepala (nullable), lingkar_lengan (nullable)                                         |
| `pemeriksaan_remaja`    | lingkar_lengan, lingkar_perut, gula_darah (nullable, mg/dL)                                  |
| `pemeriksaan_ibu_hamil` | usia_kehamilan (minggu), tekanan_sistolik, tekanan_diastolik, lingkar_lengan_atas (nullable) |
| `pemeriksaan_lansia`    | tekanan_sistolik, tekanan_diastolik, gula_darah (nullable, mg/dL)                            |

Kolom lingkar bertipe `decimal(4,1)` (cm); tekanan darah dalam mmHg (bilangan bulat).

**`tindak_lanjut`**

| Kolom            | Tipe | Keterangan                                                      |
| ---------------- | ---- | --------------------------------------------------------------- |
| id_tindak_lanjut | PK   |                                                                 |
| id_pemeriksaan   | FK   | tidak unik: satu pemeriksaan boleh punya beberapa tindak lanjut |
| deskripsi        | text |                                                                 |
| status           | enum | `belum` (default), `proses`, `selesai`                          |
| tanggal          | date |                                                                 |

Semua tabel memiliki `created_at` dan `updated_at`. Tabel `personal_access_tokens` berasal dari Sanctum.

### Perilaku penghapusan

Relasi ke `posyandu`, `kegiatan`, `warga`, dan `users` memakai `restrictOnDelete` agar data kesehatan tidak terhapus berantai. Hanya tabel detail dan `tindak_lanjut` yang ikut terhapus bersama `pemeriksaan` (`cascadeOnDelete`).

## 5. Peran dan Hak Akses

| Peran               | Cakupan data                  | Hak                                  |
| ------------------- | ----------------------------- | ------------------------------------ |
| `kader`             | **Hanya posyandunya sendiri** | Baca, **tambah**, dan koreksi        |
| `petugas_puskesmas` | Semua posyandu                | Baca, koreksi, dan **hapus**         |
| `admin`             | —                             | Untuk saat ini hanya login dan `/me` |

Aturan penting:

- Kader wajib punya `id_posyandu`. Jika kosong, semua permintaan data ditolak dengan 403.
- Data milik posyandu lain dijawab **404** (bukan 403), sehingga keberadaannya tidak bisa ditebak.
- Pembatasan ini dilakukan di **server** pada setiap permintaan. Pembagian tampilan di aplikasi Android hanya kosmetik.

Pembatasan diterapkan lewat dua middleware (alias didaftarkan di `bootstrap/app.php`):

- `peran:kader,petugas_puskesmas`, hanya peran yang disebut yang lolos.
- `aktif`, akun dengan `aktif = false` ditolak (403) dan tokennya dicabut.

## 6. Autentikasi

- Tidak ada register publik. Akun dibuat lewat seeder (nantinya oleh admin).
- Login mengembalikan token Sanctum. Setiap permintaan berikutnya wajib membawa:

```
Accept: application/json
Authorization: Bearer <token>
```

- Login dibatasi **5 percobaan per menit**.
- Pesan "akun tidak aktif" hanya muncul setelah kata sandi benar, agar status akun tidak bisa diintip orang lain.
- Token secara bawaan **tidak kedaluwarsa**. Disarankan mengisi `'expiration'` di `config/sanctum.php` (misalnya `10080` menit = 7 hari).

## 7. Referensi Endpoint

Base URL: `http://127.0.0.1:8000/api`. Total **23 endpoint**.

Singkatan peran: **K** = kader, **P** = petugas puskesmas.

### Autentikasi

| Method | Path      | Akses         | Keterangan                                          |
| ------ | --------- | ------------- | --------------------------------------------------- |
| POST   | `/login`  | publik        | `email`, `password` menghasilkan `token` dan `user` |
| POST   | `/logout` | semua petugas | Mencabut token saat ini                             |
| GET    | `/me`     | semua petugas | Profil dan posyandu                                 |

### Warga

| Method | Path          | Akses | Keterangan                                                          |
| ------ | ------------- | ----- | ------------------------------------------------------------------- |
| GET    | `/warga`      | K, P  | `?search=` (nama atau NIK), `?id_posyandu=` (hanya P), `?per_page=` |
| GET    | `/warga/{id}` | K, P  |                                                                     |
| POST   | `/warga`      | K     | `nik?`, `nama`, `tgl_lahir`, `kelamin`, `alamat?`                   |
| PUT    | `/warga/{id}` | K, P  | Field sama; posyandu tidak bisa dipindah                            |
| DELETE | `/warga/{id}` | P     | 409 jika sudah punya pemeriksaan                                    |

### Kegiatan

| Method | Path                   | Akses | Keterangan                                                                              |
| ------ | ---------------------- | ----- | --------------------------------------------------------------------------------------- |
| GET    | `/kegiatan/berikutnya` | K, P  | Jadwal terdekat mulai hari ini (`data` bisa `null`)                                     |
| GET    | `/kegiatan`            | K, P  | `?jenis=`, `?tanggal_dari=`, `?tanggal_sampai=`, `?urut=asc`, `?id_posyandu=` (hanya P) |
| GET    | `/kegiatan/{id}`       | K, P  | Termasuk `pemeriksaan_count`                                                            |
| POST   | `/kegiatan`            | K     | `tanggal`, `jenis`, `keterangan?`                                                       |
| PUT    | `/kegiatan/{id}`       | K, P  | 409 bila mengubah `jenis` padahal sudah ada pemeriksaan                                 |
| DELETE | `/kegiatan/{id}`       | P     | 409 jika sudah punya pemeriksaan                                                        |

### Pemeriksaan

| Method | Path                | Akses | Keterangan                                                               |
| ------ | ------------------- | ----- | ------------------------------------------------------------------------ |
| GET    | `/pemeriksaan`      | K, P  | `?id_kegiatan=`, `?id_warga=`, `?kategori=`                              |
| GET    | `/pemeriksaan/{id}` | K, P  | Lengkap dengan `kegiatan`, `warga`, `petugas`, `detail`, `tindak_lanjut` |
| POST   | `/pemeriksaan`      | K     | Lihat contoh di bawah                                                    |
| PUT    | `/pemeriksaan/{id}` | K, P  | Ukuran dan `detail`; warga, kegiatan, dan kategori tidak berubah         |
| DELETE | `/pemeriksaan/{id}` | P     | Detail dan tindak lanjut ikut terhapus                                   |

### Tindak lanjut

| Method | Path                              | Akses | Keterangan                                          |
| ------ | --------------------------------- | ----- | --------------------------------------------------- |
| GET    | `/tindak-lanjut`                  | K, P  | `?status=belum`, `proses`, atau `selesai`           |
| POST   | `/pemeriksaan/{id}/tindak-lanjut` | K, P  | `deskripsi`, `tanggal`, `status?` (default `belum`) |
| PUT    | `/tindak-lanjut/{id}`             | K, P  | `deskripsi`, `status`, `tanggal`                    |
| DELETE | `/tindak-lanjut/{id}`             | K, P  |                                                     |

### Contoh: login

Permintaan:

```json
{ "email": "kader1@kitasehat.test", "password": "password" }
```

Respons 200:

```json
{
    "message": "Login berhasil.",
    "token": "1|abc...",
    "user": {
        "id_users": 3,
        "nama": "Ni Putu Sarah Putri",
        "email": "kader1@kitasehat.test",
        "peran": "kader",
        "id_posyandu": 1,
        "posyandu": {
            "id_posyandu": 1,
            "nama": "Posyandu Br. Badung Lukluk",
            "desa": "Badung Lukluk"
        }
    }
}
```

### Contoh: mencatat pemeriksaan balita

`POST /pemeriksaan`

```json
{
    "id_kegiatan": 1,
    "id_warga": 1,
    "kategori": "balita",
    "berat_badan": 10.5,
    "tinggi_badan": 78.0,
    "catatan": "Anak aktif",
    "detail": { "lingkar_kepala": 46.5, "lingkar_lengan": 14.0 }
}
```

Isi `detail` per kategori:

| Kategori  | Wajib                                                     | Opsional                           |
| --------- | --------------------------------------------------------- | ---------------------------------- |
| balita    | —                                                         | `lingkar_kepala`, `lingkar_lengan` |
| remaja    | `lingkar_lengan`, `lingkar_perut`                         | `gula_darah`                       |
| ibu_hamil | `usia_kehamilan`, `tekanan_sistolik`, `tekanan_diastolik` | `lingkar_lengan_atas`              |
| lansia    | `tekanan_sistolik`, `tekanan_diastolik`                   | `gula_darah`                       |

Untuk balita, `detail` boleh `{}` tetapi propertinya harus ada.

## 8. Aturan Validasi dan Bisnis

### Warga

- `nik`: string 16 digit angka, unik, boleh kosong.
- `tgl_lahir`: tanggal yang tidak melewati hari ini.
- `kelamin`: `laki_laki` atau `perempuan`.

### Pemeriksaan: aturan bisnis (POST)

1. Kegiatan dan warga harus ada **di posyandu kader**; jika tidak, 422.
2. `kategori` harus sama dengan `jenis` kegiatan.
3. Pemeriksaan `ibu_hamil` hanya untuk warga `perempuan`.
4. Satu warga hanya boleh diperiksa **sekali per kegiatan**.
5. Penyimpanan pemeriksaan dan detailnya dilakukan dalam satu **transaksi**.
6. `id_users` diisi otomatis dari token, tidak diterima dari klien.

### Pemeriksaan: rentang nilai

Nilai di luar rentang ditolak (422), terutama untuk mencegah angka asal seperti `0`. **Rentang ini usulan** dan perlu dicocokkan dengan pedoman posyandu yang dipakai (konstanta `RENTANG` dan fungsi `rulesFor()` di `PemeriksaanController`).

| Kategori  | Berat badan (kg) | Tinggi badan (cm) |
| --------- | ---------------- | ----------------- |
| balita    | 1–30             | 30–130            |
| remaja    | 15–120           | 100–200           |
| ibu_hamil | 25–200           | 120–200           |
| lansia    | 20–200           | 100–200           |

| Kolom detail                    | Rentang                                          |
| ------------------------------- | ------------------------------------------------ |
| lingkar_kepala (balita)         | 20–70 cm                                         |
| lingkar_lengan (balita)         | 5–30 cm                                          |
| lingkar_lengan (remaja)         | 10–50 cm                                         |
| lingkar_perut (remaja)          | 30–200 cm                                        |
| lingkar_lengan_atas (ibu hamil) | 10–50 cm                                         |
| usia_kehamilan                  | 1–45 minggu                                      |
| tekanan_sistolik                | 60–260 mmHg                                      |
| tekanan_diastolik               | 30–160 mmHg, harus **lebih kecil** dari sistolik |
| gula_darah                      | 20–600 mg/dL                                     |

Presisi desimal: berat badan maksimal 2 angka di belakang koma, tinggi dan semua lingkar maksimal 1.

### Kegiatan dan penghapusan

- `jenis` kegiatan tidak bisa diubah setelah ada pemeriksaan.
- Warga atau kegiatan yang sudah punya pemeriksaan tidak bisa dihapus (409).

## 9. Format Respons dan Error

| Jenis          | Bentuk                                                                                                               |
| -------------- | -------------------------------------------------------------------------------------------------------------------- |
| Satu data      | `{ "data": { ... } }`; tambah `"message"` untuk POST, PUT, DELETE                                                    |
| Daftar         | Paginasi Laravel: `current_page`, `data`, `last_page`, `per_page`, `total`, ... (`per_page` maksimal 100, bawaan 20) |
| Validasi gagal | HTTP 422 `{ "message": "...", "errors": { "field": ["pesan"] } }`                                                    |

| Kode      | Arti                                                                     |
| --------- | ------------------------------------------------------------------------ |
| 200 / 201 | Berhasil / berhasil dibuat                                               |
| 401       | Belum login, token salah, atau kata sandi salah                          |
| 403       | Tidak punya akses, akun nonaktif, atau kader belum terhubung ke posyandu |
| 404       | Tidak ditemukan (termasuk data milik posyandu lain)                      |
| 409       | Konflik, misalnya data tidak bisa dihapus karena masih dipakai           |
| 422       | Validasi gagal                                                           |
| 429       | Terlalu banyak percobaan login                                           |

Semua error di jalur `/api` selalu berbentuk JSON walaupun klien lupa mengirim header `Accept`.

## 10. Akun dan Data Uji

Dibuat oleh `php artisan db:seed`. Kata sandi semua akun: `password`.

> **Hanya untuk pengembangan.** Ganti semua kata sandi sebelum aplikasi dipakai di luar komputer sendiri.

| Email                    | Peran             | Posyandu                   |
| ------------------------ | ----------------- | -------------------------- |
| admin@kitasehat.test     | admin             | —                          |
| puskesmas@kitasehat.test | petugas_puskesmas | — (semua)                  |
| kader1@kitasehat.test    | kader             | Posyandu Br. Badung Lukluk |
| kader2@kitasehat.test    | kader             | Posyandu Br. Contoh        |

Dua posyandu dibuat agar pembatasan akses antar-posyandu bisa diuji. Saat `APP_ENV=local`, seeder juga membuat contoh data: 2 kegiatan (balita pada Sabtu terdekat, lansia dua minggu setelahnya) dan 4 warga (3 di posyandu pertama, 1 di posyandu kedua).

## 11. Panduan Pengujian Manual

Gunakan Postman dengan header `Accept: application/json`.

| #   | Uji                                                        | Hasil yang diharapkan |
| --- | ---------------------------------------------------------- | --------------------- |
| 1   | `POST /login` sebagai kader1                               | 200 dan token         |
| 2   | `GET /kegiatan/berikutnya`                                 | Jadwal Sabtu terdekat |
| 3   | `POST /pemeriksaan` (contoh balita)                        | 201                   |
| 4   | Ulangi permintaan nomor 3                                  | 422 "sudah diperiksa" |
| 5   | Login kader2, `GET /warga/1`                               | **404**               |
| 6   | `berat_badan: 0`, atau diastolik lebih besar dari sistolik | 422                   |
| 7   | kader1 `DELETE /warga/1`                                   | 403                   |
| 8   | Login dengan kata sandi salah 6 kali dalam semenit         | 429                   |
| 9   | Panggil endpoint data tanpa token                          | 401                   |
| 10  | Set `aktif = 0` pada satu akun, lalu pakai token lamanya   | 403                   |

Uji nomor 5 dan 7 adalah uji keamanan yang paling penting.

## 12. Keputusan Desain

- **Fokus petugas, tanpa akun warga.** Pengguna utama adalah kader. Menambah akun warga memunculkan masalah menautkan akun ke data warga yang berisiko disalahgunakan (NIK bukan rahasia), jadi ditunda.
- **Akses ditentukan oleh `peran`, bukan NIK atau ID petugas.** NIK dan ID adalah pengenal, bukan hak akses. Login memakai email dan kata sandi.
- **Petugas tidak dihapus, hanya dinonaktifkan** (`aktif`), karena pemeriksaan harus tetap punya penanggung jawab.
- **`restrictOnDelete` pada `users.id_posyandu`.** Memakai `nullOnDelete` akan mengubah kader menjadi akun tanpa batas posyandu bila posyandunya dihapus, padahal `null` berarti "boleh semua posyandu".
- **Nama kolom mengikuti ERD** agar laporan dan database konsisten, dengan konsekuensi `$primaryKey` dan nama kolom relasi dideklarasikan eksplisit di tiap model.
- **Kolom ukur wajib, kecuali yang bergantung alat atau usia** (`gula_darah`, lingkar kepala dan lengan balita, lingkar lengan atas ibu hamil). Memaksa kolom yang tidak bisa diukur mendorong kader mengetik angka palsu.
- **Validasi rentang nilai di API**, bukan hanya di database, agar angka tidak masuk akal ditolak dengan pesan yang jelas.
- **Detail pemeriksaan diseragamkan sebagai `detail`** di respons, apa pun kategorinya, sehingga klien tidak perlu menangani empat nama relasi.

## 13. Keterbatasan dan Rencana Pengembangan

**Belum ada:**

- **Kelola akun oleh admin** (tambah petugas, nonaktifkan, reset kata sandi). Untuk sekarang akun dibuat lewat seeder atau langsung di database.
- **Endpoint Laporan** (rekap per bulan atau kategori, tindak lanjut belum selesai).
- **Notifikasi.**
- **Informasi Makanan Gratis**: belum ada tabel dan sumber datanya belum diputuskan.
- **Mode offline**: membutuhkan kolom `uuid` agar pengiriman ulang tidak menduplikasi data, serta logika sinkron di Android.
- **Endpoint daftar posyandu.**
- **Pengujian otomatis** (hanya pengujian manual lewat Postman).
- **Validasi usia terhadap kategori** (misalnya balita harus di bawah 5 tahun), karena batas usianya belum ditentukan.
- **Kedaluwarsa token** belum diatur secara bawaan.

**Batasan data:**

- Rentang nilai wajar pada bagian 8 belum diverifikasi dengan pedoman resmi posyandu.
- Status gizi tidak disimpan maupun dihitung; rencananya dihitung di sisi backend dari umur, jenis kelamin, berat, dan tinggi menurut standar Kemenkes.

## 14. Pemecahan Masalah

| Gejala                                                              | Penyebab dan solusi                                                                                                                                                    |
| ------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Error `Connection: sqlite` saat migrate                             | `.env` belum diubah ke `DB_CONNECTION=mysql`. Jalankan `php artisan config:clear` lalu `php artisan db:show` untuk memastikan.                                         |
| `Table 'users' already exists`                                      | Migration `users` bawaan Laravel masih ada. Hapus `0001_01_01_000000_create_users_table.php`, lalu `php artisan migrate:fresh`.                                        |
| `Duplicate foreign key constraint name 'users_id_posyandu_foreign'` | Terjadi pada versi lama proyek yang memisahkan pembuatan FK. Dengan migration `users` saat ini, FK dibuat satu kali di dalam migration itu sehingga tidak muncul lagi. |
| `could not find driver`                                             | Ekstensi `pdo_mysql` tidak aktif. Pastikan terminal memakai PHP bawaan Laragon.                                                                                        |
| `Access denied for user`                                            | Kredensial MySQL di `.env` tidak cocok.                                                                                                                                |
| Membuka `/` menampilkan error tabel `sessions`                      | Tambahkan `SESSION_DRIVER=file` di `.env`.                                                                                                                             |
| `db:seed` gagal soal kolom `name`                                   | `UserFactory` atau `DatabaseSeeder` bawaan masih terpakai. Hapus factory dan pakai seeder dari proyek ini.                                                             |
| Klien menerima halaman HTML, bukan JSON                             | `bootstrap/app.php` belum memuat `shouldRenderJsonWhen`. Salin dari proyek ini.                                                                                        |
| Android tidak bisa terhubung                                        | Jalankan `adb reverse tcp:8000 tcp:8000`, pastikan `php artisan serve` aktif dan base URL benar.                                                                       |

## 15. Catatan Keamanan

- Data ini adalah **data kesehatan pribadi**. Jangan pernah meng-commit file `.env` atau dump database yang berisi data nyata ke GitHub.
- Ganti seluruh kata sandi seeder sebelum dipakai di luar pengembangan.
- Di server sungguhan, atur `APP_ENV=production` dan `APP_DEBUG=false`, serta pakai **HTTPS**.
- Atur kedaluwarsa token Sanctum agar token pada HP yang hilang tidak berlaku selamanya.
- Pengecekan peran dan batas posyandu selalu dilakukan di server; jangan mengandalkan pembagian tampilan di aplikasi.
