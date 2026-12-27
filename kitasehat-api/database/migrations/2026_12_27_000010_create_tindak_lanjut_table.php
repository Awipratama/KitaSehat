<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('tindak_lanjut', function (Blueprint $table) {
            $table->id('id_tindak_lanjut');
            // Tidak unik: satu pemeriksaan boleh punya beberapa tindak lanjut
            $table->foreignId('id_pemeriksaan')
                ->constrained('pemeriksaan', 'id_pemeriksaan')
                ->cascadeOnDelete();
            $table->text('deskripsi');
            $table->enum('status', ['belum', 'proses', 'selesai'])->default('belum');
            $table->date('tanggal');
            $table->timestamps();

            $table->index('status');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('tindak_lanjut');
    }
};
