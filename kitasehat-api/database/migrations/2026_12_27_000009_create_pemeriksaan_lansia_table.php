<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('pemeriksaan_lansia', function (Blueprint $table) {
            $table->id('id_pemeriksaan_lansia');
            $table->foreignId('id_pemeriksaan')
                ->unique()
                ->constrained('pemeriksaan', 'id_pemeriksaan')
                ->cascadeOnDelete();
            $table->unsignedSmallInteger('tekanan_sistolik');       // mmHg
            $table->unsignedSmallInteger('tekanan_diastolik');      // mmHg
            $table->unsignedSmallInteger('gula_darah')->nullable(); // mg/dL
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('pemeriksaan_lansia');
    }
};
