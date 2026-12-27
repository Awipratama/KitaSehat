<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pemeriksaan_balita', function (Blueprint $table) {
            $table->id('id_pemeriksaan_balita');
            // unique => relasi 1:1 dengan pemeriksaan
            $table->foreignId('id_pemeriksaan')
                ->unique()
                ->constrained('pemeriksaan', 'id_pemeriksaan')
                ->cascadeOnDelete();
            $table->decimal('lingkar_kepala', 4, 1)->nullable();
            $table->decimal('lingkar_lengan', 4, 1)->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pemeriksaan_balita');
    }
};
