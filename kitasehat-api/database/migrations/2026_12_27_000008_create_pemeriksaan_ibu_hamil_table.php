<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pemeriksaan_ibu_hamil', function (Blueprint $table) {
            $table->id('id_pemeriksaan_bumil');
            $table->foreignId('id_pemeriksaan')
                ->unique()
                ->constrained('pemeriksaan', 'id_pemeriksaan')
                ->cascadeOnDelete();
            $table->unsignedTinyInteger('usia_kehamilan');          // minggu
            $table->unsignedSmallInteger('tekanan_sistolik');       // mmHg
            $table->unsignedSmallInteger('tekanan_diastolik');      // mmHg
            $table->decimal('lingkar_lengan_atas', 4, 1)->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pemeriksaan_ibu_hamil');
    }
};
