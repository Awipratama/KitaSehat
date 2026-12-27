<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pemeriksaan', function (Blueprint $table) {
            $table->id('id_pemeriksaan');
            $table->foreignId('id_kegiatan')
                ->constrained('kegiatan', 'id_kegiatan')
                ->restrictOnDelete();
            $table->foreignId('id_warga')
                ->constrained('warga', 'id_warga')
                ->restrictOnDelete();
            // Petugas yang mencatat. Tidak boleh dihapus selama punya catatan.
            $table->foreignId('id_users')
                ->constrained('users', 'id_users')
                ->restrictOnDelete();
            $table->enum('kategori', ['balita', 'remaja', 'ibu_hamil', 'lansia']);
            $table->decimal('berat_badan', 5, 2);
            $table->decimal('tinggi_badan', 5, 1);
            $table->text('catatan')->nullable();
            $table->timestamps();

            // Satu warga hanya diperiksa sekali per kegiatan (UNIQUE GABUNGAN)
            $table->unique(['id_kegiatan', 'id_warga']);
            $table->index('id_warga');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pemeriksaan');
    }
};
