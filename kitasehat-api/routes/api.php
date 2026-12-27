<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\KegiatanController;
use App\Http\Controllers\Api\PemeriksaanController;
use App\Http\Controllers\Api\TindakLanjutController;
use App\Http\Controllers\Api\WargaController;
use Illuminate\Support\Facades\Route;

// Semua parameter {id} harus angka
Route::pattern('id', '[0-9]+');

// Tidak ada register publik: akun dibuat lewat seeder / admin.
Route::post('/login', [AuthController::class, 'login'])->middleware('throttle:5,1');

Route::middleware(['auth:sanctum', 'aktif'])->group(function () {
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/me', [AuthController::class, 'me']);

    // Baca dan koreksi: kader (posyandunya sendiri) dan petugas_puskesmas (semua posyandu)
    Route::middleware('peran:kader,petugas_puskesmas')->group(function () {
        Route::get('/warga', [WargaController::class, 'index']);
        Route::get('/warga/{id}', [WargaController::class, 'show']);
        Route::put('/warga/{id}', [WargaController::class, 'update']);

        Route::get('/kegiatan/berikutnya', [KegiatanController::class, 'berikutnya']);
        Route::get('/kegiatan', [KegiatanController::class, 'index']);
        Route::get('/kegiatan/{id}', [KegiatanController::class, 'show']);
        Route::put('/kegiatan/{id}', [KegiatanController::class, 'update']);

        Route::get('/pemeriksaan', [PemeriksaanController::class, 'index']);
        Route::get('/pemeriksaan/{id}', [PemeriksaanController::class, 'show']);
        Route::put('/pemeriksaan/{id}', [PemeriksaanController::class, 'update']);

        Route::get('/tindak-lanjut', [TindakLanjutController::class, 'index']);
        Route::post('/pemeriksaan/{id}/tindak-lanjut', [TindakLanjutController::class, 'store']);
        Route::put('/tindak-lanjut/{id}', [TindakLanjutController::class, 'update']);
        Route::delete('/tindak-lanjut/{id}', [TindakLanjutController::class, 'destroy']);
    });

    // Mencatat data baru: hanya kader
    Route::middleware('peran:kader')->group(function () {
        Route::post('/warga', [WargaController::class, 'store']);
        Route::post('/kegiatan', [KegiatanController::class, 'store']);
        Route::post('/pemeriksaan', [PemeriksaanController::class, 'store']);
    });

    // Menghapus data kesehatan: hanya petugas_puskesmas
    Route::middleware('peran:petugas_puskesmas')->group(function () {
        Route::delete('/warga/{id}', [WargaController::class, 'destroy']);
        Route::delete('/kegiatan/{id}', [KegiatanController::class, 'destroy']);
        Route::delete('/pemeriksaan/{id}', [PemeriksaanController::class, 'destroy']);
    });
});
